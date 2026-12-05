package com.campus.registration.service;

import com.campus.registration.dto.WorkshopDto;
import com.campus.registration.entity.Registration;
import com.campus.registration.exception.ApiException;
import com.campus.registration.repository.RegistrationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    private static final String AUTH = "Bearer test-token";

    @Mock
    private RegistrationRepository repository;

    @Mock
    private WorkshopClient workshopClient;

    @InjectMocks
    private RegistrationService service;

    private WorkshopDto workshop(int seats) {
        return new WorkshopDto(10L, "Full Stack with React", "Web Development", "d",
                "2 days", "Prof. Sharma", new BigDecimal("299"), seats);
    }

    @Test
    void register_success_reservesSeatAndSavesRegistration() {
        when(workshopClient.getWorkshop(10L, AUTH)).thenReturn(workshop(5));
        when(repository.existsByStudentIdAndWorkshopId(1L, 10L)).thenReturn(false);
        when(repository.save(any(Registration.class))).thenAnswer(inv -> {
            Registration r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        Registration result = service.register(1L, 10L, AUTH);

        assertEquals(100L, result.getId());
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals("Full Stack with React", result.getWorkshopTitle());
        verify(workshopClient).reserveSeat(10L, AUTH);
    }

    @Test
    void register_alreadyRegistered_throwsConflict() {
        when(workshopClient.getWorkshop(10L, AUTH)).thenReturn(workshop(5));
        when(repository.existsByStudentIdAndWorkshopId(1L, 10L)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () -> service.register(1L, 10L, AUTH));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(workshopClient, never()).reserveSeat(any(), any());
    }

    @Test
    void register_noSeatsLeft_throwsBadRequest() {
        when(workshopClient.getWorkshop(10L, AUTH)).thenReturn(workshop(0));
        when(repository.existsByStudentIdAndWorkshopId(1L, 10L)).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class, () -> service.register(1L, 10L, AUTH));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(repository, never()).save(any());
    }

    @Test
    void register_workshopNotFound_throwsNotFound() {
        when(workshopClient.getWorkshop(99L, AUTH))
                .thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id 99"));

        ApiException ex = assertThrows(ApiException.class, () -> service.register(1L, 99L, AUTH));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(repository, never()).save(any());
    }

    @Test
    void register_duplicateRaceOnSave_releasesSeat() {
        when(workshopClient.getWorkshop(10L, AUTH)).thenReturn(workshop(5));
        when(repository.existsByStudentIdAndWorkshopId(1L, 10L)).thenReturn(false);
        when(repository.save(any(Registration.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        ApiException ex = assertThrows(ApiException.class, () -> service.register(1L, 10L, AUTH));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(workshopClient).releaseSeat(10L, AUTH);
    }
}

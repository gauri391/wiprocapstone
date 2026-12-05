package com.campus.workshop.service;

import com.campus.workshop.dto.WorkshopRequest;
import com.campus.workshop.entity.Workshop;
import com.campus.workshop.exception.ApiException;
import com.campus.workshop.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkshopServiceTest {

    @Mock
    private WorkshopRepository repository;

    @InjectMocks
    private WorkshopService service;

    private WorkshopRequest request() {
        return new WorkshopRequest("Full Stack with React", "Web Development", "Hands-on",
                "2 days", "Prof. Sharma", new BigDecimal("299"), 40);
    }

    @Test
    void create_savesWorkshopWithGivenFields() {
        when(repository.save(any(Workshop.class))).thenAnswer(inv -> {
            Workshop w = inv.getArgument(0);
            w.setId(1L);
            return w;
        });

        Workshop saved = service.create(request());

        assertEquals(1L, saved.getId());
        assertEquals("Full Stack with React", saved.getTitle());
        assertEquals(40, saved.getSeats());
    }

    @Test
    void getById_existing_returnsWorkshop() {
        Workshop w = new Workshop("SQL", "Database", "d", "1 day", "Khan", BigDecimal.TEN, 10);
        w.setId(7L);
        when(repository.findById(7L)).thenReturn(Optional.of(w));

        assertEquals("SQL", service.getById(7L).getTitle());
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> service.getById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void search_usesKeywordForTitleAndCategory() {
        Workshop w = new Workshop("SQL", "Database", "d", "1 day", "Khan", BigDecimal.TEN, 10);
        when(repository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase("data", "data"))
                .thenReturn(List.of(w));

        List<Workshop> result = service.search("  data ");

        assertEquals(1, result.size());
    }

    @Test
    void update_existing_changesFields() {
        Workshop existing = new Workshop("Old", "Old", "d", "1 day", "X", BigDecimal.ONE, 5);
        existing.setId(3L);
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Workshop.class))).thenAnswer(inv -> inv.getArgument(0));

        Workshop updated = service.update(3L, request());

        assertEquals("Full Stack with React", updated.getTitle());
        assertEquals(40, updated.getSeats());
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(repository.existsById(5L)).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class, () -> service.delete(5L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void reserveSeat_whenSeatsLeft_returnsWorkshop() {
        Workshop w = new Workshop("SQL", "Database", "d", "1 day", "Khan", BigDecimal.TEN, 9);
        w.setId(2L);
        when(repository.decrementSeat(2L)).thenReturn(1);
        when(repository.findById(2L)).thenReturn(Optional.of(w));

        Workshop result = service.reserveSeat(2L);

        assertEquals(9, result.getSeats());
    }

    @Test
    void reserveSeat_whenFull_throwsBadRequest() {
        when(repository.decrementSeat(2L)).thenReturn(0);
        when(repository.existsById(2L)).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class, () -> service.reserveSeat(2L));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }
}

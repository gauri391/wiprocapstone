package com.campus.registration.controller;

import com.campus.registration.entity.Registration;
import com.campus.registration.exception.ApiException;
import com.campus.registration.exception.GlobalExceptionHandler;
import com.campus.registration.service.RegistrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RegistrationControllerTest {

    @Mock
    private RegistrationService service;

    @InjectMocks
    private RegistrationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Registration sample() {
        Registration r = new Registration(1L, 10L, "Full Stack with React", LocalDate.now(), "CONFIRMED");
        r.setId(100L);
        return r;
    }

    @Test
    void register_asStudent_returns201() throws Exception {
        when(service.register(1L, 10L, "Bearer abc")).thenReturn(sample());

        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", "Bearer abc")
                        .requestAttr("userId", 1L)
                        .requestAttr("role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"workshopId\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.workshopId").value(10));
    }

    @Test
    void register_duplicate_returns409() throws Exception {
        when(service.register(1L, 10L, "Bearer abc"))
                .thenThrow(new ApiException(HttpStatus.CONFLICT, "You are already registered for this workshop"));

        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", "Bearer abc")
                        .requestAttr("userId", 1L)
                        .requestAttr("role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"workshopId\":10}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("You are already registered for this workshop"));
    }

    @Test
    void register_asAdmin_returns403() throws Exception {
        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", "Bearer abc")
                        .requestAttr("userId", 2L)
                        .requestAttr("role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"workshopId\":10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getMyRegistrations_returnsList() throws Exception {
        when(service.getByStudent(1L)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/registrations/student/1")
                        .requestAttr("userId", 1L)
                        .requestAttr("role", "STUDENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].workshopTitle").value("Full Stack with React"));
    }

    @Test
    void getOtherStudentsRegistrations_returns403() throws Exception {
        mockMvc.perform(get("/api/registrations/student/5")
                        .requestAttr("userId", 1L)
                        .requestAttr("role", "STUDENT"))
                .andExpect(status().isForbidden());
    }
}

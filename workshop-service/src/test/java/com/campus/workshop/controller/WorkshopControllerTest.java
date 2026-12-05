package com.campus.workshop.controller;

import com.campus.workshop.entity.Workshop;
import com.campus.workshop.exception.ApiException;
import com.campus.workshop.exception.GlobalExceptionHandler;
import com.campus.workshop.service.WorkshopService;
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

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class WorkshopControllerTest {

    @Mock
    private WorkshopService service;

    @InjectMocks
    private WorkshopController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Workshop sample() {
        Workshop w = new Workshop("Full Stack with React", "Web Development", "Hands-on",
                "2 days", "Prof. Sharma", new BigDecimal("299"), 40);
        w.setId(1L);
        return w;
    }

    @Test
    void createWorkshop_validBody_returns201() throws Exception {
        when(service.create(any())).thenReturn(sample());

        mockMvc.perform(post("/api/workshops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Full Stack with React\",\"category\":\"Web Development\","
                                + "\"description\":\"Hands-on\",\"duration\":\"2 days\",\"trainer\":\"Prof. Sharma\","
                                + "\"fee\":299,\"seats\":40}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Full Stack with React"));
    }

    @Test
    void createWorkshop_missingTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/workshops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"category\":\"Web\",\"duration\":\"1 day\","
                                + "\"trainer\":\"X\",\"fee\":10,\"seats\":5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllWorkshops_returnsList() throws Exception {
        when(service.getAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/workshops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Web Development"));
    }

    @Test
    void getWorkshopById_missing_returns404() throws Exception {
        when(service.getById(99L)).thenThrow(new ApiException(HttpStatus.NOT_FOUND, "Workshop not found with id 99"));

        mockMvc.perform(get("/api/workshops/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Workshop not found with id 99"));
    }
}

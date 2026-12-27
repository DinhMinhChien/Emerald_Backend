package org.example.emeraldmanagementsystem.controller;

import org.example.emeraldmanagementsystem.exception.BusinessException;
import org.example.emeraldmanagementsystem.exception.GlobalExceptionHandler;
import org.example.emeraldmanagementsystem.service.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IncidentErrorCodeTest {
    private static final String INCIDENTS = "/api/v1/manager/incidents";

    private IncidentService incidentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        incidentService = mock(IncidentService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new IncidentController(incidentService))
                .setControllerAdvice(new GlobalExceptionHandler(new StaticMessageSource()))
                .build();
    }

    @Test
    void startWithoutAssigneeReturns422() throws Exception {
        when(incidentService.startIncident(any(), any()))
                .thenThrow(new BusinessException(422, "ASSIGNEE_REQUIRED"));

        for (String body : new String[]{"{}", "{\"assigneeName\":null}", "{\"assigneeName\":\" \"}", ""}) {
            mockMvc.perform(post(INCIDENTS + "/inc-1/start")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.code").value(422))
                    .andExpect(jsonPath("$.systemMessage[0]").value("ASSIGNEE_REQUIRED"));
        }
    }

    @Test
    void oversizedUploadReturns422() throws Exception {
        when(incidentService.createIncident(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new MaxUploadSizeExceededException(5L * 1024 * 1024));

        mockMvc.perform(multipart(INCIDENTS)
                        .param("apartmentId", "apt-1")
                        .param("channel", "PHONE")
                        .param("area", "Sảnh")
                        .param("title", "Đèn hỏng"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value(422))
                .andExpect(jsonPath("$.systemMessage[0]").value("FILE_TOO_LARGE"));
    }

    @Test
    void otherValidationErrorsStillReturn400() throws Exception {
        mockMvc.perform(post(INCIDENTS + "/inc-1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
        verifyNoInteractions(incidentService);
    }
}

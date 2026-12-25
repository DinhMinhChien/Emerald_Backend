package org.example.emeraldmanagementsystem.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.example.emeraldmanagementsystem.common.enums.IncidentStatus;

import java.time.LocalDateTime;

public record IncidentRealtimeEvent(
        String eventType,
        String incidentId,
        String apartmentId,
        String title,
        String area,
        IncidentStatus status,
        String assigneeName,
        LocalDateTime occurredAt,
        @JsonIgnore LocalDateTime incidentCreatedAt
) {
}

package org.example.emeraldmanagementsystem.dto.request;

// Không dùng @NotBlank: thiếu người phụ trách phải trả 422 ASSIGNEE_REQUIRED, do service kiểm tra
public record IncidentStartRequest(
        String assigneeName
) {
}

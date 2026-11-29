package org.example.emeraldmanagementsystem.service;

import org.example.emeraldmanagementsystem.dto.response.ResidentListResponse;

public interface ResidentListService {
    ResidentListResponse getResidents(
            String query,
            String towerId,
            boolean residing,
            int page,
            int size
    );
}

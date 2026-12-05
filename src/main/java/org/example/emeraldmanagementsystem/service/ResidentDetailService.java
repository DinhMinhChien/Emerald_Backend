package org.example.emeraldmanagementsystem.service;

import org.example.emeraldmanagementsystem.dto.response.ResidentDetailResponse;

public interface ResidentDetailService {
    ResidentDetailResponse getResidentDetails(String residentId);
}

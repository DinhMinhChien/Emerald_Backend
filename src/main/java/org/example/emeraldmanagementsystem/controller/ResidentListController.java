package org.example.emeraldmanagementsystem.controller;

import lombok.RequiredArgsConstructor;
import org.example.emeraldmanagementsystem.common.BaseResponse;
import org.example.emeraldmanagementsystem.dto.response.ResidentListResponse;
import org.example.emeraldmanagementsystem.exception.BusinessException;
import org.example.emeraldmanagementsystem.service.ResidentListService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/manager/residents")
public class ResidentListController {
    private final ResidentListService residentListService;

    @GetMapping
    public ResponseEntity<BaseResponse<ResidentListResponse>> getResidents(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String towerId,
            @RequestParam(defaultValue = "true") boolean residing,
            @RequestParam(defaultValue = "1") int pageNumber,
            @RequestParam(defaultValue = "15") int pageSize
    ) {
        if (pageNumber < 1) {
            throw new BusinessException(400, "VALIDATION_ERROR");
        }
        ResidentListResponse response = residentListService.getResidents(
                q, towerId, residing, pageNumber - 1, pageSize
        );
        return ResponseEntity.ok(BaseResponse.ofSuccess(response, "Lấy danh sách cư dân thành công"));
    }
}

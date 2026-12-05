package org.example.emeraldmanagementsystem.controller;

import lombok.RequiredArgsConstructor;
import org.example.emeraldmanagementsystem.common.BaseResponse;
import org.example.emeraldmanagementsystem.dto.response.ResidentDetailResponse;
import org.example.emeraldmanagementsystem.service.ResidentDetailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/manager/residents")
public class ResidentDetailController {
    private final ResidentDetailService residentDetailService;

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ResidentDetailResponse>> getResidentDetails(
            @PathVariable String id
    ) {
        ResidentDetailResponse response = residentDetailService.getResidentDetails(id);
        return ResponseEntity.ok(BaseResponse.ofSuccess(response, "Lấy thông tin cư dân thành công"));
    }
}

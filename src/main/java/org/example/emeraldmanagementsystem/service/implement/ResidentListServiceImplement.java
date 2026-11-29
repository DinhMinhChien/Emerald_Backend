package org.example.emeraldmanagementsystem.service.implement;

import lombok.RequiredArgsConstructor;
import org.example.emeraldmanagementsystem.common.enums.ResidencyRole;
import org.example.emeraldmanagementsystem.dto.response.ResidentListResponse;
import org.example.emeraldmanagementsystem.exception.BusinessException;
import org.example.emeraldmanagementsystem.repository.ResidentRepository;
import org.example.emeraldmanagementsystem.repository.UserRepository;
import org.example.emeraldmanagementsystem.service.ResidentListService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResidentListServiceImplement implements ResidentListService {
    private final ResidentRepository residentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public ResidentListResponse getResidents(
            String query,
            String towerId,
            boolean residing,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(400, "VALIDATION_ERROR");
        }

        String normalizedQuery = query == null || query.isBlank()
                ? null
                : "%" + query.trim().toLowerCase() + "%";
        Page<ResidentRepository.ResidentListProjection> residentPage = residentRepository.searchResidents(
                normalizedQuery,
                towerId,
                residing,
                PageRequest.of(page, size, Sort.by(Sort.Order.asc("fullName"), Sort.Order.asc("id")))
        );
        List<ResidentRepository.ResidentListProjection> residents = residentPage.getContent();
        List<String> residentIds = residents.stream()
                .map(ResidentRepository.ResidentListProjection::getId)
                .toList();
        Map<String, String> accountStatuses = residentIds.isEmpty()
                ? Map.of()
                : userRepository.findResidentAccountStatuses(residentIds).stream()
                        .filter(account -> account.getStatus() != null)
                        .collect(Collectors.toMap(
                                UserRepository.ResidentAccountStatusProjection::getResidentId,
                                UserRepository.ResidentAccountStatusProjection::getStatus,
                                (existing, ignored) -> existing
                        ));

        List<ResidentListResponse.ResidentItem> items = residents.stream()
                .map(resident -> new ResidentListResponse.ResidentItem(
                        resident.getId(),
                        resident.getFullName(),
                        resident.getPhone(),
                        resident.getApartmentId() == null
                                ? null
                                : new ResidentListResponse.Apartment(
                                        resident.getApartmentId(),
                                        resident.getApartmentCode(),
                                        resident.getTowerCode(),
                                        resident.getTowerName()
                                ),
                        resident.getRole(),
                        resident.getRole() == ResidencyRole.HEAD ? null : resident.getRelation(),
                        resident.getRole() == ResidencyRole.MEMBER
                                ? "NONE"
                                : accountStatuses.getOrDefault(resident.getId(), "NONE")
                ))
                .toList();
        return new ResidentListResponse(items, residentPage.getTotalElements(), page + 1, size);
    }
}

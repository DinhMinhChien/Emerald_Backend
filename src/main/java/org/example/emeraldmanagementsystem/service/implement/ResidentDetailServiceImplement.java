package org.example.emeraldmanagementsystem.service.implement;

import lombok.RequiredArgsConstructor;
import org.example.emeraldmanagementsystem.common.enums.ResidencyRole;
import org.example.emeraldmanagementsystem.dto.response.ResidentDetailResponse;
import org.example.emeraldmanagementsystem.entity.Resident;
import org.example.emeraldmanagementsystem.entity.User;
import org.example.emeraldmanagementsystem.exception.BusinessException;
import org.example.emeraldmanagementsystem.repository.ResidentRepository;
import org.example.emeraldmanagementsystem.repository.ResidencyRepository;
import org.example.emeraldmanagementsystem.repository.UserRepository;
import org.example.emeraldmanagementsystem.service.ResidentDetailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResidentDetailServiceImplement implements ResidentDetailService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ResidentRepository residentRepository;
    private final ResidencyRepository residencyRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public ResidentDetailResponse getResidentDetails(String residentId) {
        Resident resident = residentRepository.findByIdAndDeletedFalse(residentId)
                .orElseThrow(() -> new BusinessException(404, "RESIDENT_NOT_FOUND"));
        ResidencyRepository.ResidentCurrentResidencyProjection current =
                residencyRepository.findCurrentResidencyDetailsByResidentId(residentId).orElse(null);

        ResidentDetailResponse.Account account = null;
        if (current == null || current.getRole() != ResidencyRole.MEMBER) {
            account = userRepository.findByResidentIdAndDeletedFalse(residentId)
                    .map(this::toAccount)
                    .orElse(null);
        }

        ResidentDetailResponse.CurrentResidency currentResidency = null;
        if (current != null) {
            List<ResidentDetailResponse.Housemate> housemates =
                    residencyRepository.findCurrentHousemates(current.getApartmentId(), residentId).stream()
                            .map(housemate -> new ResidentDetailResponse.Housemate(
                                    housemate.getResidentId(),
                                    housemate.getFullName(),
                                    housemate.getRelation()
                            ))
                            .toList();
            currentResidency = new ResidentDetailResponse.CurrentResidency(
                    current.getResidencyId(),
                    toApartment(
                            current.getApartmentId(),
                            current.getApartmentCode(),
                            current.getTowerCode(),
                            current.getTowerName()
                    ),
                    current.getRole(),
                    current.getRole() == ResidencyRole.HEAD ? null : current.getRelation(),
                    current.getStartDate(),
                    housemates
            );
        }

        List<ResidentDetailResponse.ResidencyHistoryItem> residencyHistory =
                residencyRepository.findResidencyHistoryByResidentId(residentId).stream()
                        .map(history -> new ResidentDetailResponse.ResidencyHistoryItem(
                                history.getResidencyId(),
                                history.getApartmentId() == null
                                        ? null
                                        : toApartment(
                                                history.getApartmentId(),
                                                history.getApartmentCode(),
                                                history.getTowerCode(),
                                                history.getTowerName()
                                        ),
                                history.getRole(),
                                history.getRole() == ResidencyRole.HEAD ? null : history.getRelation(),
                                history.getStartDate(),
                                history.getEndDate(),
                                history.getEndReason()
                        ))
                        .toList();

        return new ResidentDetailResponse(
                resident.getId(),
                resident.getFullName(),
                resident.getBirthDate(),
                resident.getGender(),
                resident.getPhone(),
                resident.getEmail(),
                maskNationalId(resident.getNationalId()),
                account,
                currentResidency,
                residencyHistory
        );
    }

    private ResidentDetailResponse.Account toAccount(User user) {
        return new ResidentDetailResponse.Account(
                user.getId(),
                user.getUsername(),
                user.getStatus(),
                user.isMustChangePassword(),
                toOffsetDateTime(user.getCreatedAt()),
                toOffsetDateTime(user.getLastLoginAt())
        );
    }

    private OffsetDateTime toOffsetDateTime(LocalDateTime timestamp) {
        return timestamp == null ? null : timestamp.atZone(BUSINESS_ZONE).toOffsetDateTime();
    }

    private ResidentDetailResponse.Apartment toApartment(
            String apartmentId,
            String apartmentCode,
            String towerCode,
            String towerName
    ) {
        return new ResidentDetailResponse.Apartment(apartmentId, apartmentCode, towerCode, towerName);
    }

    private String maskNationalId(String nationalId) {
        if (nationalId == null || nationalId.isBlank()) {
            return null;
        }
        if (nationalId.length() <= 6) {
            return "*".repeat(nationalId.length());
        }
        return nationalId.substring(0, 3)
                + "*".repeat(nationalId.length() - 6)
                + nationalId.substring(nationalId.length() - 3);
    }
}

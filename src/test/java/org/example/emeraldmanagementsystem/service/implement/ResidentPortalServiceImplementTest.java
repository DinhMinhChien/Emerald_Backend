package org.example.emeraldmanagementsystem.service.implement;

import org.example.emeraldmanagementsystem.common.enums.IncidentStatus;
import org.example.emeraldmanagementsystem.common.enums.Gender;
import org.example.emeraldmanagementsystem.common.enums.InvoiceStatus;
import org.example.emeraldmanagementsystem.common.enums.ResidencyRelation;
import org.example.emeraldmanagementsystem.dto.request.HouseholdMemberCreateRequest;
import org.example.emeraldmanagementsystem.entity.Apartment;
import org.example.emeraldmanagementsystem.entity.BillingPeriod;
import org.example.emeraldmanagementsystem.entity.Incident;
import org.example.emeraldmanagementsystem.entity.IncidentEvent;
import org.example.emeraldmanagementsystem.entity.Invoice;
import org.example.emeraldmanagementsystem.entity.Resident;
import org.example.emeraldmanagementsystem.entity.Residency;
import org.example.emeraldmanagementsystem.entity.User;
import org.example.emeraldmanagementsystem.exception.BusinessException;
import org.example.emeraldmanagementsystem.repository.ApartmentRepository;
import org.example.emeraldmanagementsystem.repository.BillingPeriodRepository;
import org.example.emeraldmanagementsystem.repository.IncidentAttachmentRepository;
import org.example.emeraldmanagementsystem.repository.IncidentEventRepository;
import org.example.emeraldmanagementsystem.repository.IncidentRepository;
import org.example.emeraldmanagementsystem.repository.InvoiceItemRepository;
import org.example.emeraldmanagementsystem.repository.InvoiceRepository;
import org.example.emeraldmanagementsystem.repository.ResidentRepository;
import org.example.emeraldmanagementsystem.repository.ResidencyRepository;
import org.example.emeraldmanagementsystem.repository.TowerRepository;
import org.example.emeraldmanagementsystem.repository.UserRepository;
import org.example.emeraldmanagementsystem.repository.VehicleRepository;
import org.example.emeraldmanagementsystem.service.CloudinaryStorageService;
import org.example.emeraldmanagementsystem.service.IncidentRealtimeEventPublisher;
import org.example.emeraldmanagementsystem.utils.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResidentPortalServiceImplementTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private ResidentRepository residentRepository;
    @Mock
    private ResidencyRepository residencyRepository;
    @Mock
    private ApartmentRepository apartmentRepository;
    @Mock
    private TowerRepository towerRepository;
    @Mock
    private BillingPeriodRepository billingPeriodRepository;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private InvoiceItemRepository invoiceItemRepository;
    @Mock
    private IncidentAttachmentRepository incidentAttachmentRepository;
    @Mock
    private IncidentEventRepository incidentEventRepository;
    @Mock
    private CloudinaryStorageService cloudinaryStorageService;
    @Mock
    private IncidentRealtimeEventPublisher incidentRealtimeEventPublisher;
    @InjectMocks
    private ResidentPortalServiceImplement residentPortalService;

    @Test
    void residentHomeRequestsSixRecentInvoices() {
        User user = new User();
        user.setUsername("resident-user");
        user.setResidentId("resident-1");
        when(userRepository.findUserByUsernameAndDeletedFalse("resident-user"))
                .thenReturn(Optional.of(user));

        Residency residency = new Residency();
        residency.setApartmentId("apt-1");
        residency.setStartDate(LocalDate.of(2026, 1, 10));
        when(residencyRepository.findByResidentIdAndEndDateIsNullAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(residency));

        Apartment apartment = new Apartment();
        apartment.setId("apt-1");
        apartment.setTowerId("tower-1");
        when(apartmentRepository.findByIdAndDeletedFalse("apt-1")).thenReturn(Optional.of(apartment));
        when(towerRepository.findByIdAndDeletedFalse("tower-1")).thenReturn(Optional.empty());
        when(residentRepository.findByIdAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(new Resident()));
        when(billingPeriodRepository.findFirstByDeletedFalseOrderByCreatedAtDesc())
                .thenReturn(Optional.empty());
        when(invoiceRepository.findRecentInvoicesByApartmentId(
                eq("apt-1"), eq(LocalDateTime.of(2026, 1, 10, 0, 0)), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.<Invoice>of());

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUsername).thenReturn("resident-user");

            residentPortalService.getHome();

            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
            verify(invoiceRepository).findRecentInvoicesByApartmentId(
                eq("apt-1"), eq(LocalDateTime.of(2026, 1, 10, 0, 0)), pageableCaptor.capture());
            assertEquals(6, pageableCaptor.getValue().getPageSize());
        }
    }

    @Test
    void residentHomeReturnsPaymentDateOfPaidInvoicesOnly() {
        User user = new User();
        user.setResidentId("resident-1");
        when(userRepository.findUserByUsernameAndDeletedFalse("resident-user"))
                .thenReturn(Optional.of(user));

        Residency residency = new Residency();
        residency.setApartmentId("apt-1");
        residency.setStartDate(LocalDate.of(2026, 1, 10));
        when(residencyRepository.findByResidentIdAndEndDateIsNullAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(residency));

        Apartment apartment = new Apartment();
        apartment.setId("apt-1");
        apartment.setTowerId("tower-1");
        when(apartmentRepository.findByIdAndDeletedFalse("apt-1")).thenReturn(Optional.of(apartment));
        when(towerRepository.findByIdAndDeletedFalse("tower-1")).thenReturn(Optional.empty());
        when(residentRepository.findByIdAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(new Resident()));

        BillingPeriod period = new BillingPeriod();
        period.setId("period-1");
        period.setYear(2026);
        period.setMonth(11);
        when(billingPeriodRepository.findFirstByDeletedFalseOrderByCreatedAtDesc())
                .thenReturn(Optional.of(period));
        when(billingPeriodRepository.findByIdAndDeletedFalse("period-1")).thenReturn(Optional.of(period));

        Invoice paid = new Invoice();
        paid.setId("inv-paid");
        paid.setPeriodId("period-1");
        paid.setStatus(InvoiceStatus.PAID);
        paid.setPaidOn(LocalDate.of(2026, 11, 26));
        Invoice pending = new Invoice();
        pending.setId("inv-pending");
        pending.setPeriodId("period-1");
        pending.setStatus(InvoiceStatus.PENDING);
        when(invoiceRepository.findCurrentApartmentInvoices(
                eq("apt-1"), org.mockito.ArgumentMatchers.any(), eq("period-1"), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of(paid));
        when(invoiceRepository.findRecentInvoicesByApartmentId(
                eq("apt-1"), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of(paid, pending));

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUsername).thenReturn("resident-user");

            var response = residentPortalService.getHome();

            assertEquals(LocalDate.of(2026, 11, 26), response.currentInvoice().paidOn());
            assertEquals(LocalDate.of(2026, 11, 26), response.recentInvoices().get(0).paidOn());
            assertNull(response.recentInvoices().get(1).paidOn());
        }
    }

    @Test
    void residentCancellationHasNoReasonAndReportsResidentAsActor() {
        User user = new User();
        user.setUsername("resident-user");
        user.setRole("RESIDENT");
        user.setResidentId("resident-1");
        when(userRepository.findUserByUsernameAndDeletedFalse("resident-user"))
                .thenReturn(Optional.of(user));

        Residency residency = new Residency();
        residency.setApartmentId("apt-1");
        residency.setStartDate(LocalDate.of(2026, 1, 10));
        when(residencyRepository.findByResidentIdAndEndDateIsNullAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(residency));

        Apartment apartment = new Apartment();
        apartment.setId("apt-1");
        when(apartmentRepository.findByIdAndDeletedFalse("apt-1")).thenReturn(Optional.of(apartment));

        Incident incident = new Incident();
        incident.setId("inc-1");
        incident.setApartmentId("apt-1");
        incident.setStatus(IncidentStatus.NEW);
        incident.setCreatedAt(LocalDateTime.of(2026, 1, 10, 8, 0));
        when(incidentRepository.findById("inc-1")).thenReturn(Optional.of(incident));

        IncidentEvent cancelledEvent = new IncidentEvent();
        cancelledEvent.setStatus(IncidentStatus.CANCELLED);
        cancelledEvent.setCreatedBy("resident-user");
        when(incidentEventRepository.findByIncidentIdAndDeletedFalseOrderByCreatedAtAscIdAsc("inc-1"))
                .thenReturn(List.of(cancelledEvent));
        when(incidentAttachmentRepository.findByIncidentIdAndDeletedFalseOrderByCreatedAtAscIdAsc("inc-1"))
                .thenReturn(List.of());

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUsername).thenReturn("resident-user");

            var response = residentPortalService.cancelIncident("inc-1");

            assertNull(response.cancellation().reason());
            assertEquals("RESIDENT", response.cancellation().cancelledBy());
            assertNull(incident.getCancelReason());
        }
    }

    @Test
    void residentCannotOpenInvoiceOrIncidentCreatedBeforeMoveIn() {
        User user = new User();
        user.setResidentId("resident-1");
        when(userRepository.findUserByUsernameAndDeletedFalse("resident-user"))
                .thenReturn(Optional.of(user));
        Residency residency = new Residency();
        residency.setApartmentId("apt-1");
        residency.setStartDate(LocalDate.of(2026, 1, 10));
        when(residencyRepository.findByResidentIdAndEndDateIsNullAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(residency));
        Apartment apartment = new Apartment();
        apartment.setId("apt-1");
        when(apartmentRepository.findByIdAndDeletedFalse("apt-1")).thenReturn(Optional.of(apartment));

        LocalDateTime beforeMoveIn = LocalDateTime.of(2026, 1, 9, 23, 59);
        Invoice invoice = new Invoice();
        invoice.setApartmentId("apt-1");
        invoice.setStatus(InvoiceStatus.PENDING);
        invoice.setCreatedAt(beforeMoveIn);
        when(invoiceRepository.findByIdAndDeletedFalse("inv-1")).thenReturn(Optional.of(invoice));
        Incident incident = new Incident();
        incident.setApartmentId("apt-1");
        incident.setStatus(IncidentStatus.NEW);
        incident.setCreatedAt(beforeMoveIn);
        when(incidentRepository.findById("inc-1")).thenReturn(Optional.of(incident));

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUsername).thenReturn("resident-user");

            assertEquals("INVOICE_NOT_FOUND", assertThrows(BusinessException.class,
                    () -> residentPortalService.getInvoiceDetails("inv-1")).getMessage());
            assertEquals("INCIDENT_NOT_FOUND", assertThrows(BusinessException.class,
                    () -> residentPortalService.getIncidentDetails("inc-1")).getMessage());
            assertEquals("INCIDENT_NOT_FOUND", assertThrows(BusinessException.class,
                    () -> residentPortalService.cancelIncident("inc-1")).getMessage());
        }
    }

    @Test
    void createsHouseholdMemberWithGenderAndNullableNationalId() {
        User user = new User();
        user.setUsername("resident-user");
        user.setResidentId("resident-1");
        when(userRepository.findUserByUsernameAndDeletedFalse("resident-user"))
                .thenReturn(Optional.of(user));

        Residency headResidency = new Residency();
        headResidency.setApartmentId("apt-1");
        when(residencyRepository.findByResidentIdAndEndDateIsNullAndDeletedFalse("resident-1"))
                .thenReturn(Optional.of(headResidency));
        when(apartmentRepository.findByIdAndDeletedFalse("apt-1"))
                .thenReturn(Optional.of(new Apartment()));
        when(residentRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Resident.class)))
                .thenAnswer(invocation -> {
                    Resident resident = invocation.getArgument(0);
                    resident.setId("resident-new");
                    return resident;
                });
        when(residencyRepository.saveAndFlush(org.mockito.ArgumentMatchers.any(Residency.class)))
                .thenAnswer(invocation -> {
                    Residency residency = invocation.getArgument(0);
                    residency.setId("residency-new");
                    return residency;
                });

        HouseholdMemberCreateRequest request = new HouseholdMemberCreateRequest(
                "Nguyễn Minh Khôi",
                ResidencyRelation.CHILD,
                null,
                Gender.MALE,
                null,
                null
        );

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getUsername).thenReturn("resident-user");

            var response = residentPortalService.createHouseholdMember(request);

            assertEquals("resident-new", response.residentId());
            assertEquals("residency-new", response.residencyId());
            verify(residentRepository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(
                    resident -> resident.getGender() == Gender.MALE && resident.getNationalId() == null
            ));
        }
    }
}

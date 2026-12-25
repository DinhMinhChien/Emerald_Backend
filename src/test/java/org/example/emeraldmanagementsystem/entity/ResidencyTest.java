package org.example.emeraldmanagementsystem.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResidencyTest {
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 1, 10, 9, 30);

    @Test
    void dataIsVisibleFromMoveInDate() {
        assertEquals(LocalDateTime.of(2026, 1, 5, 0, 0), residency(LocalDate.of(2026, 1, 5)).dataVisibleFrom());
    }

    @Test
    void dataIsVisibleFromRegistrationWhenMoveInDateIsInTheFuture() {
        assertEquals(CREATED_AT, residency(LocalDate.of(2026, 2, 1)).dataVisibleFrom());
    }

    private Residency residency(LocalDate startDate) {
        Residency residency = new Residency();
        residency.setStartDate(startDate);
        residency.setCreatedAt(CREATED_AT);
        return residency;
    }
}

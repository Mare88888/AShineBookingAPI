package si.ashine.booking.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class CreateBookingRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void acceptsACompleteMobileBooking() {
        Set<ConstraintViolation<CreateBookingRequest>> violations = validator.validate(validMobile());
        assertTrue(violations.isEmpty());
    }

    @Test
    void acceptsMobileWithoutDistance() {
        CreateBookingRequest request = new CreateBookingRequest(
                "Ana",
                "ana@example.com",
                null,
                null,
                "detailing",
                "detail-standard",
                "mobile",
                null,
                "Cesta 12, 2000 Maribor",
                LocalDate.of(2026, 10, 20),
                Instant.parse("2026-10-20T07:00:00Z"),
                null,
                "sl"
        );
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsMobileWithoutStreetAddress() {
        CreateBookingRequest request = new CreateBookingRequest(
                "Ana",
                "ana@example.com",
                null,
                null,
                "detailing",
                "detail-standard",
                "mobile",
                "25",
                "   ",
                LocalDate.of(2026, 10, 20),
                Instant.parse("2026-10-20T07:00:00Z"),
                null,
                "sl"
        );
        Set<ConstraintViolation<CreateBookingRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> "streetAddress".equals(v.getPropertyPath().toString())));
    }

    @Test
    void rejectsInvalidServiceCode() {
        CreateBookingRequest request = new CreateBookingRequest(
                "Ana",
                "ana@example.com",
                null,
                null,
                "detailing",
                "not-a-package",
                "our-location",
                null,
                null,
                null,
                Instant.parse("2026-10-20T07:00:00Z"),
                null,
                "en"
        );
        assertFalse(validator.validate(request).isEmpty());
    }

    private static CreateBookingRequest validMobile() {
        return new CreateBookingRequest(
                "Ana",
                "ana@example.com",
                "+386 70 123 456",
                null,
                "detailing",
                "detail-standard",
                "mobile",
                "25",
                "Cesta 12, 2000 Maribor",
                LocalDate.of(2026, 10, 20),
                Instant.parse("2026-10-20T07:00:00Z"),
                "Park behind the house",
                "sl"
        );
    }
}

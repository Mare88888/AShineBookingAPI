package si.ashine.booking.web;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@MobileRequiresDistance
public record CreateBookingRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 64) String phone,
        @Size(max = 255) String carType,
        @NotBlank @Pattern(regexp = "cleaning|detailing|custom") String serviceCategory,
        @NotBlank
        @Pattern(regexp = "cleaning-basic|cleaning-full|cleaning-premium|detail-standard|detail-deepshine|detail-showroom|cleaning|custom")
        String serviceCode,
        @NotBlank @Pattern(regexp = "our-location|mobile") String locationType,
        @Pattern(regexp = "25|100|200") String distance,
        @Size(max = 500) String streetAddress,
        LocalDate date,
        @NotNull Instant startsAt,
        @Size(max = 4000) String message,
        @NotBlank @Pattern(regexp = "sl|en") String locale
) {
}

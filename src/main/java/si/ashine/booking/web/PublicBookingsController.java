package si.ashine.booking.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import si.ashine.booking.appointments.PublicBookingService;
import si.ashine.booking.domain.Appointment;

@RestController
@RequestMapping("/api/public/bookings")
public class PublicBookingsController {

    private final PublicBookingService bookings;

    public PublicBookingsController(PublicBookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    public ResponseEntity<CreateBookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        Appointment saved = bookings.create(request);
        CreateBookingResponse body = new CreateBookingResponse(
                saved.getId(),
                saved.getStatus().name(),
                saved.getStartsAt(),
                saved.getEndsAt(),
                saved.getServiceCode()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}

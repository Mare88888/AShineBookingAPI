package si.ashine.booking.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import si.ashine.booking.appointments.AdminAppointmentService;
import si.ashine.booking.domain.AppointmentStatus;

@RestController
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentsController {

    private final AdminAppointmentService appointments;

    public AdminAppointmentsController(AdminAppointmentService appointments) {
        this.appointments = appointments;
    }

    @GetMapping
    public List<AdminAppointmentResponse> list(
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate to,
            @RequestParam(required = false) AppointmentStatus status
    ) {
        return appointments.list(from, to, status).stream()
                .map(AdminAppointmentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public AdminAppointmentResponse get(@PathVariable long id) {
        return AdminAppointmentResponse.from(appointments.get(id));
    }

    @PatchMapping("/{id}/status")
    public AdminAppointmentResponse updateStatus(
            @PathVariable long id,
            @Valid @RequestBody PatchAppointmentStatusRequest request
    ) {
        return AdminAppointmentResponse.from(appointments.updateStatus(id, request.status()));
    }

    @PatchMapping("/{id}/schedule")
    public AdminAppointmentResponse reschedule(
            @PathVariable long id,
            @Valid @RequestBody RescheduleAppointmentRequest request
    ) {
        return AdminAppointmentResponse.from(appointments.reschedule(id, request.startsAt()));
    }
}

package si.ashine.booking.appointments;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.BlockedSlotRepository;
import si.ashine.booking.repository.ServiceOfferingRepository;
import si.ashine.booking.settings.CalendarSettingsService;

@ExtendWith(MockitoExtension.class)
class AdminAppointmentServiceRescheduleTest {

    @Mock
    private AppointmentRepository appointments;

    @Mock
    private ServiceOfferingRepository services;

    @Mock
    private BlockedSlotRepository blockedSlots;

    @Mock
    private AvailabilityCalculator calculator;

    @Mock
    private CalendarSettingsService calendarSettings;

    @InjectMocks
    private AdminAppointmentService service;

    @Test
    void rejectsAStartInThePast() {
        Appointment appointment = new Appointment();
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        when(appointments.findById(7L)).thenReturn(Optional.of(appointment));

        assertThrows(
                PastRescheduleException.class,
                () -> service.reschedule(7L, Instant.now().minusSeconds(60))
        );

        verify(services, never()).findByCode(org.mockito.ArgumentMatchers.any());
    }
}

package si.ashine.booking.blocks;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import si.ashine.booking.appointments.SlotTakenException;
import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.BlockedSlot;
import si.ashine.booking.repository.AppointmentRepository;
import si.ashine.booking.repository.BlockedSlotRepository;

@Service
public class AdminBlockedSlotService {

    private final BlockedSlotRepository blockedSlots;
    private final AppointmentRepository appointments;

    public AdminBlockedSlotService(
            BlockedSlotRepository blockedSlots,
            AppointmentRepository appointments
    ) {
        this.blockedSlots = blockedSlots;
        this.appointments = appointments;
    }

    @Transactional(readOnly = true)
    public List<BlockedSlot> list(LocalDate from, LocalDate to) {
        Instant rangeStart = from == null
                ? Instant.EPOCH
                : from.atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        Instant rangeEnd = to == null
                ? Instant.parse("9999-01-01T00:00:00Z")
                : to.plusDays(1).atStartOfDay(AvailabilityCalculator.ZONE).toInstant();
        return blockedSlots.findInRange(rangeStart, rangeEnd);
    }

    @Transactional(readOnly = true)
    public BlockedSlot get(long id) {
        return blockedSlots.findById(id)
                .orElseThrow(() -> new BlockedSlotNotFoundException(id));
    }

    @Transactional
    public BlockedSlot create(Instant startsAt, Instant endsAt, String reason) {
        rejectIfAppointmentsOccupy(startsAt, endsAt);
        BlockedSlot slot = new BlockedSlot();
        apply(slot, startsAt, endsAt, reason);
        return blockedSlots.save(slot);
    }

    @Transactional
    public BlockedSlot update(long id, Instant startsAt, Instant endsAt, String reason) {
        BlockedSlot slot = get(id);
        rejectIfAppointmentsOccupy(startsAt, endsAt);
        apply(slot, startsAt, endsAt, reason);
        return blockedSlots.save(slot);
    }

    @Transactional
    public void delete(long id) {
        BlockedSlot slot = get(id);
        blockedSlots.delete(slot);
    }

    private void rejectIfAppointmentsOccupy(Instant startsAt, Instant endsAt) {
        if (!appointments.findOccupying(startsAt, endsAt).isEmpty()) {
            throw new SlotTakenException();
        }
    }

    private static void apply(BlockedSlot slot, Instant startsAt, Instant endsAt, String reason) {
        slot.setStartsAt(startsAt);
        slot.setEndsAt(endsAt);
        slot.setReason(blankToNull(reason));
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

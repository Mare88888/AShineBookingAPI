package si.ashine.booking.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import si.ashine.booking.blocks.AdminBlockedSlotService;

@RestController
@RequestMapping("/api/admin/blocked-slots")
public class AdminBlockedSlotsController {

    private final AdminBlockedSlotService blockedSlots;

    public AdminBlockedSlotsController(AdminBlockedSlotService blockedSlots) {
        this.blockedSlots = blockedSlots;
    }

    @GetMapping
    public List<BlockedSlotResponse> list(
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate to
    ) {
        return blockedSlots.list(from, to).stream()
                .map(BlockedSlotResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public BlockedSlotResponse get(@PathVariable long id) {
        return BlockedSlotResponse.from(blockedSlots.get(id));
    }

    @PostMapping
    public ResponseEntity<BlockedSlotResponse> create(@Valid @RequestBody BlockedSlotRequest request) {
        var saved = blockedSlots.create(request.startsAt(), request.endsAt(), request.reason());
        return ResponseEntity.status(HttpStatus.CREATED).body(BlockedSlotResponse.from(saved));
    }

    @PatchMapping("/{id}")
    public BlockedSlotResponse update(
            @PathVariable long id,
            @Valid @RequestBody BlockedSlotRequest request
    ) {
        return BlockedSlotResponse.from(
                blockedSlots.update(id, request.startsAt(), request.endsAt(), request.reason())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        blockedSlots.delete(id);
        return ResponseEntity.noContent().build();
    }
}

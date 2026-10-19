package si.ashine.booking.blocks;

public class BlockedSlotNotFoundException extends RuntimeException {

    public BlockedSlotNotFoundException(long id) {
        super("Blocked slot not found: " + id);
    }
}

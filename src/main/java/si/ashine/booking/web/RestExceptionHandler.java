package si.ashine.booking.web;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import si.ashine.booking.admin.EmailTakenException;
import si.ashine.booking.admin.InvalidInviteException;
import si.ashine.booking.admin.InvalidLoginException;
import si.ashine.booking.admin.SetupClosedException;
import si.ashine.booking.admin.UnauthorizedException;
import si.ashine.booking.appointments.AppointmentNotFoundException;
import si.ashine.booking.appointments.InvalidStatusTransitionException;
import si.ashine.booking.appointments.PastRescheduleException;
import si.ashine.booking.appointments.RescheduleNotAllowedException;
import si.ashine.booking.appointments.SlotTakenException;
import si.ashine.booking.availability.InvalidAvailabilityRangeException;
import si.ashine.booking.availability.UnknownServiceCodeException;
import si.ashine.booking.blocks.BlockedSlotNotFoundException;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        String fields = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String global = ex.getBindingResult().getGlobalErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String message = Stream.of(fields, global)
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining("; "));
        if (message.isBlank()) {
            message = "Invalid request";
        }
        return ResponseEntity.badRequest().body(new ApiError(ErrorCode.VALIDATION, message));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String name = ex.getName() == null ? "value" : ex.getName();
        return ResponseEntity.badRequest()
                .body(new ApiError(ErrorCode.VALIDATION, name + ": invalid value"));
    }

    @ExceptionHandler(InvalidAvailabilityRangeException.class)
    public ResponseEntity<ApiError> handleAvailabilityRange(InvalidAvailabilityRangeException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiError(ErrorCode.VALIDATION, ex.getMessage()));
    }

    @ExceptionHandler(PastRescheduleException.class)
    public ResponseEntity<ApiError> handlePastReschedule(PastRescheduleException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiError(ErrorCode.VALIDATION, ex.getMessage()));
    }

    @ExceptionHandler(SlotTakenException.class)
    public ResponseEntity<ApiError> handleSlotTaken(SlotTakenException ex) {
        return slotTaken();
    }

    @ExceptionHandler(RateLimitedException.class)
    public ResponseEntity<ApiError> handleRateLimited(RateLimitedException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ApiError(ErrorCode.RATE_LIMITED, ex.getMessage()));
    }

    @ExceptionHandler({InvalidLoginException.class, UnauthorizedException.class})
    public ResponseEntity<ApiError> handleUnauthorized(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(ErrorCode.UNAUTHORIZED, ex.getMessage()));
    }

    @ExceptionHandler({
            AppointmentNotFoundException.class,
            BlockedSlotNotFoundException.class,
            UnknownServiceCodeException.class
    })
    public ResponseEntity<ApiError> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(ErrorCode.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(InvalidInviteException.class)
    public ResponseEntity<ApiError> handleInvalidInvite(InvalidInviteException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiError(ErrorCode.VALIDATION, ex.getMessage()));
    }

    @ExceptionHandler({
            InvalidStatusTransitionException.class,
            RescheduleNotAllowedException.class,
            SetupClosedException.class,
            EmailTakenException.class
    })
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(ErrorCode.CONFLICT, ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex) {
        if (isAppointmentOverlapConstraint(ex)) {
            return slotTaken();
        }
        throw ex;
    }

    private static ResponseEntity<ApiError> slotTaken() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(ErrorCode.SLOT_TAKEN, "This time slot is no longer available"));
    }

    private static boolean isAppointmentOverlapConstraint(Throwable error) {
        while (error != null) {
            String message = error.getMessage();
            if (message != null && message.contains("appointments_no_overlap")) {
                return true;
            }
            error = error.getCause();
        }
        return false;
    }
}

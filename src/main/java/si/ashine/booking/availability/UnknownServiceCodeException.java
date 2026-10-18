package si.ashine.booking.availability;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class UnknownServiceCodeException extends RuntimeException {

    public UnknownServiceCodeException(String serviceCode) {
        super("Unknown serviceCode: " + serviceCode);
    }
}

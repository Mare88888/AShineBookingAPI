package si.ashine.booking.web;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MobileDistanceValidator implements ConstraintValidator<MobileRequiresDistance, CreateBookingRequest> {

    @Override
    public boolean isValid(CreateBookingRequest request, ConstraintValidatorContext context) {
        if (request == null || !"mobile".equals(request.locationType())) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        String streetAddress = request.streetAddress();
        if (streetAddress == null || streetAddress.isBlank()) {
            context.buildConstraintViolationWithTemplate("street address is required when locationType is mobile")
                    .addPropertyNode("streetAddress")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}

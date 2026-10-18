package si.ashine.booking.web;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MobileDistanceValidator implements ConstraintValidator<MobileRequiresDistance, CreateBookingRequest> {

    @Override
    public boolean isValid(CreateBookingRequest request, ConstraintValidatorContext context) {
        if (request == null || !"mobile".equals(request.locationType())) {
            return true;
        }
        String distance = request.distance();
        if (distance != null && (distance.equals("25") || distance.equals("100") || distance.equals("200"))) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("distance")
                .addConstraintViolation();
        return false;
    }
}

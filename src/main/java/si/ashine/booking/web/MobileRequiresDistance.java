package si.ashine.booking.web;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MobileDistanceValidator.class)
public @interface MobileRequiresDistance {

    String message() default "street address is required when locationType is mobile";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

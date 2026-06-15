package com.tigo.store.common.validation;

import com.tigo.store.common.constants.ValidationMessages;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = AdultValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Adult {

    String message() default ValidationMessages.USER_MUST_BE_ADULT;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

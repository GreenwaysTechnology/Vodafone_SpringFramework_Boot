package com.telvora.recharge.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The value must be a plan code that exists in the catalogue right now. */
@Documented
@Constraint(validatedBy = KnownPlanCodeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface KnownPlanCode {

    String message() default "is not in the Telvora catalogue";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

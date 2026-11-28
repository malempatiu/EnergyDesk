package com.server.energydesk.auction.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target(TYPE)
@Retention(RUNTIME)
@Constraint(validatedBy = AuctionPeriodValidator.class)
@Documented
public @interface ValidAuctionPeriod {

    String message() default "Invalid auction period";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
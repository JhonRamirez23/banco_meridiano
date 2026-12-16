package com.bancomeridiano.libranza.web.validacion;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = MontoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Monto {
	String message() default "Debe estar entre el mínimo y el máximo, en múltiplos del incremento permitido";
	Class<?>[] groups() default {};
	Class<? extends Payload>[] payload() default {};
}

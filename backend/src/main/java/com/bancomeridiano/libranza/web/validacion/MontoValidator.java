package com.bancomeridiano.libranza.web.validacion;

import org.springframework.stereotype.Component;

import com.bancomeridiano.libranza.config.ReglasLibranzaProperties;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Component
public class MontoValidator implements ConstraintValidator<Monto, Long> {
	private final ReglasLibranzaProperties reglas;

	public MontoValidator(ReglasLibranzaProperties reglas) {
		this.reglas = reglas;
	}

	@Override
	public boolean isValid(Long monto, ConstraintValidatorContext context) {
		return monto == null || monto >= reglas.montoMinimo()
				&& monto <= reglas.montoMaximo()
				&& monto % reglas.incrementoMonto() == 0;
	}
}

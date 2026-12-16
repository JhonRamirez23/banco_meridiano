package com.bancomeridiano.libranza.web.validacion;

import org.springframework.stereotype.Component;

import com.bancomeridiano.libranza.config.ReglasLibranzaProperties;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Component
public class PlazoValidator implements ConstraintValidator<Plazo, Integer> {
	private final ReglasLibranzaProperties reglas;

	public PlazoValidator(ReglasLibranzaProperties reglas) {
		this.reglas = reglas;
	}

	@Override
	public boolean isValid(Integer plazo, ConstraintValidatorContext context) {
		return plazo == null || plazo >= reglas.plazoMinimo() && plazo <= reglas.plazoMaximo();
	}
}

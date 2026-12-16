package com.bancomeridiano.libranza.web;

import com.bancomeridiano.libranza.web.validacion.Monto;
import com.bancomeridiano.libranza.web.validacion.Plazo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RadicacionRequest(
		@NotNull @Monto Long monto,
		@NotNull @Plazo Integer plazoMeses,
		@NotNull @Positive Long cuotaTotalAceptada) {
}

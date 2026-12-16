package com.bancomeridiano.libranza.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CalculadoraCuotaTest {

	@Test
	void calculaElCasoP301ConLaTasaSinRedondear() {
		var resultado = new CalculadoraCuota().calcular(
				35_000_000L,
				84,
				new BigDecimal("19.5"),
				950L);

		assertThat(resultado.tasaEA()).isEqualByComparingTo("19.5");
		assertThat(resultado.tasaMensual()).isEqualByComparingTo("1.4956");
		assertThat(resultado.cuotaCredito()).isEqualTo(734_548L);
		assertThat(resultado.seguro()).isEqualTo(33_250L);
		assertThat(resultado.cuotaTotal()).isEqualTo(767_798L);
	}
}

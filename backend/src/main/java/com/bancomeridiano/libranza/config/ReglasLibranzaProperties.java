package com.bancomeridiano.libranza.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "libranza")
public record ReglasLibranzaProperties(
		List<TramoTasa> tramosTasa,
		long seguroPorMillon,
		BigDecimal porcentajeSalud,
		BigDecimal porcentajeCapacidad,
		int edadMaxima,
		long montoMinimo,
		long montoMaximo,
		long incrementoMonto,
		int plazoMinimo,
		int plazoMaximo) {

	public record TramoTasa(int plazoMinimo, int plazoMaximo, BigDecimal tasaEA) {
	}
}

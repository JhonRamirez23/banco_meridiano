package com.bancomeridiano.libranza.web;

import java.math.BigDecimal;

public record ResultadoSimulacion(
		long monto,
		int plazoMeses,
		BigDecimal tasaEA,
		BigDecimal tasaMensual,
		long cuotaCredito,
		long seguro,
		long cuotaTotal,
		boolean viable,
		String motivo) {
}

package com.bancomeridiano.libranza.web;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RadicacionResponse(
		String id,
		String estado,
		long monto,
		int plazoMeses,
		BigDecimal tasaEA,
		long cuotaCredito,
		long seguro,
		long cuotaTotal,
		String cuentaAbono,
		OffsetDateTime radicadaEn) {
}

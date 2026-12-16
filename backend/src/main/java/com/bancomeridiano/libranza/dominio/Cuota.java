package com.bancomeridiano.libranza.dominio;

import java.math.BigDecimal;

public record Cuota(
		BigDecimal tasaEA,
		BigDecimal tasaMensual,
		long cuotaCredito,
		long seguro,
		long cuotaTotal) {
}

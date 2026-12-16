package com.bancomeridiano.libranza.web;

public record SimulacionResponse(
		long montoMinimo,
		long montoMaximo,
		int plazoMinimo,
		int plazoMaximo,
		long capacidadDisponible,
		String cuentaAbono,
		ResultadoSimulacion simulacion) {
}

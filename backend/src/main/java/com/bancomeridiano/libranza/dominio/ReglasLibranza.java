package com.bancomeridiano.libranza.dominio;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;

public class ReglasLibranza {
	private static final MathContext PRECISION = MathContext.DECIMAL128;
	private static final BigDecimal CIEN = BigDecimal.valueOf(100);

	private final CalculadoraCuota calculadoraCuota;

	public ReglasLibranza(CalculadoraCuota calculadoraCuota) {
		this.calculadoraCuota = calculadoraCuota;
	}

	public long capacidadDisponible(
			long mesada,
			long cuotasVigentes,
			BigDecimal porcentajeSalud,
			BigDecimal porcentajeCapacidad) {
		BigDecimal proporcionNeta = BigDecimal.ONE.subtract(porcentajeSalud.divide(CIEN, PRECISION));
		BigDecimal mesadaNeta = BigDecimal.valueOf(mesada).multiply(proporcionNeta, PRECISION);
		BigDecimal capacidadLegal = mesadaNeta
				.multiply(porcentajeCapacidad, PRECISION)
				.divide(CIEN, PRECISION);

		return capacidadLegal.subtract(BigDecimal.valueOf(cuotasVigentes))
				.setScale(0, RoundingMode.FLOOR)
				.longValueExact();
	}

	public int plazoMaximo(
			LocalDate fechaSolicitud,
			LocalDate fechaNacimiento,
			int edadMaxima,
			int plazoMaximoConfigurado) {
		LocalDate cumpleEdadMaxima = fechaNacimiento.plusYears(edadMaxima);
		int plazoMaximo = 0;

		for (int meses = 1; meses <= plazoMaximoConfigurado; meses++) {
			if (!fechaSolicitud.plusMonths(meses).isBefore(cumpleEdadMaxima)) {
				break;
			}
			plazoMaximo = meses;
		}

		return plazoMaximo;
	}

	public long montoMaximo(
			long capacidadDisponible,
			int plazoMeses,
			BigDecimal tasaEA,
			long seguroPorMillon,
			long montoMinimo,
			long montoMaximoConfigurado,
			long incrementoMonto) {
		long indiceMinimo = montoMinimo / incrementoMonto
				+ (montoMinimo % incrementoMonto == 0 ? 0 : 1);
		long indiceMaximo = montoMaximoConfigurado / incrementoMonto;
		long montoMaximo = 0L;

		while (indiceMinimo <= indiceMaximo) {
			long indiceMedio = indiceMinimo + (indiceMaximo - indiceMinimo) / 2;
			long monto = indiceMedio * incrementoMonto;
			Cuota cuota = calculadoraCuota.calcular(monto, plazoMeses, tasaEA, seguroPorMillon);
			if (cuota.cuotaTotal() <= capacidadDisponible) {
				montoMaximo = monto;
				indiceMinimo = indiceMedio + 1;
			} else {
				indiceMaximo = indiceMedio - 1;
			}
		}

		return montoMaximo;
	}
}

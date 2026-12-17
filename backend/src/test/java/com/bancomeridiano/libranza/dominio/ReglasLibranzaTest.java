package com.bancomeridiano.libranza.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class ReglasLibranzaTest {

	private final ReglasLibranza reglas = new ReglasLibranza(new CalculadoraCuota());

	@Test
	void calculaLaCapacidadDisponibleDeP301() {
		long capacidad = reglas.capacidadDisponible(
				3_200_000L,
				610_000L,
				new BigDecimal("12"),
				new BigDecimal("50"));

		assertThat(capacidad).isEqualTo(798_000L);
	}

	@Test
	void redondeaLaCapacidadFraccionariaHaciaAbajo() {
		long capacidad = reglas.capacidadDisponible(
				1L,
				0L,
				new BigDecimal("12"),
				new BigDecimal("50"));

		assertThat(capacidad).isZero();
	}

	@Test
	void calculaElPlazoMaximoDeP302ConLaFechaLocalDelCasoVerificado() {
		int plazoMaximo = reglas.plazoMaximo(
				LocalDate.of(2026, 12, 15),
				LocalDate.of(1944, 8, 16),
				85,
				120);

		assertThat(plazoMaximo).isEqualTo(32);
	}

	@Test
	void calculaElMontoMaximoDeP301ConPlazoDe84Meses() {
		long montoMaximo = reglas.montoMaximo(
				798_000L,
				84,
				new BigDecimal("19.5"),
				950L,
				1_000_000L,
				80_000_000L,
				100_000L);

		assertThat(montoMaximo).isEqualTo(36_300_000L);
	}

	@Test
	void calculaElMontoMaximoSinRecorrerTodosLosMontos() {
		AtomicInteger calculos = new AtomicInteger();
		CalculadoraCuota calculadoraContada = new CalculadoraCuota() {
			@Override
			public Cuota calcular(long monto, int plazoMeses, BigDecimal tasaEA, long seguroPorMillon) {
				calculos.incrementAndGet();
				return super.calcular(monto, plazoMeses, tasaEA, seguroPorMillon);
			}
		};
		ReglasLibranza reglasConContador = new ReglasLibranza(calculadoraContada);

		long montoMaximo = reglasConContador.montoMaximo(
				798_000L,
				84,
				new BigDecimal("19.5"),
				950L,
				1_000_000L,
				80_000_000L,
				100_000L);

		assertThat(montoMaximo).isEqualTo(36_300_000L);
		assertThat(calculos.get()).isLessThanOrEqualTo(10);
	}

	@Test
	void devuelveCeroCuandoNiElMontoMinimoCabe() {
		long montoMaximo = reglas.montoMaximo(
				0L,
				84,
				new BigDecimal("19.5"),
				950L,
				1_000_000L,
				80_000_000L,
				100_000L);

		assertThat(montoMaximo).isZero();
	}
}

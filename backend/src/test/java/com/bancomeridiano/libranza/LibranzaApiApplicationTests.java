package com.bancomeridiano.libranza;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.bancomeridiano.libranza.config.ReglasLibranzaProperties;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class LibranzaApiApplicationTests {
	@Autowired
	private ReglasLibranzaProperties reglas;

	@Autowired
	private Clock clock;

	@Test
	void contextLoads() {
	}

	@Test
	void cargaLasReglasDeNegocioDesdeLaConfiguracion() {
		assertThat(reglas.tramosTasa()).hasSize(3);
		assertThat(reglas.seguroPorMillon()).isEqualTo(950L);
		assertThat(reglas.porcentajeSalud()).isEqualByComparingTo("12");
		assertThat(reglas.porcentajeCapacidad()).isEqualByComparingTo("50");
		assertThat(reglas.edadMaxima()).isEqualTo(85);
		assertThat(reglas.montoMinimo()).isEqualTo(1_000_000L);
		assertThat(reglas.montoMaximo()).isEqualTo(80_000_000L);
		assertThat(reglas.incrementoMonto()).isEqualTo(100_000L);
		assertThat(reglas.plazoMinimo()).isEqualTo(12);
		assertThat(reglas.plazoMaximo()).isEqualTo(120);
	}

	@Test
	void usaLaZonaHorariaDeBogota() {
		assertThat(clock.getZone().getId()).isEqualTo("America/Bogota");
	}

}

package com.bancomeridiano.libranza;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.r2dbc.core.DatabaseClient;

import reactor.test.StepVerifier;

import com.bancomeridiano.libranza.config.ReglasLibranzaProperties;
import com.bancomeridiano.libranza.datos.LibranzaRepository;
import com.bancomeridiano.libranza.datos.PensionadoRepository;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class LibranzaApiApplicationTests {
	@Autowired
	private ReglasLibranzaProperties reglas;

	@Autowired
	private Clock clock;

	@Autowired
	private DatabaseClient databaseClient;

	@Autowired
	private PensionadoRepository pensionadoRepository;

	@Autowired
	private LibranzaRepository libranzaRepository;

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

	@Test
	void inicializaLosDatosDePensionadosYLibranzas() {
		StepVerifier.create(databaseClient.sql("SELECT COUNT(*) FROM pensionado")
				.map((row, metadata) -> row.get(0, Long.class))
				.one())
			.expectNext(4L)
			.verifyComplete();

		StepVerifier.create(databaseClient.sql("SELECT COUNT(*) FROM libranza")
				.map((row, metadata) -> row.get(0, Long.class))
				.one())
			.expectNext(6L)
			.verifyComplete();

		StepVerifier.create(databaseClient.sql(
					"SELECT radicada_clave FROM libranza WHERE id = 'L-9005'")
				.map((row, metadata) -> row.get(0, String.class))
				.one())
			.expectNext("P-304")
			.verifyComplete();
	}

	@Test
	void mapeaLasEntidadesR2dbcSobreLosDatosIniciales() {
		StepVerifier.create(pensionadoRepository.findById("P-301"))
			.expectNextMatches(pensionado -> pensionado.getMesada() == 3_200_000L
					&& pensionado.getFechaNacimiento().toString().equals("1956-03-14"))
			.verifyComplete();

		StepVerifier.create(libranzaRepository.findAllByPensionadoIdAndEstado("P-301", "VIGENTE"))
			.expectNextMatches(libranza -> libranza.getId().equals("L-9001")
					&& libranza.getCuotaMensual() == 610_000L)
			.verifyComplete();
	}

}

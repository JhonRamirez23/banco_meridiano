package com.bancomeridiano.libranza.web;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.bancomeridiano.libranza.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class LibranzaApiTest {
	@Autowired
	private WebTestClient webTestClient;

	@Test
	void simulaElCasoP301YEnmascaraLaCuenta() {
		webTestClient.post()
				.uri("/api/v1/libranzas/simulaciones")
				.header("X-Pensionado-Id", "P-301")
				.contentType(APPLICATION_JSON)
				.bodyValue("""
						{"monto":35000000,"plazoMeses":84}
						""")
				.exchange()
				.expectStatus().isOk()
				.expectHeader().valueEquals("Cache-Control", "no-store")
				.expectBody()
				.jsonPath("$.montoMaximo").isEqualTo(36_300_000)
				.jsonPath("$.capacidadDisponible").isEqualTo(798_000)
				.jsonPath("$.cuentaAbono").isEqualTo("XXXX2345")
				.jsonPath("$.simulacion.tasaEA").isEqualTo(19.5)
				.jsonPath("$.simulacion.tasaMensual").isEqualTo(1.4956)
				.jsonPath("$.simulacion.cuotaCredito").isEqualTo(734_548)
				.jsonPath("$.simulacion.seguro").isEqualTo(33_250)
				.jsonPath("$.simulacion.cuotaTotal").isEqualTo(767_798)
				.jsonPath("$.simulacion.viable").isEqualTo(true);
	}

	@Test
	void informaLosErroresDeValidacionComoProblemJson() {
		webTestClient.post()
				.uri("/api/v1/libranzas/simulaciones")
				.header("X-Pensionado-Id", "P-301")
				.contentType(APPLICATION_JSON)
				.bodyValue("""
						{"monto":999999,"plazoMeses":84}
						""")
				.exchange()
				.expectStatus().isBadRequest()
				.expectHeader().contentType(APPLICATION_PROBLEM_JSON)
				.expectBody()
				.jsonPath("$.status").isEqualTo(400)
				.jsonPath("$.errores[0].campo").isEqualTo("monto");
	}

	@Test
	void rechazaUnaPeticionSinIdentidad() {
		webTestClient.post()
				.uri("/api/v1/libranzas/simulaciones")
				.exchange()
				.expectStatus().isBadRequest()
				.expectHeader().contentType(APPLICATION_PROBLEM_JSON);
	}

	@Test
	void responde404CuandoNoExisteElPensionado() {
		webTestClient.post()
				.uri("/api/v1/libranzas/simulaciones")
				.header("X-Pensionado-Id", "P-999")
				.exchange()
				.expectStatus().isNotFound()
				.expectHeader().contentType(APPLICATION_PROBLEM_JSON);
	}

	@Test
	void radicaConLasCondicionesRecalculadasPorElServidor() {
		webTestClient.post()
				.uri("/api/v1/libranzas")
				.header("X-Pensionado-Id", "P-302")
				.contentType(APPLICATION_JSON)
				.bodyValue("""
						{"monto":1000000,"plazoMeses":12,"cuotaTotalAceptada":91506}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectHeader().valueEquals("Cache-Control", "no-store")
				.expectBody()
				.jsonPath("$.estado").isEqualTo("RADICADA")
				.jsonPath("$.monto").isEqualTo(1_000_000)
				.jsonPath("$.plazoMeses").isEqualTo(12)
				.jsonPath("$.cuotaCredito").isEqualTo(90_556)
				.jsonPath("$.seguro").isEqualTo(950)
				.jsonPath("$.cuotaTotal").isEqualTo(91_506)
				.jsonPath("$.cuentaAbono").isEqualTo("XXXX0981");
	}
}

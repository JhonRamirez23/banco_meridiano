package com.bancomeridiano.libranza.web;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bancomeridiano.libranza.config.ReglasLibranzaProperties;
import com.bancomeridiano.libranza.datos.Libranza;
import com.bancomeridiano.libranza.datos.Pensionado;
import com.bancomeridiano.libranza.datos.ResumenLibranzas;
import com.bancomeridiano.libranza.dominio.CalculadoraCuota;
import com.bancomeridiano.libranza.dominio.Cuota;
import com.bancomeridiano.libranza.dominio.ReglasLibranza;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/libranzas")
public class LibranzaController {
	private final R2dbcEntityTemplate entityTemplate;
	private final DatabaseClient databaseClient;
	private final ReglasLibranzaProperties propiedades;
	private final ReglasLibranza reglas;
	private final CalculadoraCuota calculadora;
	private final Clock clock;

	public LibranzaController(
			R2dbcEntityTemplate entityTemplate,
			DatabaseClient databaseClient,
			ReglasLibranzaProperties propiedades,
			ReglasLibranza reglas,
			CalculadoraCuota calculadora,
			Clock clock) {
		this.entityTemplate = entityTemplate;
		this.databaseClient = databaseClient;
		this.propiedades = propiedades;
		this.reglas = reglas;
		this.calculadora = calculadora;
		this.clock = clock;
	}

	@PostMapping("/simulaciones")
	public Mono<ResponseEntity<SimulacionResponse>> simular(
			@RequestHeader(name = "X-Pensionado-Id", required = false) String pensionadoId,
			@RequestBody(required = false) @Valid SimulacionRequest solicitud) {
		if (pensionadoId == null || pensionadoId.isBlank()) {
			return Mono.error(new ErrorApi(HttpStatus.BAD_REQUEST, "PENSIONADO_ID_REQUERIDO",
					"Falta la identidad del pensionado."));
		}

		return cargarContextoPensionado(pensionadoId)
				.map(contexto -> crearSimulacion(contexto.pensionado(), contexto.resumen(), solicitud))
				.map(respuesta -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(respuesta));
	}

	@PostMapping
	@Transactional
	public Mono<ResponseEntity<RadicacionResponse>> radicar(
			@RequestHeader(name = "X-Pensionado-Id", required = false) String pensionadoId,
			@RequestBody @Valid RadicacionRequest solicitud) {
		if (pensionadoId == null || pensionadoId.isBlank()) {
			return Mono.error(new ErrorApi(HttpStatus.BAD_REQUEST, "PENSIONADO_ID_REQUERIDO",
					"Falta la identidad del pensionado."));
		}

		return cargarContextoPensionado(pensionadoId)
				.flatMap(contexto -> validarYGuardar(contexto.pensionado(), contexto.resumen(), solicitud))
				.map(respuesta -> ResponseEntity.status(HttpStatus.CREATED)
						.cacheControl(CacheControl.noStore())
						.body(respuesta));
	}

	private Mono<ContextoPensionado> cargarContextoPensionado(String pensionadoId) {
		return databaseClient.sql("""
				SELECT p.id, p.documento, p.nombre, p.fecha_nacimiento, p.mesada, p.cuenta_abono,
				       COALESCE(SUM(l.cuota_mensual) FILTER (WHERE l.estado = 'VIGENTE'), 0) AS cuotas_vigentes,
				       COALESCE(BOOL_OR(l.estado = 'RADICADA'), FALSE) AS solicitud_en_curso
				FROM pensionado p
				LEFT JOIN libranza l ON l.pensionado_id = p.id
				WHERE p.id = :pensionadoId
				GROUP BY p.id, p.documento, p.nombre, p.fecha_nacimiento, p.mesada, p.cuenta_abono
				""")
				.bind("pensionadoId", pensionadoId)
				.map((row, metadata) -> {
					Pensionado pensionado = new Pensionado(
							row.get("id", String.class),
							row.get("documento", String.class),
							row.get("nombre", String.class),
							row.get("fecha_nacimiento", LocalDate.class),
							row.get("mesada", Long.class),
							row.get("cuenta_abono", String.class));
					ResumenLibranzas resumen = new ResumenLibranzas(
							java.util.Objects.requireNonNullElse(row.get("cuotas_vigentes", Long.class), 0L),
							Boolean.TRUE.equals(row.get("solicitud_en_curso", Boolean.class)));
					return new ContextoPensionado(pensionado, resumen);
				})
				.one()
				.switchIfEmpty(Mono.error(new ErrorApi(HttpStatus.NOT_FOUND, "PENSIONADO_NO_ENCONTRADO",
						"No existe el pensionado solicitado.")));
	}

	private SimulacionResponse crearSimulacion(
			Pensionado pensionado,
			ResumenLibranzas resumen,
			SimulacionRequest solicitud) {
		long capacidad = capacidadDisponible(pensionado, resumen);
		int plazoMaximo = plazoMaximo(pensionado);
		int plazoParaMaximo = solicitud != null && solicitud.plazoMeses() != null
				? solicitud.plazoMeses() : plazoMaximo;
		long montoMaximo = plazoParaMaximo < propiedades.plazoMinimo()
				? 0L
				: reglas.montoMaximo(capacidad, plazoParaMaximo, tasaEA(plazoParaMaximo),
						propiedades.seguroPorMillon(), propiedades.montoMinimo(),
						propiedades.montoMaximo(), propiedades.incrementoMonto());

		ResultadoSimulacion detalle = null;
		if (solicitud != null && solicitud.monto() != null && solicitud.plazoMeses() != null) {
			Cuota cuota = calculadora.calcular(solicitud.monto(), solicitud.plazoMeses(),
					tasaEA(solicitud.plazoMeses()), propiedades.seguroPorMillon());
			String motivo = motivo(resumen, solicitud.plazoMeses(), plazoMaximo, cuota.cuotaTotal(), capacidad);
			detalle = new ResultadoSimulacion(solicitud.monto(), solicitud.plazoMeses(), cuota.tasaEA(),
					cuota.tasaMensual(), cuota.cuotaCredito(), cuota.seguro(), cuota.cuotaTotal(),
					motivo == null, motivo);
		}

		return new SimulacionResponse(propiedades.montoMinimo(), montoMaximo, propiedades.plazoMinimo(),
				plazoMaximo, capacidad, enmascarar(pensionado.getCuentaAbono()), detalle);
	}

	private Mono<RadicacionResponse> validarYGuardar(
			Pensionado pensionado,
			ResumenLibranzas resumen,
			RadicacionRequest solicitud) {
		long capacidad = capacidadDisponible(pensionado, resumen);
		int plazoMaximo = plazoMaximo(pensionado);
		if (resumen.solicitudEnCurso()) {
			return Mono.error(new ErrorApi(HttpStatus.UNPROCESSABLE_ENTITY, "SOLICITUD_EN_CURSO",
					"Ya hay una solicitud en curso."));
		}
		if (solicitud.plazoMeses() > plazoMaximo) {
			return Mono.error(new ErrorApi(HttpStatus.UNPROCESSABLE_ENTITY, "PLAZO_EXCEDE_EDAD",
					"El plazo supera la edad máxima asegurada."));
		}

		Cuota cuota = calculadora.calcular(solicitud.monto(), solicitud.plazoMeses(),
				tasaEA(solicitud.plazoMeses()), propiedades.seguroPorMillon());
		if (cuota.cuotaTotal() > capacidad) {
			return Mono.error(new ErrorApi(HttpStatus.UNPROCESSABLE_ENTITY, "CAPACIDAD_INSUFICIENTE",
					"La cuota supera la capacidad disponible."));
		}
		if (cuota.cuotaTotal() != solicitud.cuotaTotalAceptada()) {
			return Mono.error(new ErrorApi(HttpStatus.UNPROCESSABLE_ENTITY, "CUOTA_DESACTUALIZADA",
					"La cuota aceptada no coincide con la simulación actual."));
		}

		OffsetDateTime radicadaEn = OffsetDateTime.now(clock);
		return databaseClient.sql("SELECT nextval('libranza_codigo_seq')")
				.map((row, metadata) -> row.get(0, Long.class))
				.one()
				.flatMap(secuencia -> guardarLibranza(pensionado, solicitud, cuota, radicadaEn, secuencia));
	}

	private Mono<RadicacionResponse> guardarLibranza(
			Pensionado pensionado,
			RadicacionRequest solicitud,
			Cuota cuota,
			OffsetDateTime radicadaEn,
			long secuencia) {
		String id = "LB-" + LocalDate.now(clock).format(DateTimeFormatter.BASIC_ISO_DATE)
				+ "-" + String.format("%06d", secuencia);
		Libranza libranza = new Libranza(id, pensionado.getId(), "Banco Meridiano", cuota.cuotaTotal(),
				"RADICADA", pensionado.getId(), solicitud.monto(), solicitud.plazoMeses(), cuota.tasaEA(),
				cuota.cuotaCredito(), cuota.seguro(), radicadaEn);

		return entityTemplate.insert(libranza)
				.map(guardada -> new RadicacionResponse(guardada.getId(), guardada.getEstado(), guardada.getMonto(),
						guardada.getPlazoMeses(), guardada.getTasaEa(), guardada.getCuotaCredito(), guardada.getSeguro(),
						guardada.getCuotaMensual(), enmascarar(pensionado.getCuentaAbono()), guardada.getRadicadaEn()));
	}

	private long capacidadDisponible(Pensionado pensionado, ResumenLibranzas resumen) {
		return reglas.capacidadDisponible(pensionado.getMesada(), resumen.cuotasVigentes(),
				propiedades.porcentajeSalud(), propiedades.porcentajeCapacidad());
	}

	private int plazoMaximo(Pensionado pensionado) {
		return reglas.plazoMaximo(LocalDate.now(clock), pensionado.getFechaNacimiento(),
				propiedades.edadMaxima(), propiedades.plazoMaximo());
	}

	private BigDecimal tasaEA(int plazoMeses) {
		return propiedades.tramosTasa().stream()
				.filter(tramo -> plazoMeses >= tramo.plazoMinimo() && plazoMeses <= tramo.plazoMaximo())
				.map(ReglasLibranzaProperties.TramoTasa::tasaEA)
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("No existe una tasa configurada para el plazo."));
	}

	private String motivo(ResumenLibranzas resumen, int plazo, int plazoMaximo, long cuotaTotal, long capacidad) {
		if (resumen.solicitudEnCurso()) {
			return "SOLICITUD_EN_CURSO";
		}
		if (plazo > plazoMaximo) {
			return "PLAZO_EXCEDE_EDAD";
		}
		if (cuotaTotal > capacidad) {
			return "CAPACIDAD_INSUFICIENTE";
		}
		return null;
	}

	private String enmascarar(String cuenta) {
		return "XXXX" + cuenta.substring(Math.max(0, cuenta.length() - 4));
	}

	private record ContextoPensionado(Pensionado pensionado, ResumenLibranzas resumen) {
	}
}

package com.bancomeridiano.libranza.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.server.ServerWebInputException;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {
	@ExceptionHandler(ErrorApi.class)
	ResponseEntity<ProblemDetail> manejarErrorApi(ErrorApi error) {
		return respuesta(error.estado(), error.codigo(), "Solicitud no procesada", error.getMessage(), List.of());
	}

	@ExceptionHandler(WebExchangeBindException.class)
	ResponseEntity<ProblemDetail> manejarValidacion(WebExchangeBindException error) {
		List<ErrorCampo> errores = error.getFieldErrors().stream()
				.map(this::aErrorCampo)
				.toList();
		return respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Datos inválidos",
				"Uno o más campos no cumplen el formato o rango permitido.", errores);
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	ResponseEntity<ProblemDetail> manejarValidacionMetodo(HandlerMethodValidationException error) {
		return respuesta(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", "Datos inválidos",
				"Uno o más campos no cumplen el formato o rango permitido.", List.of());
	}

	@ExceptionHandler(ServerWebInputException.class)
	ResponseEntity<ProblemDetail> manejarEntrada(ServerWebInputException error) {
		return respuesta(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", "Solicitud inválida",
				"El cuerpo de la solicitud no tiene un formato válido.", List.of());
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ProblemDetail> manejarErrorInesperado(Exception error) {
		if (esViolacionDeSolicitudEnCurso(error)) {
			return respuesta(HttpStatus.UNPROCESSABLE_ENTITY, "SOLICITUD_EN_CURSO", "Solicitud no procesada",
					"Ya hay una solicitud en curso.", List.of());
		}
		log.error("Error interno al procesar la solicitud", error);
		return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO", "Error interno",
				"No fue posible procesar la solicitud.", List.of());
	}

	private boolean esViolacionDeSolicitudEnCurso(Throwable error) {
		for (Throwable actual = error; actual != null; actual = actual.getCause()) {
			if (actual.getMessage() != null
					&& actual.getMessage().contains("ux_libranza_radicada_clave")) {
				return true;
			}
		}
		return false;
	}

	private ErrorCampo aErrorCampo(FieldError error) {
		return new ErrorCampo(error.getField(), error.getDefaultMessage());
	}

	private ResponseEntity<ProblemDetail> respuesta(
			HttpStatus estado,
			String codigo,
			String titulo,
			String detalle,
			List<ErrorCampo> errores) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
		problema.setType(URI.create("about:blank"));
		problema.setTitle(titulo);
		problema.setProperty("codigo", codigo);
		if (!errores.isEmpty()) {
			problema.setProperty("errores", errores);
		}
		HttpHeaders cabeceras = new HttpHeaders();
		cabeceras.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		cabeceras.setCacheControl(CacheControl.noStore());
		return new ResponseEntity<>(problema, cabeceras, estado);
	}
}

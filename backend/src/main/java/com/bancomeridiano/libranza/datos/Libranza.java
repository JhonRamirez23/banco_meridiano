package com.bancomeridiano.libranza.datos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table("libranza")
public class Libranza {
	@Id
	private String id;
	private String pensionadoId;
	private String entidad;
	private long cuotaMensual;
	private String estado;
	private String radicadaClave;
	private Long monto;
	private Integer plazoMeses;
	private BigDecimal tasaEa;
	private Long cuotaCredito;
	private Long seguro;
	private OffsetDateTime radicadaEn;
}

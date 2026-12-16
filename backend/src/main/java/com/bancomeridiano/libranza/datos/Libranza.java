package com.bancomeridiano.libranza.datos;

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
}

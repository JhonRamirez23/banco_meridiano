package com.bancomeridiano.libranza.datos;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Table("pensionado")
public class Pensionado {
	@Id
	private String id;
	private String documento;
	private String nombre;
	private LocalDate fechaNacimiento;
	private long mesada;
	private String cuentaAbono;
}

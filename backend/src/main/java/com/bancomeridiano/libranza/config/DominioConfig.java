package com.bancomeridiano.libranza.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bancomeridiano.libranza.dominio.CalculadoraCuota;
import com.bancomeridiano.libranza.dominio.ReglasLibranza;

@Configuration(proxyBeanMethods = false)
public class DominioConfig {
	@Bean
	CalculadoraCuota calculadoraCuota() {
		return new CalculadoraCuota();
	}

	@Bean
	ReglasLibranza reglasLibranza(CalculadoraCuota calculadoraCuota) {
		return new ReglasLibranza(calculadoraCuota);
	}
}

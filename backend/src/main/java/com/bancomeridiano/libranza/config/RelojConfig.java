package com.bancomeridiano.libranza.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class RelojConfig {
	@Bean
	Clock clock() {
		return Clock.system(ZoneId.of("America/Bogota"));
	}
}

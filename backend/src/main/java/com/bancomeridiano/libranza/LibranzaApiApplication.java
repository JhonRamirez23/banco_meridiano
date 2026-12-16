package com.bancomeridiano.libranza;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LibranzaApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(LibranzaApiApplication.class, args);
	}

}

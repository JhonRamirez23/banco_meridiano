package com.bancomeridiano.libranza;

import org.springframework.boot.SpringApplication;

public class TestLibranzaApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(LibranzaApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

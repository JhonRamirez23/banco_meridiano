package com.bancomeridiano.libranza.datos;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;

public interface LibranzaRepository extends ReactiveCrudRepository<Libranza, String> {
	Flux<Libranza> findAllByPensionadoIdAndEstado(String pensionadoId, String estado);
}

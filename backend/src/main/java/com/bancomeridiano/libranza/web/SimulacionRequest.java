package com.bancomeridiano.libranza.web;

import com.bancomeridiano.libranza.web.validacion.Monto;
import com.bancomeridiano.libranza.web.validacion.Plazo;

public record SimulacionRequest(@Monto Long monto, @Plazo Integer plazoMeses) {
}

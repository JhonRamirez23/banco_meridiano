package com.bancomeridiano.libranza.dominio;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class CalculadoraCuota {
	private static final MathContext PRECISION = MathContext.DECIMAL128;
	private static final BigDecimal CIEN = BigDecimal.valueOf(100);
	private static final BigDecimal UN_MILLON = BigDecimal.valueOf(1_000_000);

	public Cuota calcular(long monto, int plazoMeses, BigDecimal tasaEA, long seguroPorMillon) {
		BigDecimal tasaAnualDecimal = tasaEA.divide(CIEN, PRECISION);
		BigDecimal tasaMensualDecimal = BigDecimal.valueOf(
				Math.pow(1.0 + tasaAnualDecimal.doubleValue(), 1.0 / 12.0) - 1.0);
		BigDecimal factorDescuento = BigDecimal.ONE.add(tasaMensualDecimal, PRECISION)
				.pow(-plazoMeses, PRECISION);
		BigDecimal cuotaSinRedondear = BigDecimal.valueOf(monto)
				.multiply(tasaMensualDecimal, PRECISION)
				.divide(BigDecimal.ONE.subtract(factorDescuento, PRECISION), PRECISION);
		long cuotaCredito = cuotaSinRedondear.setScale(0, RoundingMode.CEILING).longValueExact();

		long seguro = BigDecimal.valueOf(monto)
				.multiply(BigDecimal.valueOf(seguroPorMillon), PRECISION)
				.divide(UN_MILLON, PRECISION)
				.setScale(0, RoundingMode.CEILING)
				.longValueExact();
		BigDecimal tasaMensualPresentacion = tasaMensualDecimal.multiply(CIEN, PRECISION)
				.setScale(4, RoundingMode.HALF_UP);

		return new Cuota(
				tasaEA,
				tasaMensualPresentacion,
				cuotaCredito,
				seguro,
				Math.addExact(cuotaCredito, seguro));
	}
}

package com.conversor.strategy;

import com.conversor.model.ResultadoConversion;
import com.conversor.model.TasaCambio;

/**
 * Implementación concreta del patrón Strategy.
 * Realiza la conversión directa multiplicando el monto por la tasa de cambio.
 *
 * Fórmula: montoConvertido = monto * tasa
 */
public class ConversionDirectaStrategy implements ConversionStrategy {

    @Override
    public ResultadoConversion convertir(double monto, TasaCambio tasa, boolean truncado) {
        double resultado = monto * tasa.getTasa();
        return new ResultadoConversion(monto, resultado, tasa, truncado);
    }
}

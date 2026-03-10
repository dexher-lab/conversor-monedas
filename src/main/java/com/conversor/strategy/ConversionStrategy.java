package com.conversor.strategy;

import com.conversor.model.ResultadoConversion;
import com.conversor.model.TasaCambio;

/**
 * Interfaz del patrón Strategy para la conversión de monedas.
 *
 * Permite definir distintos algoritmos de conversión de forma intercambiable.
 * En el MVP se utiliza la estrategia de conversión directa, pero la arquitectura
 * permite agregar nuevas estrategias (p. ej. conversión con comisión bancaria,
 * conversión con redondeo personalizado, etc.) sin modificar el código cliente.
 */
public interface ConversionStrategy {

    /**
     * Ejecuta la conversión del monto dado usando la tasa de cambio proporcionada.
     *
     * @param monto     Monto a convertir (ya validado y normalizado).
     * @param tasa      Tasa de cambio entre moneda origen y destino.
     * @param truncado  Indica si el monto original fue aproximado antes de llegar aquí.
     * @return          Resultado completo de la conversión.
     */
    ResultadoConversion convertir(double monto, TasaCambio tasa, boolean truncado);
}

package com.conversor.repository;

import com.conversor.model.TasaCambio;
import com.conversor.model.Moneda;

/**
 * Interfaz del repositorio de tasas de cambio.
 *
 * Abstrae la fuente de datos (API externa, caché local, archivo, etc.)
 * del resto de la aplicación. Permite sustituir la implementación
 * sin afectar las capas superiores.
 */
public interface TasaCambioRepository {

    /**
     * Obtiene la tasa de cambio entre dos monedas.
     *
     * @param origen  Moneda de origen.
     * @param destino Moneda de destino.
     * @return        TasaCambio con la relación entre ambas monedas.
     * @throws Exception Si la API no responde o las monedas no son válidas.
     */
    TasaCambio obtenerTasa(Moneda origen, Moneda destino) throws Exception;
}

package com.conversor.service;

import com.conversor.model.Moneda;
import com.conversor.model.ResultadoConversion;

import java.util.List;

/**
 * Interfaz del servicio de conversión de monedas.
 *
 * Define el contrato de negocio de la aplicación.
 * Permite sustituir implementaciones (p. ej. mock para tests)
 * sin modificar las capas de UI o repositorio.
 */
public interface MonedaService {

    /**
     * Devuelve el catálogo de monedas disponibles para convertir.
     *
     * @return Lista de monedas soportadas por el sistema.
     */
    List<Moneda> obtenerMonedasDisponibles();

    /**
     * Convierte un monto de una moneda a otra.
     *
     * @param montoTexto   Texto con el monto ingresado por el usuario (sin validar).
     * @param codigoOrigen Código ISO 4217 de la moneda origen.
     * @param codigoDestino Código ISO 4217 de la moneda destino.
     * @return             Resultado de la conversión con todos sus datos.
     * @throws Exception   Si la conversión falla (error de red, moneda inválida, etc.).
     */
    ResultadoConversion convertir(String montoTexto,
                                   String codigoOrigen,
                                   String codigoDestino) throws Exception;
}

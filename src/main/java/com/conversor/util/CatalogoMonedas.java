package com.conversor.util;

import com.conversor.model.Moneda;

import java.util.List;

/**
 * Catálogo de las 10 monedas disponibles para conversión.
 *
 * Incluye obligatoriamente:
 *  - COP (Colombia), BRL (Brasil), USD (EEUU), MXN (México)
 *  y las 6 más populares a nivel mundial.
 *
 * El catálogo es fijo en el MVP. Para agregar monedas, basta
 * con añadirlas a esta lista sin modificar otras capas.
 */
public final class CatalogoMonedas {

    private CatalogoMonedas() {
        throw new UnsupportedOperationException("Clase de utilidad - no instanciar.");
    }

    /**
     * Devuelve la lista completa de monedas soportadas por el sistema.
     */
    public static List<Moneda> obtener() {
        return List.of(
            new Moneda("USD", "Dólar estadounidense"),
            new Moneda("EUR", "Euro"),
            new Moneda("GBP", "Libra esterlina"),
            new Moneda("JPY", "Yen japonés"),
            new Moneda("CNY", "Yuan chino"),
            new Moneda("CAD", "Dólar canadiense"),
            new Moneda("COP", "Peso colombiano"),
            new Moneda("BRL", "Real brasileño"),
            new Moneda("MXN", "Peso mexicano"),
            new Moneda("ARS", "Peso argentino")
        );
    }
}

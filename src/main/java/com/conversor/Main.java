package com.conversor;

import com.conversor.repository.ExchangeRateApiRepository;
import com.conversor.repository.TasaCambioRepository;
import com.conversor.service.MonedaService;
import com.conversor.service.MonedaServiceImpl;
import com.conversor.strategy.ConversionDirectaStrategy;
import com.conversor.strategy.ConversionStrategy;
import com.conversor.ui.ConsolaUI;
import com.conversor.util.CatalogoMonedas;

/**
 * Punto de entrada principal del Conversor de Monedas.
 *
 * Configura y ensambla todas las capas de la aplicación (inyección de
 * dependencias manual) y lanza la interfaz de consola.
 *
 * Arquitectura por capas:
 *   Main → UI → Service → Repository (API) + Strategy (conversión)
 *
 * Para sustituir cualquier componente (p. ej. cambiar la API, cambiar
 * la estrategia de conversión) basta con modificar este métod sin
 * tocar ninguna otra clase.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Repositorio: fuente de tasas de cambio (API externa sin API KEY)
        TasaCambioRepository repository = new ExchangeRateApiRepository();

        // 2. Estrategia: algoritmo de conversión (patrón Strategy)
        //    Para cambiar a otra estrategia: new ConversionConComisionStrategy(0.02)
        ConversionStrategy strategy = new ConversionDirectaStrategy();

        // 3. Servicio: lógica de negocio + validaciones
        MonedaService servicio = new MonedaServiceImpl(
            repository,
            strategy,
            CatalogoMonedas.obtener()
        );

        // 4. UI: interfaz de consola
        ConsolaUI ui = new ConsolaUI(servicio);

        // 5. Iniciar aplicación
        ui.iniciar();
    }
}

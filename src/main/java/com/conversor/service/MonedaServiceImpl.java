package com.conversor.service;

import com.conversor.model.Moneda;
import com.conversor.model.ResultadoConversion;
import com.conversor.model.TasaCambio;
import com.conversor.repository.TasaCambioRepository;
import com.conversor.security.InputSanitizer;
import com.conversor.strategy.ConversionStrategy;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de conversión de monedas.
 *
 * Orquesta: validación de entradas, consulta al repositorio (API),
 * ejecución de la estrategia de conversión y retorno del resultado.
 *
 * Inyección de dependencias por constructor para facilitar testing
 * y cumplir con el principio de inversión de dependencias (SOLID).
 */
public class MonedaServiceImpl implements MonedaService {

    private static final int MAX_DECIMALES = 3;

    private final TasaCambioRepository  repository;
    private final ConversionStrategy    strategy;
    private final List<Moneda>          monedasDisponibles;

    /** Mapa rápido código -> Moneda para búsqueda O(1) */
    private final Map<String, Moneda> mapMonedas;

    public MonedaServiceImpl(TasaCambioRepository repository,
                              ConversionStrategy strategy,
                              List<Moneda> monedasDisponibles) {
        this.repository         = repository;
        this.strategy           = strategy;
        this.monedasDisponibles = monedasDisponibles;
        this.mapMonedas = monedasDisponibles.stream()
                .collect(Collectors.toMap(Moneda::getCodigo, Function.identity()));
    }

    @Override
    public List<Moneda> obtenerMonedasDisponibles() {
        return monedasDisponibles;
    }

    @Override
    public ResultadoConversion convertir(String montoTexto,
                                          String codigoOrigen,
                                          String codigoDestino) throws Exception {

        // --- 1. Sanitizar y validar entradas ---
        String montoSanitizado = InputSanitizer.sanitizarMonto(montoTexto);
        double monto;
        try {
            monto = Double.parseDouble(montoSanitizado);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El valor ingresado no es un número válido.");
        }

        // Validar que no sea negativo
        if (monto < 0) {
            throw new IllegalArgumentException(
                "El monto no puede ser negativo. Ingrese un valor positivo.");
        }

        // Validar que no sea cero
        if (monto == 0) {
            throw new IllegalArgumentException(
                "El monto no puede ser cero.");
        }

        // --- 2. Detectar y aproximar si tiene más de MAX_DECIMALES decimales ---
        boolean fueTruncado = tieneDemasiadosDecimales(montoSanitizado, MAX_DECIMALES);
        if (fueTruncado) {
            monto = aproximarDosDecimales(monto);
        }

        // --- 3. Resolver monedas del catálogo ---
        String origenKey  = codigoOrigen.trim().toUpperCase();
        String destinoKey = codigoDestino.trim().toUpperCase();

        Moneda monedaOrigen  = mapMonedas.get(origenKey);
        Moneda monedaDestino = mapMonedas.get(destinoKey);

        if (monedaOrigen == null) {
            throw new IllegalArgumentException(
                "Moneda origen no disponible: " + origenKey);
        }
        if (monedaDestino == null) {
            throw new IllegalArgumentException(
                "Moneda destino no disponible: " + destinoKey);
        }
        if (origenKey.equals(destinoKey)) {
            throw new IllegalArgumentException(
                "La moneda origen y destino no pueden ser la misma.");
        }

        // --- 4. Obtener tasa de cambio desde la API ---
        TasaCambio tasa = repository.obtenerTasa(monedaOrigen, monedaDestino);

        // --- 5. Ejecutar conversión con la estrategia configurada ---
        return strategy.convertir(monto, tasa, fueTruncado);
    }

    // ── Métodos privados de validación ──────────────────────────────────────

    /**
     * Verifica si un número en texto tiene más de maxDecimales cifras decimales.
     */
    private boolean tieneDemasiadosDecimales(String montoTexto, int maxDecimales) {
        int puntoIdx = montoTexto.indexOf('.');
        if (puntoIdx == -1) return false;
        int decimales = montoTexto.length() - puntoIdx - 1;
        return decimales > maxDecimales;
    }

    /**
     * Aproxima un double a exactamente 2 cifras decimales usando redondeo estándar.
     */
    private double aproximarDosDecimales(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}

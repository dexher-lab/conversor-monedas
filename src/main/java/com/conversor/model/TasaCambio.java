package com.conversor.model;

/**
 * Modelo que representa la tasa de cambio entre dos monedas.
 * Almacena la relación directa entre moneda origen y moneda destino.
 */
public class TasaCambio {

    private final Moneda monedaOrigen;
    private final Moneda monedaDestino;
    private final double tasa;

    public TasaCambio(Moneda monedaOrigen, Moneda monedaDestino, double tasa) {
        this.monedaOrigen = monedaOrigen;
        this.monedaDestino = monedaDestino;
        this.tasa = tasa;
    }

    public Moneda getMonedaOrigen() {
        return monedaOrigen;
    }

    public Moneda getMonedaDestino() {
        return monedaDestino;
    }

    public double getTasa() {
        return tasa;
    }

    @Override
    public String toString() {
        return monedaOrigen.getCodigo() + " -> " + monedaDestino.getCodigo()
                + " : " + tasa;
    }
}

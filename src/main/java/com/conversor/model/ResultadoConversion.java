package com.conversor.model;

/**
 * Modelo que encapsula el resultado de una conversión de monedas.
 * Contiene todos los datos necesarios para mostrar el resultado al usuario.
 */
public class ResultadoConversion {

    private final double montoOriginal;
    private final double montoConvertido;
    private final TasaCambio tasaCambio;
    private final boolean fueTruncado;

    public ResultadoConversion(double montoOriginal,
                                double montoConvertido,
                                TasaCambio tasaCambio,
                                boolean fueTruncado) {
        this.montoOriginal    = montoOriginal;
        this.montoConvertido  = montoConvertido;
        this.tasaCambio       = tasaCambio;
        this.fueTruncado      = fueTruncado;
    }

    public double getMontoOriginal() {
        return montoOriginal;
    }

    public double getMontoConvertido() {
        return montoConvertido;
    }

    public TasaCambio getTasaCambio() {
        return tasaCambio;
    }

    /** Indica si el monto ingresado tenía más de 3 decimales y fue aproximado. */
    public boolean fueTruncado() {
        return fueTruncado;
    }
}

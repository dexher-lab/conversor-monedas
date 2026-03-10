package com.conversor.model;

/**
 * Modelo que representa una moneda disponible en el sistema.
 * Contiene el código ISO 4217 y el nombre descriptivo de la moneda.
 */
public class Moneda {

    private final String codigo;
    private final String nombre;

    public Moneda(String codigo, String nombre) {
        this.codigo = codigo.toUpperCase();
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Formato de display: "COP = Pesos colombianos"
     */
    @Override
    public String toString() {
        return codigo + " = " + nombre;
    }
}

package com.conversor.util;

import com.conversor.model.ResultadoConversion;
import com.conversor.model.TasaCambio;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utilidad para el formateo de montos y mensajes de conversión.
 *
 * Reglas de formato aplicadas:
 *  - Separador de miles: punto (.)
 *  - Separador decimal: coma (,)
 *  - Signo de moneda: $ al inicio de cada valor
 *  - Máximo 2 cifras decimales en resultados
 *  - Tasa de cambio: muestra moneda de mayor valor frente a la de menor
 */
public final class Formateador {

    private Formateador() {
        throw new UnsupportedOperationException("Clase de utilidad - no instanciar.");
    }

    // Símbolos: punto como separador de miles, coma como decimal (estilo colombiano/europeo)
    private static final DecimalFormatSymbols SIMBOLOS;
    static {
        SIMBOLOS = new DecimalFormatSymbols(Locale.getDefault());
        SIMBOLOS.setGroupingSeparator('.');
        SIMBOLOS.setDecimalSeparator(',');
    }

    /** Formato sin decimales para números enteros grandes (ej: $ 3.720) */
    private static final DecimalFormat FMT_ENTERO = new DecimalFormat("#,##0", SIMBOLOS);

    /** Formato con exactamente 2 decimales (ej: $ 42,20) */
    private static final DecimalFormat FMT_DECIMAL = new DecimalFormat("#,##0.00", SIMBOLOS);

    /**
     * Formatea un monto con signo $ y el formato correcto de miles/decimales.
     * Si el valor es entero exacto, no muestra decimales innecesarios.
     *
     * @param valor Valor numérico a formatear.
     * @return      Cadena formateada con $, ej: "$ 3.720" o "$ 42,20"
     */
    public static String formatearMonto(double valor) {
        if (valor == Math.floor(valor) && !Double.isInfinite(valor)) {
            return "$ " + FMT_ENTERO.format(valor);
        }
        return "$ " + FMT_DECIMAL.format(valor);
    }

    /**
     * Formatea el resultado de la conversión completa como mensaje para el usuario.
     *
     * Ejemplo: "El resultado de la conversión de $ 157.000 COP es igual a $ 42,20 USD."
     *
     * @param resultado Resultado de la conversión.
     * @return          Mensaje formateado.
     */
    public static String formatearResultado(ResultadoConversion resultado) {
        TasaCambio tasa        = resultado.getTasaCambio();
        String codigoOrigen    = tasa.getMonedaOrigen().getCodigo();
        String codigoDestino   = tasa.getMonedaDestino().getCodigo();
        String montoOrigen     = formatearMonto(resultado.getMontoOriginal());
        String montoConvertido = formatearMontoConDosDecimales(resultado.getMontoConvertido());

        return "El resultado de la conversión de "
                + montoOrigen + " " + codigoOrigen
                + " es igual a "
                + montoConvertido + " " + codigoDestino + ".";
    }

    /**
     * Formatea la tasa de cambio mostrando la moneda de mayor valor primero.
     *
     * Ejemplo: "$ 1,00 USD = $ 4.200,00 COP"
     *
     * La moneda de mayor valor es la que tiene tasa < 1 respecto a la otra
     * (es decir, 1 unidad de ella equivale a más de 1 unidad de la otra).
     *
     * @param tasa TasaCambio a mostrar.
     * @return     Cadena de equivalencia con la moneda mayor primero.
     */
    public static String formatearTasaDeCambio(TasaCambio tasa) {
        double tasaDirecta = tasa.getTasa(); // 1 origen = tasaDirecta destinos

        String codigoOrigen  = tasa.getMonedaOrigen().getCodigo();
        String codigoDestino = tasa.getMonedaDestino().getCodigo();

        if (tasaDirecta >= 1.0) {
            // 1 unidad de origen vale más que 1 de destino
            // Ej: 1 USD = 4200 COP → mostramos: $ 1,00 USD = $ 4.200,00 COP
            return "$ 1,00 " + codigoOrigen
                    + " = "
                    + formatearMontoConDosDecimales(tasaDirecta) + " " + codigoDestino;
        } else {
            // 1 unidad de destino vale más que 1 de origen
            // Ej: tasa USD->COP es 0,00024 → invertimos: 1 COP = 0,00024 USD
            // pero mejor: 1 USD = 4200 COP → mostramos destino->origen
            double tasaInversa = 1.0 / tasaDirecta;
            return "$ 1,00 " + codigoDestino
                    + " = "
                    + formatearMontoConDosDecimales(tasaInversa) + " " + codigoOrigen;
        }
    }

    /**
     * Formatea siempre con exactamente 2 decimales (para resultados de conversión).
     */
    public static String formatearMontoConDosDecimales(double valor) {
        return "$ " + FMT_DECIMAL.format(valor);
    }

    /**
     * Aviso de aproximación cuando el usuario ingresó más de 3 cifras decimales.
     */
    public static String mensajeAproximacion(double montoOriginal, double montoAproximado) {
        return "⚠  Aviso: El valor ingresado ("
                + formatearMonto(montoOriginal)
                + ") tiene más de 3 decimales y fue aproximado a "
                + formatearMontoConDosDecimales(montoAproximado) + ".";
    }
}

package com.conversor.security;

/**
 * Capa de seguridad: sanitización y validación de entradas del usuario.
 *
 * Previene inyección de caracteres maliciosos en URLs, parámetros de API
 * y cualquier dato que provenga de la entrada del usuario antes de ser
 * procesado o enviado a servicios externos.
 *
 * Esta clase es de utilidad estática; no debe instanciarse.
 */
public final class InputSanitizer {

    private InputSanitizer() {
        throw new UnsupportedOperationException("Clase de utilidad - no instanciar.");
    }

    /**
     * Sanitiza un código de moneda ISO 4217.
     * Solo permite letras A-Z (3 caracteres exactamente).
     * Previene inyección en URLs de la API.
     *
     * @param codigo Código de moneda ingresado.
     * @return       Código en mayúsculas si es válido.
     * @throws SecurityException Si el código contiene caracteres no permitidos.
     */
    public static String sanitizarCodigoMoneda(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new SecurityException("Código de moneda nulo o vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches("[A-Z]{3}")) {
            throw new SecurityException(
                "Código de moneda inválido. Solo se permiten 3 letras (A-Z): '" + codigo + "'");
        }
        return limpio;
    }

    /**
     * Sanitiza la entrada de monto del usuario.
     * - Elimina espacios en blanco al inicio y fin.
     * - Reemplaza ',' por '.' para normalizar decimales.
     * - Permite solo dígitos, punto decimal y signo negativo.
     *
     * @param entrada Texto ingresado por el usuario.
     * @return        Cadena normalizada lista para parsear como double.
     * @throws SecurityException Si contiene caracteres no permitidos.
     */
    public static String sanitizarMonto(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            throw new SecurityException("El monto no puede estar vacío.");
        }

        // Normalizar: quitar espacios y convertir coma a punto
        String limpio = entrada.trim().replace(',', '.');

        // Validar que solo contenga dígitos, punto y signo negativo (al inicio)
        if (!limpio.matches("-?\\d+(\\.\\d+)?")) {
            throw new SecurityException(
                "Formato de monto inválido. Use solo dígitos y '.' o ',' como separador decimal.");
        }

        return limpio;
    }

    /**
     * Sanitiza una opción de menú ingresada por el usuario.
     * Solo permite un dígito numérico.
     *
     * @param entrada Texto ingresado.
     * @return        Cadena trimmed si es válida.
     * @throws SecurityException Si contiene caracteres no permitidos.
     */
    public static String sanitizarOpcionMenu(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            throw new SecurityException("Opción vacía.");
        }
        String limpio = entrada.trim();
        if (!limpio.matches("\\d")) {
            throw new SecurityException("Opción de menú inválida: '" + entrada + "'");
        }
        return limpio;
    }
}

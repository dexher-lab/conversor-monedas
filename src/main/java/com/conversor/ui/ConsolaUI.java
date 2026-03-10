package com.conversor.ui;

import com.conversor.model.Moneda;
import com.conversor.model.ResultadoConversion;
import com.conversor.model.TasaCambio;
import com.conversor.security.InputSanitizer;
import com.conversor.service.MonedaService;
import com.conversor.util.Formateador;

import java.util.List;
import java.util.Scanner;

/**
 * Capa de presentación: interfaz de usuario en consola.
 *
 * Responsabilidades:
 *  - Mostrar menús, mensajes y resultados al usuario.
 *  - Leer y sanitizar entradas del teclado.
 *  - Delegar la lógica de negocio al MonedaService.
 *
 * Esta clase NO contiene lógica de negocio ni validaciones financieras.
 */
public class ConsolaUI {

    private static final String LINEA =
        "═══════════════════════════════════════════════════════════";

    private final MonedaService servicio;
    private final Scanner       scanner;

    public ConsolaUI(MonedaService servicio) {
        this.servicio = servicio;
        this.scanner  = new Scanner(System.in);
    }

    // ── Punto de entrada ─────────────────────────────────────────────────────

    /**
     * Inicia el ciclo principal de la aplicación.
     */
    public void iniciar() {
        mostrarBienvenida();

        boolean continuar = true;
        while (continuar) {
            mostrarMenuPrincipal();
            String opcion = leerOpcionMenu();

            switch (opcion) {
                case "1" -> flujoConversion();
                case "2" -> flujoListadoMonedas();
                case "3" -> {
                    mostrarDespedida();
                    continuar = false;
                }
                default  -> System.out.println("\n  ⚠  Opción no válida. Ingrese 1, 2 o 3.\n");
            }
        }

        scanner.close();
    }

    // ── Vistas ───────────────────────────────────────────────────────────────

    private void mostrarBienvenida() {
        System.out.println();
        System.out.println(LINEA);
        System.out.println("       💱  CONVERSOR DE MONEDAS — SISMAN Tools v1.0");
        System.out.println(LINEA);
        System.out.println("  Consulta tasas de cambio en tiempo real.");
        System.out.println("  Tasas provistas por ExchangeRate-API (open.er-api.com).");
        System.out.println(LINEA);
    }

    private void mostrarMenuPrincipal() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────────────────┐");
        System.out.println("  │              MENÚ PRINCIPAL                 │");
        System.out.println("  ├─────────────────────────────────────────────┤");
        System.out.println("  │  1. Convertir monedas                       │");
        System.out.println("  │  2. Ver monedas disponibles                 │");
        System.out.println("  │  3. Salir                                   │");
        System.out.println("  └─────────────────────────────────────────────┘");
        System.out.print("  Seleccione una opción: ");
    }

    private void mostrarListadoMonedas() {
        List<Moneda> monedas = servicio.obtenerMonedasDisponibles();
        System.out.println();
        System.out.println(LINEA);
        System.out.println("       MONEDAS DISPONIBLES PARA CONVERSIÓN");
        System.out.println(LINEA);
        int i = 1;
        for (Moneda m : monedas) {
            System.out.printf("   %2d. %s%n", i++, m);
        }
        System.out.println(LINEA);
    }

    private void mostrarDespedida() {
        System.out.println();
        System.out.println(LINEA);
        System.out.println("  ¡Gracias por usar el Conversor de Monedas!");
        System.out.println("  Hasta pronto. 👋");
        System.out.println(LINEA);
        System.out.println();
    }

    // ── Flujos de navegación ─────────────────────────────────────────────────

    /**
     * Flujo de la opción 2: muestra listado y espera confirmación antes
     * de regresar al menú principal.
     */
    private void flujoListadoMonedas() {
        mostrarListadoMonedas();
        System.out.print("\n  Presione ENTER para continuar...");
        scanner.nextLine();
        mostrarBienvenida();
    }

    /**
     * Flujo completo de conversión (opción 1).
     */
    private void flujoConversion() {
        List<Moneda> monedas = servicio.obtenerMonedasDisponibles();

        // Paso 1: mostrar monedas y seleccionar origen
        mostrarListadoMonedas();
        System.out.println();
        int numOrigen = leerNumeroMoneda("  Seleccione la moneda de ORIGEN (número): ", monedas.size());
        Moneda monedaOrigen = monedas.get(numOrigen - 1);

        // Paso 2: seleccionar destino
        int numDestino = leerNumeroMoneda("  Seleccione la moneda de DESTINO (número): ", monedas.size());
        Moneda monedaDestino = monedas.get(numDestino - 1);

        if (monedaOrigen.getCodigo().equals(monedaDestino.getCodigo())) {
            System.out.println("\n  ⚠  La moneda origen y destino no pueden ser la misma.\n");
            return;
        }

        // Paso 3: ingresar monto
        System.out.print("  Ingrese el monto a convertir: ");
        String montoTexto = scanner.nextLine().trim();

        // Paso 4: ejecutar conversión
        try {
            ResultadoConversion resultado = servicio.convertir(
                montoTexto,
                monedaOrigen.getCodigo(),
                monedaDestino.getCodigo()
            );

            mostrarResultadoConversion(resultado);

        } catch (SecurityException e) {
            System.out.println("\n  ⛔  Error de seguridad: " + e.getMessage() + "\n");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  ⚠  Entrada inválida: " + e.getMessage() + "\n");
        } catch (Exception e) {
            System.out.println("\n  ❌  Error al obtener la tasa de cambio: " + e.getMessage());
            System.out.println("      Verifique su conexión a internet e intente de nuevo.\n");
        }
    }

    /**
     * Muestra el resultado de la conversión de forma estructurada.
     */
    private void mostrarResultadoConversion(ResultadoConversion resultado) {
        System.out.println();
        System.out.println(LINEA);
        System.out.println("       RESULTADO DE LA CONVERSIÓN");
        System.out.println(LINEA);

        // Aviso de aproximación si el monto fue truncado
        if (resultado.fueTruncado()) {
            System.out.println();
            System.out.println("  " + Formateador.mensajeAproximacion(
                resultado.getMontoOriginal(), resultado.getMontoOriginal()));
        }

        // Tasa de cambio (mayor valor al frente)
        TasaCambio tasa = resultado.getTasaCambio();
        System.out.println();
        System.out.println("  Tasa de cambio:");
        System.out.println("    " + Formateador.formatearTasaDeCambio(tasa));

        // Resultado final
        System.out.println();
        System.out.println("  " + Formateador.formatearResultado(resultado));
        System.out.println();
        System.out.println(LINEA);
        System.out.println();
    }

    // ── Lectura y validación de entradas ─────────────────────────────────────

    /**
     * Lee una opción del menú principal de forma robusta.
     * Repite la lectura si la línea está vacía.
     */
    private String leerOpcionMenu() {
        String entrada = scanner.nextLine().trim();
        if (entrada.isEmpty()) return "";
        try {
            return InputSanitizer.sanitizarOpcionMenu(entrada);
        } catch (SecurityException e) {
            return entrada; // deja que el switch lo maneje como "default"
        }
    }

    /**
     * Lee y valida la selección de una moneda por número.
     * Repite hasta obtener un número válido dentro del rango.
     */
    private int leerNumeroMoneda(String mensaje, int total) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine().trim();
            try {
                int num = Integer.parseInt(entrada);
                if (num >= 1 && num <= total) {
                    return num;
                }
                System.out.println("  ⚠  Ingrese un número entre 1 y " + total + ".");
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Ingrese solo el número de la moneda (ej: 1, 7, 10).");
            }
        }
    }
}

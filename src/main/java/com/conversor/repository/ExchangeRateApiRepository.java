package com.conversor.repository;

import com.conversor.model.Moneda;
import com.conversor.model.TasaCambio;
import com.conversor.security.InputSanitizer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Implementación del repositorio que consume la API gratuita de ExchangeRate-API.
 *
 * Endpoint: https://open.er-api.com/v6/latest/{BASE_CURRENCY}
 * - Sin API KEY requerida.
 * - Límite: 1500 peticiones/mes en el plan gratuito.
 * - Respuesta en JSON con todas las tasas respecto a la moneda base.
 */
public class ExchangeRateApiRepository implements TasaCambioRepository {

    private static final String BASE_URL = "https://open.er-api.com/v6/latest/";
    private static final int TIMEOUT_MS  = 10_000; // 10 segundos

    @Override
    public TasaCambio obtenerTasa(Moneda origen, Moneda destino) throws Exception {
        // Sanitizar los códigos antes de construir la URL (capa de seguridad)
        String codigoOrigen  = InputSanitizer.sanitizarCodigoMoneda(origen.getCodigo());
        String codigoDestino = InputSanitizer.sanitizarCodigoMoneda(destino.getCodigo());

        String urlStr = BASE_URL + codigoOrigen;
        URL url = new URL(urlStr);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        // Cabecera de seguridad: no cachear respuestas sensibles
        conn.setRequestProperty("Cache-Control", "no-cache");

        int statusCode = conn.getResponseCode();
        if (statusCode != 200) {
            throw new Exception("Error al consultar la API. Código HTTP: " + statusCode);
        }

        try (InputStreamReader reader = new InputStreamReader(
                conn.getInputStream(), StandardCharsets.UTF_8)) {

            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

            // Verificar resultado de la API
            String result = json.get("result").getAsString();
            if (!"success".equalsIgnoreCase(result)) {
                throw new Exception("La API reportó un error: " + result);
            }

            JsonObject rates = json.getAsJsonObject("rates");

            if (!rates.has(codigoDestino)) {
                throw new Exception("Moneda destino no encontrada en la API: " + codigoDestino);
            }

            double tasa = rates.get(codigoDestino).getAsDouble();

            if (tasa <= 0) {
                throw new Exception("La tasa de cambio obtenida es inválida: " + tasa);
            }

            return new TasaCambio(origen, destino, tasa);

        } finally {
            conn.disconnect();
        }
    }
}

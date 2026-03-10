# 💱 Conversor de Monedas

Aplicación de consola en Java que convierte monedas en tiempo real
consultando tasas de cambio a través de una API gratuita sin API KEY.

---

## 🛠 Requisitos

- Java 17 o superior
- IntelliJ IDEA Community Edition
- Conexión a internet (para consultar la API)

---

## 📦 Instalación de la dependencia Gson

Este proyecto usa **Gson 2.10.1** ubicado en la carpeta `lib/`.

1. Descarga el JAR desde Maven Central:
   ```
   https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar
   ```
2. Guárdalo en la carpeta `lib/` del proyecto.
3. En IntelliJ: `File → Project Structure → Modules → Dependencies → (+) → JARs or Directories`
   → selecciona `lib/gson-2.10.1.jar` → OK → Apply.

---

## 🚀 Cómo ejecutar

1. Clona o descarga el repositorio.
2. Abre el proyecto en IntelliJ IDEA (`File → Open → carpeta del proyecto`).
3. Agrega el JAR de Gson como dependencia (ver arriba).
4. Ejecuta la clase `com.conversor.Main`.

---

## 🏗 Arquitectura por capas

```
com.conversor
├── Main.java                  ← Punto de entrada y ensamblado de dependencias
├── model/
│   ├── Moneda.java            ← Modelo de moneda (código + nombre)
│   ├── TasaCambio.java        ← Modelo de tasa de cambio entre dos monedas
│   └── ResultadoConversion.java ← Resultado de una conversión
├── strategy/
│   ├── ConversionStrategy.java       ← Interfaz (patrón Strategy)
│   └── ConversionDirectaStrategy.java ← Implementación: conversión directa
├── repository/
│   ├── TasaCambioRepository.java     ← Interfaz del repositorio
│   └── ExchangeRateApiRepository.java ← Implementación: API ExchangeRate
├── service/
│   ├── MonedaService.java            ← Interfaz del servicio
│   └── MonedaServiceImpl.java        ← Lógica de negocio + validaciones
├── security/
│   └── InputSanitizer.java           ← Sanitización de entradas del usuario
├── util/
│   ├── CatalogoMonedas.java          ← Catálogo de 10 monedas disponibles
│   └── Formateador.java              ← Formateo de montos y mensajes
└── ui/
    └── ConsolaUI.java                ← Interfaz de usuario en consola
```

---

## 🌐 API utilizada

**ExchangeRate-API (plan gratuito)**
- URL: `https://open.er-api.com/v6/latest/{MONEDA_BASE}`
- Sin API KEY requerida
- Límite: 1.500 peticiones/mes
- Documentación: https://www.exchangerate-api.com/docs/free

---

## 🔒 Seguridad

- **Sin credenciales en código fuente**: la API no requiere API KEY.
- **Sanitización de entradas**: la clase `InputSanitizer` valida y limpia
  toda entrada del usuario antes de procesarla o enviarla a la API.
- **`.gitignore` configurado**: excluye archivos de configuración sensibles,
  carpeta `target/`, archivos `.idea/` y `.env`.

---

## 💡 Cómo extender el proyecto

| Necesidad | Qué modificar |
|---|---|
| Agregar nueva moneda | `CatalogoMonedas.java` |
| Cambiar la API de tasas | Nueva clase que implemente `TasaCambioRepository` |
| Cambiar algoritmo de conversión | Nueva clase que implemente `ConversionStrategy` |
| Agregar interfaz gráfica | Nueva clase en `ui/` que use `MonedaService` |

---

## 📋 Monedas disponibles

| Código | Nombre |
|--------|--------|
| USD | Dólar estadounidense |
| EUR | Euro |
| GBP | Libra esterlina |
| JPY | Yen japonés |
| CNY | Yuan chino |
| CAD | Dólar canadiense |
| COP | Peso colombiano |
| BRL | Real brasileño |
| MXN | Peso mexicano |
| ARS | Peso argentino |

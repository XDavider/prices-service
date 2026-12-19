# Prices Service

Servicio REST en **Spring Boot** para consultar el precio final (PVP) y la tarifa aplicable a un producto de una cadena (`BRAND_ID`) en una fecha determinada, resolviendo solapamientos mediante prioridad (`PRIORITY`).

## Stack Tecnológico

- **Java 21**
- **Spring Boot 4.2.0** (Spring Web, Spring Data JPA, Validation)
- **H2 Database** (base de datos relacional en memoria)
- **Maven** (con Maven Wrapper incluido)
- **JUnit 5 & MockMvc**

## Arquitectura

El proyecto sigue una **arquitectura por capas** dentro del paquete base `com.eecommerce.prices_service`:

- `controller`: Expone la API REST (`PriceController`).
- `service`: Lógica de negocio y selección de la tarifa de mayor prioridad (`PriceService`).
- `repository`: Acceso a datos con Spring Data JPA y consulta JPQL ordenada por prioridad (`PriceRepository`).
- `model`: Entidad JPA mapeada a la tabla `PRICES` (`Price`).
- `dto`: Objeto inmutable de respuesta (`PriceResponseDTO`).
- `exception`: Excepción de negocio (`PriceNotFoundException`) y manejo global de errores (`GlobalExceptionHandler`).

## Requisitos y Ejecución

Solo necesitas **Java 21** instalado (Maven viene incluido mediante `mvnw`).

### Arrancar la aplicación

En Windows (PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```

En Linux / macOS:
```bash
./mvnw spring-boot:run
```

La aplicación quedará escuchando en `http://localhost:8080` y cargará automáticamente los 4 registros iniciales desde `src/main/resources/data.sql`.

### Consola H2 (opcional)

Con la aplicación arrancada, puedes inspeccionar la tabla `PRICES` en `http://localhost:8080/h2-console`:
- **JDBC URL:** `jdbc:h2:mem:pricesdb`
- **User Name:** `sa`
- **Password:** *(vacío)*

## Ejecutar los Tests

```powershell
.\mvnw.cmd test
```

Incluye 8 tests en total:
- Arranque de contexto (`PricesServiceApplicationTests`).
- Los **5 escenarios del enunciado** para `productId=35455` y `brandId=1` (`2020-06-14` 10:00, 16:00 y 21:00; `2020-06-15` 10:00; `2020-06-16` 21:00).
- Validación de errores HTTP `404 Not Found` (sin tarifa aplicable) y `400 Bad Request` (formato de fecha inválido).

## Uso de la API

### `GET /api/v1/prices`

**Parámetros de consulta (obligatorios):**
- `applicationDate`: Fecha/hora en formato ISO-8601 (ej. `2020-06-14T16:00:00`)
- `productId`: Identificador del producto (ej. `35455`)
- `brandId`: Identificador de la cadena (ej. `1`)

**Ejemplo de petición:**
```bash
curl "http://localhost:8080/api/v1/prices?applicationDate=2020-06-14T16:00:00&productId=35455&brandId=1"
```

**Respuesta `200 OK`:**
```json
{
  "productId": 35455,
  "brandId": 1,
  "priceList": 2,
  "startDate": "2020-06-14T15:00:00",
  "endDate": "2020-06-14T18:30:00",
  "price": 25.45,
  "currency": "EUR"
}
```

**Respuestas de error:**
- `404 Not Found`: No existe ninguna tarifa aplicable para esa fecha, producto y cadena.
- `400 Bad Request`: Falta algún parámetro obligatorio o el formato de fecha es inválido.
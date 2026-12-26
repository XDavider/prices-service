# Prices Service (v2.0.0)

Servicio REST en **Spring Boot** diseñado bajo un enfoque **API-first (OpenAPI 3)** para consultar el precio final (PVP) y la tarifa aplicable a un producto de una cadena (`BRAND_ID`) en una fecha determinada, resolviendo solapamientos por prioridad (`PRIORITY`).

## Stack Tecnológico

- **Java 21**
- **Spring Boot 4.2.0** (Web MVC, Data JPA, Validation, Actuator, Flyway)
- **OpenAPI Generator 7.28.0** (contrato API-first y generación de `PricesApi` y DTOs)
- **Flyway** (migraciones SQL versionadas) + **H2 Database** (en memoria)
- **JUnit 5, MockMvc & JaCoCo 0.8.16** (cobertura de código)
- **Maven** (con Maven Wrapper ejecutable en Windows, Linux y macOS)

## Arquitectura y Decisiones Técnicas

El proyecto sigue una **arquitectura por capas** dentro de `com.eecommerce.prices_service`:

- **`src/main/resources/openapi/prices-api.yaml`**: contrato OpenAPI 3.0.3 (fuente de verdad). Maven genera automáticamente `PricesApi` y `PriceResponseDTO` en `target/generated-sources/openapi/`.
- **`controller` (`PriceController`)**: implementa la interfaz generada `PricesApi`.
- **`service` (`PriceService`)**: lógica de negocio, mapeo a DTO y logs contextualizados con SLF4J.
- **`repository` (`PriceRepository`)**: consulta JPQL con `ORDER BY p.priority DESC LIMIT 1` que devuelve `Optional<Price>` directamente desde la base de datos (sin cargar filas sobrantes en memoria).
- **`model` (`Price`)**: entidad JPA mapeada a `PRICES` (Hibernate en modo `validate`).
- **`exception`**: `PriceNotFoundException` y `GlobalExceptionHandler` devolviendo respuestas homogéneas **`ProblemDetail` (RFC 7807 / RFC 9457)**.
- **`src/main/resources/db/migration/`**:
  - `V1__create_prices_table.sql`: esquema e índice compuesto `idx_prices_lookup (PRODUCT_ID, BRAND_ID, START_DATE, END_DATE, PRIORITY DESC)`.
  - `V2__insert_initial_prices.sql`: carga inicial de los 4 registros de ejemplo.

## Requisitos y Ejecución

Solo necesitas **Java 21** instalado.

### Arrancar la aplicación

En Windows (PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```

En Linux / macOS:
```bash
./mvnw spring-boot:run
```

La aplicación escucha en `http://localhost:8080`.

### Endpoints operativos (Actuator) y Consola H2

- **Health:** `http://localhost:8080/actuator/health`
- **Info:** `http://localhost:8080/actuator/info`
- **Consola H2:** `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:pricesdb`, `User`: `sa`, `Password`: vacío)

## Tests y Cobertura (JaCoCo)

En Windows:
```powershell
.\mvnw.cmd test
```

En Linux / macOS:
```bash
./mvnw test
```

- **20 tests en verde** cubriendo:
  - Los 5 escenarios del enunciado validando **todos** los campos de respuesta (`startDate`, `endDate`, `productId`, `brandId`, `priceList`, `price`, `currency`).
  - Casos límite de fechas exactas (`startDate`, `endDate`, `endDate + 1s`, fecha anterior a cualquier tarifa).
  - Validación de parámetros ausentes, fecha mal formada e identificadores inválidos (`<= 0`).
  - Respuestas `ProblemDetail` (`400` / `404`) y smoke test de `/actuator/health`.
- **Informe JaCoCo:** se genera en `target/site/jacoco/index.html` (**95% de cobertura global**; **100%** en `controller`, `service` y `exception`).

## Uso de la API

### `GET /api/v1/prices`

**Parámetros de consulta (obligatorios):**
- `applicationDate`: fecha/hora en formato ISO-8601 (ej. `2020-06-14T16:00:00`)
- `productId`: identificador del producto (`>= 1`)
- `brandId`: identificador de la cadena (`>= 1`)

**Ejemplo:**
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

**Respuestas de error (`application/problem+json` — `ProblemDetail`):**
- `400 Bad Request`: parámetros ausentes, formato de fecha inválido o `productId`/`brandId <= 0`.
- `404 Not Found`: no existe tarifa aplicable para esa fecha, producto y cadena.
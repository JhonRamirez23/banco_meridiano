# Libranza en línea — Banco Meridiano

Backend de la Parte 1 de la prueba técnica. Implementa simulación y radicación de libranzas con Spring WebFlux, R2DBC y PostgreSQL. La interfaz Angular y las verificaciones de rendimiento siguen pendientes.

## Requisitos

- Java 21.
- Maven 3.9 o superior, o el Maven de IntelliJ IDEA.
- Docker Desktop para PostgreSQL local y para las pruebas con Testcontainers.

## Preparar PostgreSQL

Desde `backend`, usa el `.env` local existente. Si todavía no tienes uno, crea una copia de la plantilla:

```powershell
Copy-Item .env.example .env
```

Inicia el servicio definido en `backend/compose.yaml`:

```powershell
docker compose up -d
```

La aplicación lee las variables `POSTGRES_DB`, `POSTGRES_USER` y `POSTGRES_PASSWORD` desde `.env`. El esquema y los seis datos de libranza de ejemplo se cargan idempotentemente con R2DBC.

## Ejecutar el backend

Desde `backend`, con Maven instalado:

```powershell
mvn spring-boot:run
```

También puedes iniciar `LibranzaApiApplication` desde IntelliJ IDEA. El API queda disponible en `http://localhost:8080`.

## Ejecutar las pruebas

Desde `backend`, con Maven instalado. En IntelliJ IDEA también puedes ejecutar el objetivo `test` desde la ventana Maven:

```powershell
mvn test
```

Docker debe estar activo porque la prueba de integración usa PostgreSQL con Testcontainers. La última ejecución reportada el 16 de diciembre de 2026 terminó con 18 tests, 0 fallos y `BUILD SUCCESS`.

## Endpoints

- `POST /api/v1/libranzas/simulaciones`: recibe monto y plazo opcionales; devuelve límites, capacidad disponible, cuenta enmascarada y, si ambos datos llegan, la cuota calculada.
- `POST /api/v1/libranzas`: recibe monto, plazo y cuota total aceptada; recalcula las condiciones, valida capacidad/edad y crea la radicación.

Ambos endpoints requieren `X-Pensionado-Id`. Los errores usan `application/problem+json`; las respuestas indican `Cache-Control: no-store`.

## Pendientes conocidos

- D-06 (`Idempotency-Key`) todavía no está implementada; el diferimiento y el plan de trabajo están en `DECISIONES.md` como borrador para revisión.
- La Parte 2 (pantalla Angular), la medición k6 y la revisión automática de accesibilidad no se han completado. No hay resultados de rendimiento registrados todavía.

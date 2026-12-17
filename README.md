# Libranza en línea — Banco Meridiano

Aplicación de prueba técnica full-stack para simular y radicar libranzas. El backend usa Spring WebFlux, R2DBC y PostgreSQL; la interfaz usa Angular 21.

## Requisitos

- Docker Desktop (o Docker Engine con Docker Compose).

## Ejecutar la aplicación completa

Desde la raíz del repositorio, crea `.env` desde la plantilla si aún no existe. Los valores de la plantilla son ficticios y están destinados al entorno local:

```powershell
Copy-Item backend\.env.example backend\.env
```

Luego construye e inicia PostgreSQL y el backend con un solo comando:

```powershell
docker compose --env-file backend/.env -f backend/compose.yaml up --build
```

La API queda disponible en `http://localhost:8080`. Compose espera a que PostgreSQL acepte conexiones antes de iniciar el backend; la aplicación aplica el esquema y los datos de ejemplo al arrancar. Para detener los servicios, presiona `Ctrl+C` y ejecuta `docker compose --env-file backend/.env -f backend/compose.yaml down`.

Si ya tienes `backend/.env` y un volumen de PostgreSQL inicializado, conserva ese archivo: las credenciales deben coincidir con las usadas al inicializar el volumen. En ejecuciones posteriores puedes omitir `--build` si no cambió el código.

También se puede ejecutar el backend desde IntelliJ o con Maven; en ese caso PostgreSQL debe estar iniciado y la aplicación debe ejecutarse desde `backend` para leer ese `.env`.

## Ejecutar las pruebas

Para ejecutar las pruebas manualmente se requiere Java 21, Maven y Docker activo. Desde `backend`, ejecuta:

```powershell
mvn test
```

Docker debe estar activo porque la prueba de integración usa PostgreSQL con Testcontainers. La última ejecución reportada el 16 de diciembre de 2026 terminó con 18 tests, 0 fallos y `BUILD SUCCESS`.

Para iniciar el cliente, abre otra terminal desde `frontend` y sigue `frontend/README.md`. Las pruebas unitarias se ejecutan con `npx ng test --watch=false`; la auditoría axe/Playwright con `npm run test:a11y` después de instalar Chromium con `npx playwright install chromium`.

## Endpoints

- `POST /api/v1/libranzas/simulaciones`: recibe monto y plazo opcionales; devuelve límites, capacidad disponible, cuenta enmascarada y, si ambos datos llegan, la cuota calculada.
- `POST /api/v1/libranzas`: recibe monto, plazo y cuota total aceptada; recalcula las condiciones, valida capacidad/edad y crea la radicación.

Ambos endpoints requieren `X-Pensionado-Id`. Los errores usan `application/problem+json`; las respuestas indican `Cache-Control: no-store`.

## Estado y pendientes conocidos

- D-06 (`Idempotency-Key`) todavía no está implementada; el diferimiento y el plan de trabajo están en `DECISIONES.md` como borrador para revisión.
- La pantalla permite simular y radicar, y conserva el formulario ante la expiración de sesión. axe/Playwright se ejecutó en la pantalla inicial y el resultado de simulación: cero violaciones críticas o serias.
- La medición local con k6 está registrada en `DECISIONES.md`: simulación p95 196,84 ms (objetivo 150 ms, no alcanzado) y radicación p95 147,23 ms (objetivo 300 ms, alcanzado), con 50 VUs y 25.000 iteraciones por escenario.

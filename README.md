# Libranza en línea — Banco Meridiano

Aplicación de prueba técnica full-stack para simular y radicar libranzas. El backend usa Spring WebFlux, R2DBC y PostgreSQL; la interfaz usa Angular 21.

## Requisitos

- Docker Desktop (o Docker Engine con Docker Compose).
- Git Bash o WSL para ejecutar el lanzador `.sh`.
- Node.js 22.12 o posterior y npm. El script instala las dependencias del frontend si aún no está creado `frontend/node_modules`.
- Java 21 solo para ejecutar las pruebas del backend.

## Ejecutar la aplicación completa

Desde Git Bash o WSL, en la raíz del repositorio, ejecuta:

```bash
bash ./start.sh
```

El script crea `backend/.env` desde `.env.example` solo si no existe, instala las dependencias npm si faltan y construye e inicia PostgreSQL y el backend. Luego levanta Angular en la misma terminal. Compose espera a que PostgreSQL esté saludable antes de iniciar la API; la aplicación carga el esquema y los datos de ejemplo al arrancar.

Abre `http://localhost:4200`. La API queda en `http://localhost:8080`; el proxy de Angular reenvía `/api/**` y agrega el encabezado de identidad de desarrollo. El `.env.example` contiene valores ficticios para desarrollo local. Si ya tienes `.env` y un volumen PostgreSQL inicializado, el script conserva ambos.

Presiona `Ctrl+C` para detener Angular y los contenedores. El script ejecuta `docker compose down` y conserva los datos del volumen PostgreSQL.

## Ejecutar todas las verificaciones

Requisitos: Java 21, Docker activo, Node.js 22.12 o posterior y npm. Instala las dependencias del frontend y Chromium una vez:

```powershell
Set-Location frontend
npm ci
npx playwright install chromium
Set-Location ..
```

Desde PowerShell, en la raíz del repositorio, ejecuta el único comando de verificación. Incluye backend con Testcontainers/PostgreSQL, pruebas unitarias Angular y auditoría axe/Playwright:

```powershell
.\verify.ps1
```

El script se detiene si una etapa falla y no deja la aplicación iniciada. Para levantar la solución completa, usa `bash ./start.sh` desde Git Bash o WSL. Los comandos por componente están en [frontend/README.md](frontend/README.md).

## Endpoints

- `POST /api/v1/libranzas/simulaciones`: recibe monto y plazo opcionales; devuelve límites, capacidad disponible, cuenta enmascarada y, si ambos datos llegan, la cuota calculada.
- `POST /api/v1/libranzas`: recibe monto, plazo y cuota total aceptada; recalcula las condiciones, valida capacidad/edad y crea la radicación.

Ambos endpoints requieren `X-Pensionado-Id`. Los errores usan `application/problem+json`; las respuestas indican `Cache-Control: no-store`.

## Estado y pendientes conocidos

- D-06 (`Idempotency-Key`) todavía no está implementada; el diferimiento y el plan de trabajo están en `DECISIONES.md` como borrador para revisión.
- La pantalla permite simular y radicar, y conserva el formulario ante la expiración de sesión. axe/Playwright se ejecutó en la pantalla inicial y el resultado de simulación: cero violaciones críticas o serias.
- La medición local con k6 está registrada en `DECISIONES.md`: simulación p95 196,84 ms (objetivo 150 ms, no alcanzado) y radicación p95 147,23 ms (objetivo 300 ms, alcanzado), con 50 VUs y 25.000 iteraciones por escenario.

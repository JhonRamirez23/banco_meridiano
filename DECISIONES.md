# Registro de decisiones — DS-FS-20261215-41a6
Inicio: 2026-12-16 16:23 -05:00 · Fin de la Parte 1: 2026-12-16 17:14 -05:00 · Fin: pendiente

## Pendiente para revisión — borrador D-06

- **Contexto:** el cliente puede reintentar una radicación si pierde la respuesta; el endpoint aún no interpreta `Idempotency-Key`.
- **Alternativas consideradas:** (1) guardar la clave por pensionado con una restricción única y comparar el contenido persistido; ventaja: funciona entre instancias y sobrevive reinicios, costo: requiere manejar conflictos concurrentes y cambios de esquema; (2) guardar claves en memoria; ventaja: implementación corta, costo: se pierde al reiniciar y no coordina varias instancias.
- **Decisión provisional:** diferir D-06; la protección de una sola radicación se hace ahora con `radicada_clave` e índice único.
- **Justificación y trade-off:** se completó la exclusión mutua de radicaciones y sus pruebas de concurrencia; mientras idempotencia siga pendiente, un reintento con la misma clave no reproduce la respuesta previa y puede obtener `SOLICITUD_EN_CURSO`.
- **Cómo completarlo:** añadir clave opcional, unicidad por `(pensionado_id, clave_idempotencia)`, devolver el registro si coincide monto/plazo/cuota aceptada, rechazar contenido distinto y probar reintentos y concurrencia.
- **Dónde se ve:** `backend/src/main/java/com/bancomeridiano/libranza/web/LibranzaController.java`, `backend/src/main/java/com/bancomeridiano/libranza/datos/Libranza.java`, `backend/src/main/resources/schema.sql`.

## D-20 — Resultado de rendimiento y priorización

- **Contexto:** el enunciado fija p95 ≤ 150 ms para simulación y ≤ 300 ms para radicación. Se midió el backend local con k6, 50 VUs y 25.000 iteraciones por escenario, sobre Docker Compose con PostgreSQL.
- **Alternativas consideradas:** (1) continuar optimizando y midiendo hasta intentar alcanzar 150 ms en simulación; ventaja: perseguir el objetivo cuantitativo, costo: consumir tiempo adicional y el resultado puede depender del hardware local; (2) conservar y reportar el resultado medido, continuar con la siguiente parte y reconocer que simulación queda por encima del objetivo; ventaja: prioriza el alcance restante y permite explicar evidencia real, costo: el umbral de simulación queda incumplido.
- **Decisión:** aceptar el resultado observado en este entorno y continuar con el frontend, sin declarar cumplido el umbral de simulación.
- **Justificación:** el usuario decidió cerrar el ajuste de rendimiento y priorizar el avance, dejando trazabilidad del resultado para la sustentación.
- **Trade-offs y resultado:** simulación: p95 196,84 ms (objetivo 150 ms; excede 46,84 ms), promedio 91,48 ms, máximo 2,68 s; 25.000 respuestas 200, checks 100 % y `http_req_failed` 0 %. Radicación: p95 147,23 ms (objetivo 300 ms), promedio 88,02 ms; 25.000 respuestas 201, checks 100 % y `http_req_failed` 0 %. La medición de simulación no cumple el objetivo; la de radicación sí. No se registraron las características de hardware, por lo que estos valores describen este entorno local y no son una garantía para otros equipos.
- **Resumen para la entrevista:** “Probé ambos endpoints con 50 usuarios virtuales y 25.000 solicitudes por escenario. La radicación dio p95 de 147,23 ms y cumplió el objetivo de 300 ms. La simulación dio 196,84 ms frente al objetivo de 150 ms; todas las respuestas fueron correctas, pero el tiempo quedó por encima. Presento esa limitación con la medición real en vez de afirmar que pasó.”
- **Ubicación:** carga k6 en `backend/perf/k6.js`; pool del perfil de rendimiento en `backend/src/main/resources/application-perf.yaml` y `backend/compose.yaml`; agregación de simulación en `backend/src/main/java/com/bancomeridiano/libranza/web/LibranzaController.java`.

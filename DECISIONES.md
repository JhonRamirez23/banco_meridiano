# Registro de decisiones — DS-FS-20261215-41a6
Inicio: 2026-12-16 16:23 -05:00 · Fin de la Parte 1: 2026-12-16 17:14 -05:00 · Fin: pendiente

## Pendiente para revisión — borrador D-06

- **Contexto:** el cliente puede reintentar una radicación si pierde la respuesta; el endpoint aún no interpreta `Idempotency-Key`.
- **Alternativas consideradas:** (1) guardar la clave por pensionado con una restricción única y comparar el contenido persistido; ventaja: funciona entre instancias y sobrevive reinicios, costo: requiere manejar conflictos concurrentes y cambios de esquema; (2) guardar claves en memoria; ventaja: implementación corta, costo: se pierde al reiniciar y no coordina varias instancias.
- **Decisión provisional:** diferir D-06; la protección de una sola radicación se hace ahora con `radicada_clave` e índice único.
- **Justificación y trade-off:** se completó la exclusión mutua de radicaciones y sus pruebas de concurrencia; mientras idempotencia siga pendiente, un reintento con la misma clave no reproduce la respuesta previa y puede obtener `SOLICITUD_EN_CURSO`.
- **Cómo completarlo:** añadir clave opcional, unicidad por `(pensionado_id, clave_idempotencia)`, devolver el registro si coincide monto/plazo/cuota aceptada, rechazar contenido distinto y probar reintentos y concurrencia.
- **Dónde se ve:** `backend/src/main/java/com/bancomeridiano/libranza/web/LibranzaController.java`, `backend/src/main/java/com/bancomeridiano/libranza/datos/Libranza.java`, `backend/src/main/resources/schema.sql`.

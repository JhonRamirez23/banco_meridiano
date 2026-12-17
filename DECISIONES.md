# Registro de decisiones — DS-FS-20261215-41a6
Inicio: 2026-12-16 16:23 -05:00 · Fin de la Parte 1: 2026-12-16 17:14 -05:00 · Fin de elaboración de borradores: 2026-12-16 20:42 -05:00 · Revisión final: pendiente

Duración transcurrida desde el inicio registrado: 4 h 19 min. Se excedió el límite de 120 min por 2 h 19 min; no se presenta como cumplimiento del tiempo asignado.

## Supuestos

| # | Supuesto | Alternativas consideradas y trade-offs | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|---|
| D-07 | Una cuota aceptada distinta de la cuota recalculada devuelve 422 `CUOTA_DESACTUALIZADA`. | 400 trataría la diferencia como entrada inválida, más simple para formularios; 422 distingue forma válida de una regla de negocio que cambió entre simulación y radicación, pero agrega un código no incluido en la lista original. | La petición puede ser válida en forma y tener condiciones ya desactualizadas al radicar. | Acordar con el contrato del API el estado y el código; actualizar cliente, pruebas y documentación. |
| D-08 | Si se cumplen varios motivos, priorizar `SOLICITUD_EN_CURSO`, luego `PLAZO_EXCEDE_EDAD` y finalmente `CAPACIDAD_INSUFICIENTE`. Si falta monto o plazo, `simulacion` es `null`. | Priorizar capacidad o edad podría destacar otra condición válida, pero produciría distintos mensajes para el mismo caso concurrente; devolver parcial en `simulacion` revelaría cálculos sin una combinación completa. | Hace determinista el motivo y respeta que solo hay una cuota calculable cuando llegan ambos valores. | Validar el orden con Riesgo/Producto y cambiar reglas, tabla compartida de casos y pruebas del contrato si el orden oficial es otro. |
| D-09 | Si ningún monto desde el mínimo cabe, `montoMaximo` es `0`; la capacidad fraccionaria se redondea hacia abajo al peso entero. | `null` expresa ausencia pero cambia el tipo del contrato; un negativo no representa un monto disponible. Redondear al más cercano es cómodo, pero puede superar el límite por una fracción. | El campo contractual es numérico; cero significa que no hay monto disponible. El redondeo conservador no excede la capacidad legal. | Acordar un contrato explícito para “sin monto disponible” y modificar DTO, cliente y pruebas; nunca redondear hacia arriba si aumenta el descuento permitido. |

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

## D-21 — Verificación automática de accesibilidad

- **Tema:** pruebas y accesibilidad.
- **Contexto:** el enunciado pide una revisión automática WCAG 2.2 AA de la pantalla. axe no reemplaza las comprobaciones manuales de teclado ni pruebas en todos los navegadores.
- **Alternativas consideradas:** (1) revisión manual solamente: permite observar el flujo con criterio humano, pero es menos repetible y puede omitir reglas; (2) axe con Playwright: deja una verificación repetible en el flujo, pero solo informa sobre los estados que visita y no certifica por sí solo toda la conformidad.
- **Decisión:** probar con axe/Playwright la pantalla inicial y un resultado de simulación viable, con respuesta API simulada, y fallar ante violaciones críticas o serias.
- **Por qué:** automatiza una comprobación solicitada sin tocar la BD y cubre tanto el formulario como los resultados visibles.
- **Consecuencias y trade-offs:** la prueba encontró y permitió corregir el nombre accesible del enlace de marca y el contraste del placeholder (de 4,31:1 a 4,75:1). Una ejecución individual terminó con una prueba aprobada y cero violaciones críticas/serias; las 22 pruebas unitarias frontend también pasaron. La persona usuaria confirmó después los puntos de arranque y verificación integrados, pero no quedó adjunto en esta bitácora el log combinado. No se registró una revisión manual completa de teclado ni la ejecución en Edge y Firefox.
- **Dónde se ve:** `frontend/e2e/accesibilidad.spec.ts`, `frontend/playwright.config.ts`, `frontend/src/app/app.css`, `frontend/src/app/app.html`; commit `c7d06dd`.

## D-22 — Arranque para evaluación local

- **Tema:** operación y experiencia del evaluador.
- **Contexto:** se pidió iniciar frontend, backend y PostgreSQL sin una configuración de ejecución en IntelliJ, reutilizando Compose y el `.env` existente.
- **Alternativas consideradas:** (1) documentar comandos separados: tiene menos automatización, pero exige recordar el orden y preparar `.env` y npm; (2) un lanzador Bash: automatiza la preparación y el arranque, pero requiere Git Bash/WSL, Node/npm y Docker en la máquina.
- **Decisión:** agregar `start.sh` para crear `.env` solo cuando falta, instalar dependencias frontend si no existen, levantar PostgreSQL/API con Compose y ejecutar Angular localmente; Ctrl+C detiene los contenedores sin eliminar el volumen.
- **Por qué:** reutiliza los servicios ya definidos y permite al evaluador arrancar con un solo comando sin sumar una imagen de frontend ni una nueva configuración del IDE.
- **Consecuencias y trade-offs:** el evaluador necesita Git Bash o WSL, Docker y Node/npm; el frontend no queda contenido en Compose. Se verificó sintaxis Bash y la persona usuaria confirmó que el punto de arranque quedó aprobado.
- **Dónde se ve:** `start.sh`, `README.md`; commit `c251adf`.

## Lo que dejé fuera y por qué

- **D-06, idempotencia de radicación:** se difirió para priorizar el corte vertical. La restricción única permite como máximo una RADICADA por pensionado, pero un reintento no devuelve la respuesta anterior. Antes de producción se debe completar y probar el contrato de `Idempotency-Key`.
- **Integración real con pagaduría y resiliencia alrededor de ella:** no existe llamada externa en este corte (D-10); por eso no se agregaron circuit breaker, rate limiter, bulkhead ni caché (D-16). Si se integra, aplicar el orden de mitigaciones ya descrito en D-16.
- **Objetivo de rendimiento de simulación:** la medición fue 196,84 ms p95 frente a 150 ms; se registra como no cumplido, aunque la radicación dio 147,23 ms frente a 300 ms.
- **Auditoría manual y validación cruzada completa de navegadores:** no se registraron resultados de Edge/Firefox ni una revisión manual exhaustiva de teclado.

## Si tuviera más tiempo

1. Implementar D-06 y probar reintentos concurrentes y contenido distinto.
2. Perfilar la consulta de simulación con la carga sintética y repetir k6 hasta medir p95, sin cambiar el umbral ni omitir resultados adversos.
3. Revisar manualmente teclado, foco y diálogo de sesión; ejecutar axe y el flujo en Chrome, Edge y Firefox.
4. Completar la revisión personal de los borradores de `INCIDENTE.md`, `RIESGOS.md`, `GUIA-EXTENSION.md` y `USO-IA.md`.

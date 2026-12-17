> **BORRADOR PARA REVISIÓN DE LA PERSONA USUARIA.** Contrastar con el análisis propio y reescribir antes de la entrega.

# Incidente del simulador — 1 de diciembre

## Síntomas

Durante la campaña, el cliente envió varias simulaciones mientras se escribía un mismo monto. Una respuesta antigua llegó después de una nueva y mostró una cuota que no correspondía al valor visible. El tráfico creció de 420 a 2.060 solicitudes por segundo; la pagaduría respondió 429, el pool HTTP compartido llegó a su límite y la radicación quedó esperando conexiones. El banco recibió 2.310 radicaciones fallidas, se reportaron 418 pensionados con dos solicitudes y 96 personas vieron una cuota incorrecta.

## Hipótesis descartadas con evidencia

- **Saturación de PostgreSQL:** a las 09:08 la CPU de la base estaba en 8 % y el p95 de consultas era 4 ms. Crear el índice `ix_libranza_pensionado` no cambió la latencia. La base no explica los 429 de la pagaduría.
- **CPU o bloqueo del event loop del API:** CPU del servicio en 21 %, memoria JVM en 37 % y event loop sin bloqueos. La evidencia apunta a espera y saturación de conexiones externas, no a cálculo local intensivo.
- **Pocas réplicas como causa raíz:** escalar de 4 a 12 coincidió con el aumento a 1.390 req/s; luego la pagaduría contestaba 429 al 97 %. Más réplicas aumentaron la concurrencia hacia el mismo cupo externo y no agregaron capacidad contratada.
- **Falla iniciada por la pagaduría:** el registro muestra `429 Too Many Requests` con `Retry-After: 1`, seguido de reintentos inmediatos y un bloqueo por exceso sostenido del cupo. La pagaduría fue el recurso saturado, pero el cliente y el patrón de llamadas del banco generaron la presión.

## Causa raíz y capas involucradas

La causa fue una cascada de solicitudes sin control: la interfaz consultaba mientras la persona tecleaba y movía el plazo; cada combinación provocaba consultas a la pagaduría. El promedio observado fue de 11 peticiones por cada valor terminado y cinco combinaciones por sesión. Las respuestas podían llegar fuera de orden, por lo que la interfaz también podía presentar condiciones obsoletas.

El API reintentaba inmediatamente una respuesta 429, ignorando el `Retry-After`, lo cual amplificaba la carga. Simulación y radicación compartían un pool de 500 conexiones; al agotarse, la radicación quedó en espera. El mensaje del cliente invitaba a reintentar, y la radicación no tenía idempotencia, lo que contribuyó a los duplicados.

## Prevención y correcciones del corte actual

- **Cliente:** el formulario usa `debounceTime(400)` y `switchMap` para esperar la pausa al escribir y descartar la respuesta anterior cuando llega una consulta más reciente. La acción de radicar se habilita solo si la última simulación viable coincide con el monto y plazo actuales y no hay una consulta pendiente.
- **API y datos:** este corte no consulta pagaduría (D-10); obtiene pensionado y resumen de libranzas de PostgreSQL con una consulta agregada. La API vuelve a calcular y validar al radicar. La restricción única `radicada_clave` evita más de una solicitud RADICADA para el mismo pensionado.
- **Respuesta y aceptación:** la cuota que se presenta proviene del servidor; una cuota aceptada distinta se rechaza. Las respuestas usan `Cache-Control: no-store`.
- **Límite conocido:** D-06 (`Idempotency-Key`) sigue diferido. La restricción única evita dos RADICADAS simultáneas, pero un reintento de una solicitud ya creada no reproduce automáticamente la respuesta original.

## Lo que se decidió no implementar

No se agregó resiliencia para pagaduría porque no existe esa integración en este corte. Si se incorpora, D-16 prioriza token bucket de 40 req/s, pool separado para radicación, reintentos con espera que respeten `Retry-After`, instantánea mensual y, por último, circuit breaker reactivo. No se debe presentar la ausencia de pagaduría como prueba de resiliencia ante un proveedor real.

## Verificación y límites de la conclusión

La medición registrada usó 50 VUs y 25.000 iteraciones por escenario: radicación p95 147,23 ms (cumple 300 ms); simulación p95 196,84 ms (no cumple 150 ms). Las verificaciones funcionales de esos escenarios dieron 100 % y las peticiones fallidas reportadas fueron 0. Esto valida el comportamiento medido del corte local, no demuestra qué ocurriría bajo una pagaduría real ni en otro hardware. El análisis anterior corresponde al simulador de otro equipo descrito en el enunciado.

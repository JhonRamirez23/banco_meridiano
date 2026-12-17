# Medición de rendimiento

La carga de datos se ejecuta al iniciar el backend con el perfil `perf`. Desde la raíz del repositorio, inicia los servicios con el override de rendimiento:

```powershell
docker compose --env-file backend/.env -f backend/compose.yaml -f backend/compose.perf.yaml up --build
```

El perfil agrega 75.000 pensionados ficticios y exactamente 300.000 libranzas al PostgreSQL existente. El script es idempotente. Usa una base local de prueba; no ejecutes la medición contra datos de producción.

El perfil de rendimiento configura el pool R2DBC en 50 conexiones para la carga de 50 usuarios virtuales. Puedes modificar `R2DBC_POOL_MAX_SIZE` en `backend/.env` para comparar otros tamaños; el valor predeterminado del perfil `perf` es 50.

Con la aplicación en `http://localhost:8080`, ejecuta desde PowerShell en la raíz del repositorio:

```powershell
docker run --rm -v "${PWD}/backend/perf:/scripts:ro" -e BASE_URL=http://host.docker.internal:8080 -e MODE=simulacion -e VUS=50 -e ITERATIONS=500 grafana/k6 run /scripts/k6.js
```

Después ejecuta la radicación con pensionados que no tienen una solicitud radicada:

```powershell
docker run --rm -v "${PWD}/backend/perf:/scripts:ro" -e BASE_URL=http://host.docker.internal:8080 -e MODE=radicacion -e VUS=50 -e ITERATIONS=500 -e PENSIONADO_OFFSET=0 grafana/k6 run /scripts/k6.js
```

El escenario usa 50 usuarios virtuales y 500 iteraciones por usuario. k6 falla si el p95 de simulación supera 150 ms, el p95 de radicación supera 300 ms, o las verificaciones de respuesta bajan de 99 %. Cada ejecución de radicación consume 25.000 pensionados. Para otra ejecución, cambia `PENSIONADO_OFFSET` a `25000` y luego a `50000`.

Registra los p95 observados y las características del equipo en `DECISIONES.md`. Los umbrales configurados no son resultados medidos. Para detener los servicios, presiona `Ctrl+C` y ejecuta `docker compose --env-file backend/.env -f backend/compose.yaml -f backend/compose.perf.yaml down`.

Después de terminar las mediciones, `perf-cleanup.sql` elimina los pensionados y libranzas sintéticos por el prefijo `TEST` y los IDs `LP-`. Ejecútalo con el cliente SQL conectado a la base de datos local solo cuando ya no necesites repetir la carga.

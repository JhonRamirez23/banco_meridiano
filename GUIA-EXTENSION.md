> **BORRADOR PARA REVISIÓN DE LA PERSONA USUARIA.** La extensión no está implementada. Revisar los nombres de dominio y reescribir esta guía con tus palabras antes de entregarla.

# Guía de extensión: destino del crédito

Esta guía agrega `destino` con las opciones salud, vivienda, educación y libre inversión. No se agrega una entidad, un endpoint ni una pantalla nuevos: el campo pertenece a la libranza y al flujo existente.

## 1. Acordar contrato y tratamiento de datos anteriores

Usa códigos estables en API/BD —`SALUD`, `VIVIENDA`, `EDUCACION`, `LIBRE_INVERSION`— y presenta etiquetas legibles en español. Antes de migrar, decide cómo representar las libranzas históricas cuyo destino no se conoce. No asignes un destino ficticio para satisfacer una restricción `NOT NULL`: conserva esos registros como desconocidos, o consigue una clasificación aprobada antes de exigir el campo en todas las filas.

El destino no modifica las fórmulas actuales. Por tanto, se envía en la radicación y se persiste junto al crédito; no se agrega al cuerpo de simulación mientras no afecte sus condiciones.

## 2. Dominio

1. Agrega un tipo de dominio `DestinoCredito` con los cuatro valores acordados. No lo modeles como entidad de negocio.
2. Incorpora el destino a `Libranza` y a la entrada que crea una libranza.
3. Mantén la regla de que una radicación nueva debe tener un destino válido. El dominio no debe depender de Spring.
4. Si un cambio de destino alterara tasa, seguro o condiciones, define esa regla con negocio y haz que simulación y radicación recalculen usando la misma regla. En la extensión solicitada, el campo solo clasifica el crédito.

## 3. Persistencia

1. Añade una columna `destino` a `libranza`, con tipo `VARCHAR` y longitud acordada.
2. Actualiza `schema.sql` para instalaciones nuevas y añade una evolución idempotente (`ALTER TABLE ... ADD COLUMN IF NOT EXISTS`) porque el volumen PostgreSQL persiste entre arranques.
3. Conserva `NULL` para filas históricas sin información confirmada; exige un valor al insertar nuevas RADICADAS desde la aplicación.
4. Actualiza los `INSERT` de `data.sql` y `perf-seed.sql` donde deban generar libranzas nuevas. Para los datos de muestra, asigna destinos ficticios de forma explícita y consistente; no cambies ni borres datos reales.
5. Actualiza el mapeo R2DBC de `Libranza` y prueba lectura e inserción en PostgreSQL con Testcontainers.

## 4. API y validación

1. Añade `destino` obligatorio a `RadicacionRequest`. Bean Validation debe rechazar ausencia y el binding debe rechazar códigos que no pertenezcan al enum con `400` `application/problem+json`.
2. No agregues el campo a `SimulacionRequest` ni a la respuesta de simulación mientras el destino no cambie el cálculo.
3. Añade `destino` a `RadicacionResponse` para que la confirmación muestre lo que se persistió, no una copia local sin validar.
4. Mantén el recálculo de cuota en el servidor y la protección de una sola RADICADA. Si se completa D-06, incorpora el destino a la comparación del contenido idempotente.

## 5. Frontend y confirmación

1. Agrega un `<select>` con etiqueta visible “Destino del crédito”, opción inicial vacía y las cuatro etiquetas acordadas. No uses un control personalizado sin necesidad.
2. Añade validación requerida al formulario reactivo y muestra el error junto al campo con `aria-describedby` y `aria-invalid`.
3. Habilita “Aceptar simulación” solo si el destino está seleccionado y la última simulación del servidor sigue siendo viable y corresponde al monto/plazo actuales.
4. Envía el código elegido al endpoint de radicación. Al confirmar, muestra la etiqueta del destino devuelta por el servidor junto al número, monto y plazo.
5. No guardes el destino ni otros datos del crédito en almacenamiento del navegador ni en la URL; mantenlo en memoria como el resto del formulario.

## 6. Pruebas y cierre

- **Dominio/backend:** valores permitidos, destino ausente, código inválido, rechazo `400`, radicación `201`, persistencia y lectura del destino.
- **Contrato:** verificar que la respuesta de simulación no cambió y que la respuesta de radicación incluye el destino guardado.
- **Frontend:** selección obligatoria, mensaje asociado accesiblemente, solicitud enviada y confirmación con el destino de la respuesta.
- **Regresión:** verificar que cuota, capacidad, edad, exclusión de RADICADA e idempotencia (cuando se implemente) siguen funcionando.
- Ejecutar el comando unificado del README, auditoría axe y revisión de teclado; registrar decisiones de migración, resultados y trabajo pendiente en `DECISIONES.md`.

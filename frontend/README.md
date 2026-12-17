# Frontend

Aplicación Angular 21 para simular y radicar una libranza. Las pruebas unitarias usan el runner de Angular CLI; la revisión automática de accesibilidad usa Playwright, Chromium y axe.

## Instalar y ejecutar

Desde `frontend`:

```powershell
npm ci
npm start
```

La interfaz queda en `http://localhost:4200`. El proxy de desarrollo envía las solicitudes `/api/**` al backend local y agrega `X-Pensionado-Id`.

## Verificaciones

Pruebas unitarias:

```powershell
npx ng test --watch=false
```

Primera ejecución de accesibilidad: instala Chromium y corre axe sobre la pantalla inicial y el resultado simulado. La API se sustituye en la prueba; no requiere backend ni modifica datos.

```powershell
npx playwright install chromium
npm run test:a11y
```

La auditoría usa los criterios WCAG 2.0 A/AA, WCAG 2.1 A/AA y WCAG 2.2 AA, y falla ante violaciones de impacto crítico o serio.

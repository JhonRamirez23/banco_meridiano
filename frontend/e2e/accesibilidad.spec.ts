import AxeBuilder from '@axe-core/playwright';
import { expect, test, type Page } from '@playwright/test';

test('pantalla y resultado de simulación no tienen violaciones WCAG críticas o serias', async ({ page }) => {
  await page.route('**/api/v1/libranzas/simulaciones', async (route) => {
    const request = route.request().postDataJSON() as { monto?: number; plazoMeses?: number } | null;
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify({
        montoMinimo: 1_000_000,
        montoMaximo: 36_300_000,
        plazoMinimo: 12,
        plazoMaximo: 120,
        capacidadDisponible: 798_000,
        cuentaAbono: 'XXXX2345',
        simulacion: request?.monto && request.plazoMeses
          ? {
              monto: request.monto,
              plazoMeses: request.plazoMeses,
              tasaEA: 19.5,
              tasaMensual: 1.4956,
              cuotaCredito: 734_548,
              seguro: 33_250,
              cuotaTotal: 767_798,
              viable: true,
              motivo: null,
            }
          : null,
      }),
    });
  });

  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'Calcula tu libranza' })).toBeVisible();

  await verificarAccesibilidad(page, 'pantalla inicial');

  await page.getByLabel('Monto solicitado').fill('35000000');
  await page.getByLabel('Plazo').fill('84');
  await expect(page.getByRole('heading', { name: 'Tu simulación es viable' })).toBeVisible();
  await verificarAccesibilidad(page, 'resultado de simulación');
});

async function verificarAccesibilidad(page: Page, estado: string): Promise<void> {
  const results = await new AxeBuilder({ page })
    .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'wcag22aa'])
    .analyze();
  const seriousViolations = results.violations.filter((violation) =>
    violation.impact === 'critical' || violation.impact === 'serious',
  );

  expect(seriousViolations, `Violaciones en ${estado}`).toEqual([]);
}

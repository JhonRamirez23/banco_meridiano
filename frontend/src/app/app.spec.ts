import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { App, simulacionPuedeRadicarse } from './app';
import { SimulacionResponse } from './simulacion.api';

const resultadoViable: SimulacionResponse = {
  montoMinimo: 1_000_000,
  montoMaximo: 36_300_000,
  plazoMinimo: 12,
  plazoMaximo: 100,
  capacidadDisponible: 798_000,
  cuentaAbono: 'XXXX2345',
  simulacion: {
    monto: 35_000_000,
    plazoMeses: 84,
    tasaEA: 19.5,
    tasaMensual: 1.4956,
    cuotaCredito: 734_548,
    seguro: 33_250,
    cuotaTotal: 767_798,
    viable: true,
    motivo: null,
  },
};

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('renderiza el formulario de simulación en español', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Calcula tu libranza');
    expect(compiled.querySelector('label[for="monto"]')?.textContent).toContain('Monto solicitado');
    expect(compiled.querySelector('label[for="plazo"]')?.textContent).toContain('Plazo');
    fixture.destroy();
  });
});

describe('habilitación de la radicación', () => {
  it('permite aceptar la última simulación viable para los valores actuales', () => {
    expect(simulacionPuedeRadicarse(resultadoViable, 35_000_000, 84, false)).toBe(true);
  });

  it('bloquea una simulación pendiente o no viable', () => {
    expect(simulacionPuedeRadicarse(resultadoViable, 35_000_000, 84, true)).toBe(false);
    expect(simulacionPuedeRadicarse(
      { ...resultadoViable, simulacion: { ...resultadoViable.simulacion!, viable: false } },
      35_000_000,
      84,
      false,
    )).toBe(false);
  });

  it('bloquea una simulación que no corresponde al formulario actual', () => {
    expect(simulacionPuedeRadicarse(resultadoViable, 34_000_000, 84, false)).toBe(false);
    expect(simulacionPuedeRadicarse(resultadoViable, 35_000_000, 72, false)).toBe(false);
  });
});

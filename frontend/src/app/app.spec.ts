import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { HttpErrorResponse } from '@angular/common/http';
import {
  App,
  esSesionExpirada,
  formatearFechaBogota,
  simulacionPuedeRadicarse,
  textoMotivoSimulacion,
} from './app';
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
    expect(compiled.querySelector('dialog[aria-labelledby="session-title"]')).not.toBeNull();
    expect(compiled.querySelector('footer')?.textContent).toContain('la solicitud queda en revisión de la pagaduría');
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

describe('expiración de sesión', () => {
  it('reconoce el problema SESION_EXPIRADA del servidor', () => {
    expect(esSesionExpirada(new HttpErrorResponse({
      status: 401,
      error: { codigo: 'SESION_EXPIRADA' },
    }))).toBe(true);
  });

  it('no confunde otros errores con una sesión expirada', () => {
    expect(esSesionExpirada(new HttpErrorResponse({
      status: 401,
      error: { codigo: 'NO_AUTORIZADO' },
    }))).toBe(false);
    expect(esSesionExpirada(new HttpErrorResponse({
      status: 500,
      error: { codigo: 'SESION_EXPIRADA' },
    }))).toBe(false);
  });
});

describe('formato de fecha de radicación', () => {
  it('presenta la fecha en español y en la zona horaria de Bogotá', () => {
    const fecha = formatearFechaBogota('2026-12-16T19:06:31.527954286-05:00');

    expect(fecha).toContain('16 de diciembre de 2026');
    expect(fecha).toContain('7:06');
    expect(fecha).not.toContain('T19:06');
  });
});

describe('mensajes de viabilidad', () => {
  it('explica que ya existe una solicitud en curso sin mostrar el código técnico', () => {
    const mensaje = textoMotivoSimulacion('SOLICITUD_EN_CURSO');

    expect(mensaje).toContain('Ya tienes una solicitud de libranza en curso');
    expect(mensaje).not.toContain('SOLICITUD_EN_CURSO');
  });
});

describe('aviso de inactividad', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    vi.useFakeTimers();
  });

  afterEach(() => vi.useRealTimers());

  it('muestra el diálogo a los cuatro minutos y no envía un latido automático', () => {
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();

    const dialogo = fixture.nativeElement.querySelector('dialog') as HTMLDialogElement;
    Object.defineProperty(dialogo, 'showModal', {
      value: () => dialogo.setAttribute('open', ''),
    });

    vi.advanceTimersByTime(400);
    const simulacionInicial = http.expectOne('/api/v1/libranzas/simulaciones');
    simulacionInicial.flush({
      montoMinimo: 1_000_000,
      montoMaximo: 36_300_000,
      plazoMinimo: 12,
      plazoMaximo: 100,
      capacidadDisponible: 798_000,
      cuentaAbono: 'XXXX2345',
      simulacion: null,
    });

    vi.advanceTimersByTime(4 * 60 * 1000);
    vi.advanceTimersByTime(1);
    fixture.detectChanges();

    expect(dialogo.hasAttribute('open')).toBe(true);
    expect(dialogo.textContent).toContain('Seguir conectado');
    expect(http.match('/api/v1/libranzas/simulaciones')).toHaveLength(0);
    fixture.destroy();
    http.verify();
  });
});

import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { RadicacionResponse, SimulacionApi, SimulacionResponse } from './simulacion.api';

describe('SimulacionApi', () => {
  let api: SimulacionApi;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(SimulacionApi);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('envía una simulación al endpoint v1', () => {
    const solicitud = { monto: 35_000_000, plazoMeses: 84 };
    const respuesta: SimulacionResponse = {
      montoMinimo: 1_000_000,
      montoMaximo: 36_300_000,
      plazoMinimo: 12,
      plazoMaximo: 100,
      capacidadDisponible: 798_000,
      cuentaAbono: 'XXXX2345',
      simulacion: null,
    };

    api.simular(solicitud).subscribe((resultado) => expect(resultado).toEqual(respuesta));

    const request = http.expectOne('/api/v1/libranzas/simulaciones');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(solicitud);
    request.flush(respuesta);
  });

  it('usa una simulación sin cuerpo como latido cuando la persona lo solicita', () => {
    api.simular(null).subscribe();

    const request = http.expectOne('/api/v1/libranzas/simulaciones');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();
    request.flush({
      montoMinimo: 1_000_000,
      montoMaximo: 36_300_000,
      plazoMinimo: 12,
      plazoMaximo: 100,
      capacidadDisponible: 798_000,
      cuentaAbono: 'XXXX2345',
      simulacion: null,
    });
  });

  it('envía la cuota total aceptada y recibe la confirmación de radicación', () => {
    const solicitud = { monto: 1_000_000, plazoMeses: 12, cuotaTotalAceptada: 91_506 };
    const respuesta: RadicacionResponse = {
      id: 'LB-20261216-000001',
      estado: 'RADICADA',
      monto: 1_000_000,
      plazoMeses: 12,
      tasaEA: 16.8,
      cuotaCredito: 90_556,
      seguro: 950,
      cuotaTotal: 91_506,
      cuentaAbono: 'XXXX0981',
      radicadaEn: '2026-12-16T18:00:00-05:00',
    };

    api.radicar(solicitud).subscribe((resultado) => expect(resultado).toEqual(respuesta));

    const request = http.expectOne('/api/v1/libranzas');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(solicitud);
    request.flush(respuesta);
  });
});

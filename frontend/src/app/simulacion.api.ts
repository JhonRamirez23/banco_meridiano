import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface SimulacionRequest {
  monto?: number;
  plazoMeses?: number;
}

export interface ResultadoSimulacion {
  monto: number;
  plazoMeses: number;
  tasaEA: number;
  tasaMensual: number;
  cuotaCredito: number;
  seguro: number;
  cuotaTotal: number;
  viable: boolean;
  motivo: string | null;
}

export interface SimulacionResponse {
  montoMinimo: number;
  montoMaximo: number;
  plazoMinimo: number;
  plazoMaximo: number;
  capacidadDisponible: number;
  cuentaAbono: string;
  simulacion: ResultadoSimulacion | null;
}

export interface RadicacionRequest {
  monto: number;
  plazoMeses: number;
  cuotaTotalAceptada: number;
}

export interface RadicacionResponse {
  id: string;
  estado: string;
  monto: number;
  plazoMeses: number;
  tasaEA: number;
  cuotaCredito: number;
  seguro: number;
  cuotaTotal: number;
  cuentaAbono: string;
  radicadaEn: string;
}

@Injectable({ providedIn: 'root' })
export class SimulacionApi {
  private readonly http = inject(HttpClient);

  simular(solicitud: SimulacionRequest | null): Observable<SimulacionResponse> {
    return this.http.post<SimulacionResponse>('/api/v1/libranzas/simulaciones', solicitud);
  }

  radicar(solicitud: RadicacionRequest): Observable<RadicacionResponse> {
    return this.http.post<RadicacionResponse>('/api/v1/libranzas', solicitud);
  }
}

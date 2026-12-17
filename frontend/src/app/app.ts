import { HttpErrorResponse } from '@angular/common/http';
import { isPlatformBrowser } from '@angular/common';
import {
  Component,
  DestroyRef,
  ElementRef,
  OnInit,
  PLATFORM_ID,
  ViewChild,
  inject,
  signal,
} from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Subscription, catchError, debounceTime, finalize, map, of, startWith, switchMap, tap, timer } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  RadicacionResponse,
  SimulacionApi,
  SimulacionRequest,
  SimulacionResponse,
} from './simulacion.api';
import { montoValidator, plazoValidator } from './simulacion.validators';

type EstadoSimulacion = {
  resultado: SimulacionResponse | null;
  error: string | null;
};

type AvisoSesion = 'inactiva' | 'expirada';

const mensajesDeRegla: Record<string, string> = {
  SOLICITUD_EN_CURSO: 'Ya tienes una solicitud de libranza en curso. No puedes radicar otra mientras esté pendiente.',
  PLAZO_EXCEDE_EDAD: 'El plazo supera la edad máxima permitida.',
  CAPACIDAD_INSUFICIENTE: 'La cuota supera tu capacidad disponible.',
  CUOTA_DESACTUALIZADA: 'Las condiciones cambiaron. Vuelve a simular para continuar.',
};

export function esSesionExpirada(error: HttpErrorResponse): boolean {
  return error.status === 401 && error.error?.codigo === 'SESION_EXPIRADA';
}

export function formatearFechaBogota(instante: string): string {
  return new Intl.DateTimeFormat('es-CO', {
    dateStyle: 'long',
    timeStyle: 'short',
    timeZone: 'America/Bogota',
  }).format(new Date(instante));
}

export function textoMotivoSimulacion(motivo: string | null): string {
  return motivo ? mensajesDeRegla[motivo] ?? 'La simulación no cumple las condiciones para radicar.' : '';
}

export function simulacionPuedeRadicarse(
  respuesta: SimulacionResponse | null,
  montoActual: number | null,
  plazoActual: number | null,
  simulacionPendiente: boolean,
): boolean {
  const simulacion = respuesta?.simulacion;
  return simulacionPendiente === false
    && simulacion?.viable === true
    && montoActual !== null
    && plazoActual !== null
    && simulacion.monto === montoActual
    && simulacion.plazoMeses === plazoActual;
}

@Component({
  selector: 'app-root',
  imports: [ReactiveFormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private readonly api = inject(SimulacionApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly esNavegador = isPlatformBrowser(inject(PLATFORM_ID));
  private temporizadorSesion: Subscription | null = null;
  private focoSesionPendiente: ReturnType<typeof setTimeout> | null = null;

  @ViewChild('dialogoSesion')
  private dialogoSesion?: ElementRef<HTMLDialogElement>;

  protected readonly formulario = new FormGroup({
    monto: new FormControl<number | null>(null, montoValidator()),
    plazoMeses: new FormControl<number | null>(null, plazoValidator()),
  });
  protected readonly resultado = signal<SimulacionResponse | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly radicando = signal(false);
  protected readonly resultadoRadicacion = signal<RadicacionResponse | null>(null);
  protected readonly errorRadicacion = signal<string | null>(null);
  protected readonly avisoSesion = signal<AvisoSesion | null>(null);
  protected readonly latidoPendiente = signal(false);
  protected readonly errorSesion = signal<string | null>(null);

  ngOnInit(): void {
    if (!this.esNavegador) return;

    this.programarAvisoSesion();
    this.destroyRef.onDestroy(() => {
      this.temporizadorSesion?.unsubscribe();
      if (this.focoSesionPendiente !== null) clearTimeout(this.focoSesionPendiente);
    });

    this.formulario.valueChanges
      .pipe(
        startWith(this.formulario.getRawValue()),
        tap(() => {
          this.cargando.set(true);
          this.resultado.set(null);
          this.error.set(null);
          this.resultadoRadicacion.set(null);
          this.errorRadicacion.set(null);
        }),
        debounceTime(400),
        switchMap((valores) => {
          if (this.formulario.invalid) {
            return of<EstadoSimulacion>({ resultado: null, error: null });
          }

          const solicitud: SimulacionRequest = {};
          if (valores.monto != null) solicitud.monto = valores.monto;
          if (valores.plazoMeses != null) solicitud.plazoMeses = valores.plazoMeses;

          this.cancelarAvisoSesion();
          return this.api.simular(Object.keys(solicitud).length ? solicitud : null).pipe(
            map((resultado): EstadoSimulacion => ({ resultado, error: null })),
            catchError((error: HttpErrorResponse) => {
              if (esSesionExpirada(error)) {
                this.abrirAvisoSesion('expirada');
                return of<EstadoSimulacion>({ resultado: null, error: null });
              }
              return of<EstadoSimulacion>({
                resultado: null,
                error: error.status === 404
                  ? 'No encontramos los datos del pensionado.'
                  : 'No fue posible consultar la simulación. Intenta de nuevo.',
              });
            }),
            finalize(() => this.programarAvisoSesion()),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((estado) => {
        this.resultado.set(estado.resultado);
        this.error.set(estado.error);
        this.cargando.set(false);
      });
  }

  protected pesos(valor: number): string {
    return new Intl.NumberFormat('es-CO', {
      style: 'currency',
      currency: 'COP',
      maximumFractionDigits: 0,
    }).format(valor);
  }

  protected fechaBogota(instante: string): string {
    return formatearFechaBogota(instante);
  }

  protected textoMotivo(motivo: string | null): string {
    return textoMotivoSimulacion(motivo);
  }

  protected get errorMonto(): boolean {
    const control = this.formulario.controls.monto;
    return control.invalid && (control.dirty || control.touched);
  }

  protected get errorPlazo(): boolean {
    const control = this.formulario.controls.plazoMeses;
    return control.invalid && (control.dirty || control.touched);
  }

  protected get puedeRadicar(): boolean {
    const valores = this.formulario.getRawValue();
    return !this.radicando()
      && this.resultadoRadicacion() === null
      && simulacionPuedeRadicarse(
        this.resultado(),
        valores.monto,
        valores.plazoMeses,
        this.cargando(),
      );
  }

  protected cancelarCierreSesion(evento: Event): void {
    evento.preventDefault();
  }

  protected seguirConectado(): void {
    if (this.latidoPendiente()) return;
    this.latidoPendiente.set(true);
    this.errorSesion.set(null);
    this.cancelarAvisoSesion();

    this.api.simular(null).pipe(
      catchError((error: HttpErrorResponse) => {
        if (esSesionExpirada(error)) {
          this.abrirAvisoSesion('expirada');
          return of(null);
        }
        this.errorSesion.set('No fue posible renovar la sesión. Intenta de nuevo.');
        return of(null);
      }),
      finalize(() => {
        this.latidoPendiente.set(false);
        this.programarAvisoSesion();
      }),
    ).subscribe((respuesta) => {
      if (!respuesta) return;
      this.cerrarAvisoSesion();
      this.formulario.updateValueAndValidity({ emitEvent: true });
    });
  }

  protected reautenticar(): void {
    this.errorSesion.set(null);
    this.cerrarAvisoSesion();
    this.formulario.updateValueAndValidity({ emitEvent: true });
  }

  protected radicar(): void {
    if (!this.puedeRadicar) return;

    const simulacion = this.resultado()?.simulacion;
    if (!simulacion) return;

    this.cancelarAvisoSesion();
    this.radicando.set(true);
    this.errorRadicacion.set(null);
    this.api.radicar({
      monto: simulacion.monto,
      plazoMeses: simulacion.plazoMeses,
      cuotaTotalAceptada: simulacion.cuotaTotal,
    }).pipe(
      catchError((error: HttpErrorResponse) => {
        if (esSesionExpirada(error)) {
          this.abrirAvisoSesion('expirada');
          this.errorRadicacion.set(null);
          return of(null);
        }
        const codigo = error.error?.codigo;
        this.errorRadicacion.set(
          mensajesDeRegla[codigo] ?? 'No fue posible radicar la solicitud. Intenta de nuevo.',
        );
        return of(null);
      }),
      finalize(() => this.programarAvisoSesion()),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe((respuesta) => {
      if (respuesta) this.resultadoRadicacion.set(respuesta);
      this.radicando.set(false);
    });
  }

  private cancelarAvisoSesion(): void {
    this.temporizadorSesion?.unsubscribe();
    this.temporizadorSesion = null;
  }

  private programarAvisoSesion(): void {
    this.cancelarAvisoSesion();
    if (!this.esNavegador || this.avisoSesion() !== null) return;

    this.temporizadorSesion = timer(4 * 60 * 1000)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.abrirAvisoSesion('inactiva'));
  }

  private abrirAvisoSesion(aviso: AvisoSesion): void {
    this.avisoSesion.set(aviso);
    this.resultado.set(null);
    this.focoSesionPendiente = setTimeout(() => {
      const dialogo = this.dialogoSesion?.nativeElement;
      if (!dialogo) return;
      if (!dialogo.open) dialogo.showModal();
      dialogo.querySelector<HTMLButtonElement>('button')?.focus();
      this.focoSesionPendiente = null;
    });
  }

  private cerrarAvisoSesion(): void {
    const dialogo = this.dialogoSesion?.nativeElement;
    if (dialogo?.open) dialogo.close();
    this.avisoSesion.set(null);
  }
}

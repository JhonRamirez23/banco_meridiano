import { HttpErrorResponse } from '@angular/common/http';
import { isPlatformBrowser } from '@angular/common';
import { Component, DestroyRef, OnInit, PLATFORM_ID, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { catchError, debounceTime, map, of, startWith, switchMap, tap } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { SimulacionApi, SimulacionRequest, SimulacionResponse } from './simulacion.api';
import { montoValidator, plazoValidator } from './simulacion.validators';

type EstadoSimulacion = {
  resultado: SimulacionResponse | null;
  error: string | null;
};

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

  protected readonly formulario = new FormGroup({
    monto: new FormControl<number | null>(null, montoValidator()),
    plazoMeses: new FormControl<number | null>(null, plazoValidator()),
  });
  protected readonly resultado = signal<SimulacionResponse | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    if (!this.esNavegador) return;

    this.formulario.valueChanges
      .pipe(
        startWith(this.formulario.getRawValue()),
        tap(() => {
          this.cargando.set(true);
          this.resultado.set(null);
          this.error.set(null);
        }),
        debounceTime(400),
        switchMap((valores) => {
          if (this.formulario.invalid) {
            return of<EstadoSimulacion>({ resultado: null, error: null });
          }

          const solicitud: SimulacionRequest = {};
          if (valores.monto != null) solicitud.monto = valores.monto;
          if (valores.plazoMeses != null) solicitud.plazoMeses = valores.plazoMeses;

          return this.api.simular(Object.keys(solicitud).length ? solicitud : null).pipe(
            map((resultado): EstadoSimulacion => ({ resultado, error: null })),
            catchError((error: HttpErrorResponse) =>
              of<EstadoSimulacion>({
                resultado: null,
                error: error.status === 404
                  ? 'No encontramos los datos del pensionado.'
                  : 'No fue posible consultar la simulación. Intenta de nuevo.',
              }),
            ),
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

  protected get errorMonto(): boolean {
    const control = this.formulario.controls.monto;
    return control.invalid && (control.dirty || control.touched);
  }

  protected get errorPlazo(): boolean {
    const control = this.formulario.controls.plazoMeses;
    return control.invalid && (control.dirty || control.touched);
  }
}

import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const MONTO_MINIMO = 1_000_000;
export const MONTO_MAXIMO = 80_000_000;
export const INCREMENTO_MONTO = 100_000;
export const PLAZO_MINIMO = 12;
export const PLAZO_MAXIMO = 120;

export function montoValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const monto = control.value;
    if (monto === null || monto === '') return null;
    if (
      !Number.isInteger(monto) ||
      monto < MONTO_MINIMO ||
      monto > MONTO_MAXIMO ||
      monto % INCREMENTO_MONTO !== 0
    ) {
      return { montoInvalido: true };
    }
    return null;
  };
}

export function plazoValidator(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const plazo = control.value;
    if (plazo === null || plazo === '') return null;
    if (!Number.isInteger(plazo) || plazo < PLAZO_MINIMO || plazo > PLAZO_MAXIMO) {
      return { plazoInvalido: true };
    }
    return null;
  };
}

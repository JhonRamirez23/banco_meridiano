import { FormControl } from '@angular/forms';
import { montoValidator, plazoValidator } from './simulacion.validators';

describe('validadores de simulación', () => {
  const casosMonto: [number, boolean][] = [
    [999_999, false],
    [1_000_000, true],
    [1_050_000, false],
    [80_000_000, true],
    [80_100_000, false],
  ];

  for (const [monto, valido] of casosMonto) {
    it(`valida el monto ${monto}`, () => {
      const control = new FormControl(monto, montoValidator());
      expect(control.valid).toBe(valido);
    });
  }

  const casosPlazo: [number, boolean][] = [
    [11, false],
    [12, true],
    [120, true],
    [121, false],
  ];

  for (const [plazo, valido] of casosPlazo) {
    it(`valida el plazo ${plazo}`, () => {
      const control = new FormControl(plazo, plazoValidator());
      expect(control.valid).toBe(valido);
    });
  }
});

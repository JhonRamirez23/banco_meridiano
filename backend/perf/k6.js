import http from 'k6/http';
import { check } from 'k6';

const mode = __ENV.MODE || 'simulacion';
const vus = Number(__ENV.VUS || 50);
const iterations = Number(__ENV.ITERATIONS || 500);
const offset = Number(__ENV.PENSIONADO_OFFSET || 0);
const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
const expectedStatus = mode === 'radicacion' ? 201 : 200;
const p95Limit = mode === 'radicacion' ? 300 : 150;

export const options = {
  scenarios: {
    carga: {
      executor: 'per-vu-iterations',
      vus,
      iterations,
      maxDuration: '10m',
    },
  },
  thresholds: {
    http_req_duration: [`p(95)<${p95Limit}`],
    checks: ['rate>0.99'],
  },
};

export default function () {
  const persona = 100000 + offset + ((__VU - 1) * iterations) + __ITER;
  const headers = {
    'Content-Type': 'application/json',
    'X-Pensionado-Id': `P-${persona}`,
  };

  const url = mode === 'radicacion'
    ? `${baseUrl}/api/v1/libranzas`
    : `${baseUrl}/api/v1/libranzas/simulaciones`;
  const payload = mode === 'radicacion'
    ? JSON.stringify({ monto: 1000000, plazoMeses: 12, cuotaTotalAceptada: 91506 })
    : JSON.stringify({ monto: 1000000, plazoMeses: 12 });

  const response = http.post(url, payload, { headers });
  check(response, {
    [`${mode} devuelve ${expectedStatus}`]: (res) => res.status === expectedStatus,
    'responde sin almacenar en caché': (res) => res.headers['Cache-Control'] === 'no-store',
    'la simulación informa viabilidad': (res) => mode !== 'simulacion'
      || res.json('simulacion.viable') === true,
  });
}

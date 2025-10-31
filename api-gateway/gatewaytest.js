import http from 'k6/http';
import { check } from 'k6';
import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';
import { Trend, Counter, Rate } from 'k6/metrics';
import { textSummary } from 'https://jslib.k6.io/k6-summary/0.0.3/index.js';

// Metrics
const reqDuration = new Trend('req_duration_ms', true);
const reqSizes = new Trend('request_bytes', true);
const resSizes = new Trend('response_bytes', true);
const successRate = new Rate('checks_success');
const reqCount = new Counter('requests_total');

// Options: set your desired rate and maxVUs here
export let options = {
  scenarios: {
    fixed_rps: {
      executor: 'constant-arrival-rate',
      rate: 2000,
      timeUnit: '3s',
      duration: '30s',
      preAllocatedVUs: 50,
      maxVUs: 400,
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.05'],
    'req_duration_ms': ['p(95)<1000'],
  },
  discardResponseBodies: false, // keep bodies if you want them in the sample
};

// Users list
const USERS = [1, 2];

export default function () {
  const userId = USERS[__ITER % USERS.length]; // balanced alternation
  const idemp = uuidv4();
  const payloadObj = {
    userId: userId,
    eventId: 25,
    seats: 1,
    amount: 1,
    idempotencyKey: idemp,
  };
  const body = JSON.stringify(payloadObj);
  const params = {
    headers: {
      Accept: '*/*',
      'Content-Type': 'application/json',
      'X-User-Id': String(userId),
      'Idempotency-Key': idemp,
    },
    tags: { userId: String(userId) }, // tags appear in k6 samples
  };

  const start = Date.now();
  const res = http.post('http://localhost:8080/api/bookings', body, params);
  const dur = Date.now() - start;

  // metrics
  reqCount.add(1, { userId: String(userId) });
  reqDuration.add(dur, { userId: String(userId) });
  reqSizes.add(body.length, { userId: String(userId) });
  resSizes.add(res.body ? res.body.length : 0, { userId: String(userId) });
  const ok = res && res.status >= 200 && res.status < 300;
  successRate.add(ok, { userId: String(userId) });

  // keep one detailed per-request sample available to summary by attaching custom fields
  // Note: avoid massive bodies at high RPS. Set discardResponseBodies false if you need bodies.
  // Checks still recorded as metric name 'checks_success' through successRate and check below.
  check(res, { 'status is 2xx': () => ok });
}

// Produces detailed JSON file and standard text summary at test end
export function handleSummary(data) {
  // data contains all k6 metrics and samples.
  // Write a full JSON dump and a human-readable summary.
  return {
    'summary_full.json': JSON.stringify(data, null, 2),
    'summary.txt': textSummary(data, { indent: ' ', enableColors: false }),
  };
}

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

const errorRate = new Rate('errors');

// Spike test - simulating sudden traffic surge (Black Friday)
export const options = {
  stages: [
    { duration: '1m', target: 100 },    // Normal traffic
    { duration: '30s', target: 100 },   // Steady state
    { duration: '10s', target: 5000 },  // Sudden spike!
    { duration: '3m', target: 5000 },   // Maintain spike
    { duration: '10s', target: 10000 }, // Even bigger spike!
    { duration: '2m', target: 10000 },  // Maintain peak
    { duration: '2m', target: 100 },    // Back to normal
    { duration: '1m', target: 0 },      // Ramp down
  ],
  thresholds: {
    http_req_duration: ['p(99)<3000'],  // 99% under 3s during spike
    http_req_failed: ['rate<0.10'],     // Max 10% error rate during spike
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

function generateOrder() {
  return {
    userId: `user_${Math.floor(Math.random() * 50000)}`,
    productId: `hot_product_${Math.floor(Math.random() * 10)}`, // Limited products (Black Friday deals)
    quantity: Math.floor(Math.random() * 3) + 1,
    amount: (Math.random() * 200 + 99).toFixed(2),
  };
}

export default function () {
  const payload = JSON.stringify(generateOrder());
  
  const res = http.post(`${BASE_URL}/api/orders`, payload, {
    headers: { 'Content-Type': 'application/json' },
    timeout: '10s',
  });
  
  const success = check(res, {
    'status is 201': (r) => r.status === 201,
    'not timeout': (r) => r.timings.duration < 10000,
  });
  
  errorRate.add(!success);
  
  // Very short sleep during spike
  sleep(0.05);
}

export function handleSummary(data) {
  console.log('=== SPIKE TEST SUMMARY ===');
  console.log(`Total Requests: ${data.metrics.http_reqs.values.count}`);
  console.log(`Failed Requests: ${data.metrics.http_req_failed.values.rate * 100}%`);
  console.log(`P95 Latency: ${data.metrics.http_req_duration.values['p(95)']}ms`);
  console.log(`P99 Latency: ${data.metrics.http_req_duration.values['p(99)']}ms`);
  
  return {
    'spike-test-results.json': JSON.stringify(data, null, 2),
  };
}

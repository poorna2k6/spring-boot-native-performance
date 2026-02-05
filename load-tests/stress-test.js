import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');
const concurrency = new Trend('concurrent_requests');

// High concurrency test
export const options = {
  stages: [
    { duration: '2m', target: 2000 },   // Ramp up to 2k users
    { duration: '5m', target: 2000 },   // Stay at 2k users
    { duration: '2m', target: 5000 },   // Ramp up to 5k users
    { duration: '5m', target: 5000 },   // Stay at 5k users
    { duration: '2m', target: 10000 },  // Ramp up to 10k users
    { duration: '5m', target: 10000 },  // Stress test at 10k users
    { duration: '3m', target: 0 },      // Ramp down
  ],
  thresholds: {
    http_req_duration: ['p(99)<2000'],  // 99% of requests under 2s
    http_req_failed: ['rate<0.05'],     // Error rate under 5%
    errors: ['rate<0.10'],              // Custom error rate under 10%
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

function generateOrder() {
  return {
    userId: `user_${Math.floor(Math.random() * 10000)}`,
    productId: `product_${Math.floor(Math.random() * 1000)}`,
    quantity: Math.floor(Math.random() * 10) + 1,
    amount: (Math.random() * 1000 + 50).toFixed(2),
  };
}

export default function () {
  const payload = JSON.stringify(generateOrder());
  
  const res = http.post(`${BASE_URL}/api/orders`, payload, {
    headers: { 'Content-Type': 'application/json' },
  });
  
  const success = check(res, {
    'status is 201': (r) => r.status === 201,
    'response time < 2s': (r) => r.timings.duration < 2000,
  });
  
  errorRate.add(!success);
  
  // Minimal sleep to maximize concurrency
  sleep(0.1);
}

export function handleSummary(data) {
  return {
    'stress-test-results.json': JSON.stringify(data, null, 2),
  };
}

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

// Custom metrics
const errorRate = new Rate('errors');

// Test configuration
export const options = {
  stages: [
    { duration: '1m', target: 100 },   // Ramp up to 100 users
    { duration: '3m', target: 100 },   // Stay at 100 users
    { duration: '1m', target: 500 },   // Ramp up to 500 users
    { duration: '3m', target: 500 },   // Stay at 500 users
    { duration: '1m', target: 1000 },  // Ramp up to 1000 users
    { duration: '5m', target: 1000 },  // Stay at 1000 users
    { duration: '2m', target: 0 },     // Ramp down
  ],
  thresholds: {
    http_req_duration: ['p(95)<500'],  // 95% of requests should be below 500ms
    http_req_failed: ['rate<0.01'],    // Error rate should be below 1%
    errors: ['rate<0.05'],             // Custom error rate below 5%
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

// Generate random order data
function generateOrder() {
  return {
    userId: `user_${Math.floor(Math.random() * 1000)}`,
    productId: `product_${Math.floor(Math.random() * 100)}`,
    quantity: Math.floor(Math.random() * 5) + 1,
    amount: (Math.random() * 500 + 10).toFixed(2),
  };
}

export default function () {
  // Test scenario: Create order, get order, get user orders
  
  // 1. Create order
  const createPayload = JSON.stringify(generateOrder());
  const createRes = http.post(`${BASE_URL}/api/orders`, createPayload, {
    headers: { 'Content-Type': 'application/json' },
  });
  
  const createSuccess = check(createRes, {
    'create order status is 201': (r) => r.status === 201,
    'create order has id': (r) => JSON.parse(r.body).id !== undefined,
  });
  errorRate.add(!createSuccess);
  
  if (createSuccess) {
    const orderId = JSON.parse(createRes.body).id;
    
    // 2. Get order by ID
    sleep(0.5);
    const getRes = http.get(`${BASE_URL}/api/orders/${orderId}`);
    const getSuccess = check(getRes, {
      'get order status is 200': (r) => r.status === 200,
    });
    errorRate.add(!getSuccess);
    
    // 3. Get user orders
    sleep(0.5);
    const userId = JSON.parse(createRes.body).userId;
    const getUserOrdersRes = http.get(`${BASE_URL}/api/orders/user/${userId}`);
    const getUserSuccess = check(getUserOrdersRes, {
      'get user orders status is 200': (r) => r.status === 200,
    });
    errorRate.add(!getUserSuccess);
  }
  
  sleep(1);
}

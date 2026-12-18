import { defineConfig } from 'orval';

export default defineConfig({
  orders: {
    input: '../docs/api/openapi.yaml',
    output: {
      mode: 'split',
      target: 'src/api/generated/orders.ts',
      client: 'fetch',
      mock: false,
    },
  },
});

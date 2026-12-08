import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Em desenvolvimento, /api é encaminhado para o back-end: não é preciso CORS.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});

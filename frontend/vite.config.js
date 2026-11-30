import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// In development the React dev server proxies /api to the Spring Boot app on :8080.
// In production the built files are served by Spring Boot itself (same origin), so no proxy or CORS is needed.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': 'http://localhost:8080' },
  },
});

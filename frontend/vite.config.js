import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Everything under /api is forwarded to Spring Boot, so the browser only ever
// talks to one origin and no CORS setup is needed on the backend.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: process.env.BACKEND_URL || 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
});

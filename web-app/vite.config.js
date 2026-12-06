import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    host: '0.0.0.0',
    port: 3000,
    strictPort: true,
    proxy: {
      '^/api/posts/.*/comments$': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/api/comments': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/api/posts': {
        target: 'http://localhost:8083',
        changeOrigin: true,
      },
    },
  },
});

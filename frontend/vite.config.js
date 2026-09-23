import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    // `npm run dev` on :5173 forwards API calls to the running Quarkus app, so the UI
    // always calls relative URLs, exactly as it does when Quarkus serves it.
    // 127.0.0.1, not "localhost": Node resolves localhost to IPv6 ::1, but Quarkus
    // dev mode listens on IPv4 only. Other port: API_TARGET=http://127.0.0.1:8081 npm run dev
    proxy: {
      '/weather': process.env.API_TARGET ?? 'http://127.0.0.1:8080',
    },
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: './src/setupTests.js',
  },
});

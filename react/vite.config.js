import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    allowedHosts: ['.app.github.dev', 'xn--inkargo-o2a.local', 'inukargo.local'],
    proxy: {
      '/api': {
        target: process.env.KARGO_BACKEND_ADRESI || 'http://localhost:8080',
        changeOrigin: true,
        // İstek tarayıcı için aynı adresten gelir; Origin kalırsa backend CORS nedeniyle reddeder.
        configure: (proxy) => proxy.on('proxyReq', (istek) => istek.removeHeader('origin')),
      },
    },
  },
})

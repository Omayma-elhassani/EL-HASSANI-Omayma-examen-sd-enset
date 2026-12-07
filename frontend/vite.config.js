import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Toutes les requêtes /api passent par la passerelle Spring Cloud Gateway (port 8080)
const GATEWAY = process.env.GATEWAY_URL || 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': { target: GATEWAY, changeOrigin: true } }
  }
})

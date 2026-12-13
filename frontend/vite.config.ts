import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    // Encaminha /api para o backend em dev, evitando problemas de CORS.
    proxy: {
      '/api': 'http://localhost:8080',
      // Imagens salvas localmente pelo backend quando o Cloudinary não está configurado.
      '/uploads': 'http://localhost:8080',
    },
  },
})

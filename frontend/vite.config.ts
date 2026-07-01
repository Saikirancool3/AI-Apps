import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    proxy: {
      '/api/companies': 'http://localhost:8081',
      '/api/watchlist': 'http://localhost:8082',
      '/api/thesis': 'http://localhost:8083',
      '/api/paper': 'http://localhost:8084',
    },
  },
})

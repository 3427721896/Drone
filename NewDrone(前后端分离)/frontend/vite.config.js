import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 3000,
    proxy: {
      '/doLogin': 'http://localhost:8080',
      '/logout': 'http://localhost:8080',
      '/user': 'http://localhost:8080',
      '/drone': 'http://localhost:8080',
      '/api': 'http://localhost:8080'
    }
  }
})

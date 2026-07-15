import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export function createWorkspaceViteConfig(appRoot: string, appTitle: string, port: number) {
  return defineConfig({
    plugins: [vue()],
    server: {
      host: '0.0.0.0',
      port
    },
    resolve: {
      alias: {
        '@': resolve(appRoot, 'src')
      }
    },
    define: {
      __APP_TITLE__: JSON.stringify(appTitle)
    }
  })
}

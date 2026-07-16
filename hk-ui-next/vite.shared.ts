import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export function createWorkspaceViteConfig(appRoot: string, appTitle: string, port: number) {
  return defineConfig(({ mode }) => {
    const env = loadEnv(mode, process.cwd(), '')

    return {
      root: appRoot,
      base: env.VITE_APP_BASE || '/',
      plugins: [vue()],
      build: {
        outDir: resolve(appRoot, 'dist'),
        emptyOutDir: true
      },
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
    }
  })
}

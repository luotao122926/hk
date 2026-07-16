import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

function toFilePath(fileUrl: string) {
  const pathname = decodeURIComponent(new URL('.', fileUrl).pathname)
  return pathname.replace(/^\/([A-Za-z]:\/)/, '$1').replace(/\/$/, '')
}

function joinPath(root: string, path: string) {
  return `${root.replace(/\/$/, '')}/${path}`
}

export function createWorkspaceViteConfig(appRootUrl: string, appTitle: string, port: number) {
  return defineConfig(({ mode }) => {
    const env = loadEnv(mode, process.cwd(), '')
    const appRoot = toFilePath(appRootUrl)

    return {
      root: appRoot,
      base: env.VITE_APP_BASE || '/',
      plugins: [vue()],
      build: {
        outDir: joinPath(appRoot, 'dist'),
        emptyOutDir: true
      },
      server: {
        host: '0.0.0.0',
        port
      },
      resolve: {
        alias: {
          '@': joinPath(appRoot, 'src')
        }
      },
      define: {
        __APP_TITLE__: JSON.stringify(appTitle)
      }
    }
  })
}

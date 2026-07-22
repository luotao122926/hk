import {defineConfig, loadEnv} from 'vite'
import vue from '@vitejs/plugin-vue'

function toFilePath(fileUrl: string) {
    const pathname = decodeURIComponent(new URL('.', fileUrl).pathname)
    return pathname.replace(/^\/([A-Za-z]:\/)/, '$1').replace(/\/$/, '')
}

function joinPath(root: string, path: string) {
    return `${root.replace(/\/$/, '')}/${path}`
}

export function createWorkspaceViteConfig(appRootUrl: string, appTitle: string, port: number) {
    return defineConfig(({mode}) => {
        const appRoot = toFilePath(appRootUrl)
        const workspaceRoot = toFilePath(new URL('../../', appRootUrl).href)
        const env = loadEnv(mode, workspaceRoot, '')

        return {
            root: appRoot,
            envDir: workspaceRoot,
            base: env.VITE_APP_BASE || '/',
            plugins: [vue()],
            build: {
                outDir: joinPath(appRoot, 'dist'),
                emptyOutDir: true
            },
            server: {
                host: '0.0.0.0',
                port,
                proxy: env.VITE_GATEWAY_PROXY_TARGET
                    ? {
                        '/api': {
                            target: env.VITE_GATEWAY_PROXY_TARGET,
                            changeOrigin: true,
                            rewrite: path => path.replace(/^\/api/, '')
                        }
                    }
                    : undefined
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

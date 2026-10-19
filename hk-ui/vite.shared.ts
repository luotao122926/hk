import {defineConfig, loadEnv, type ProxyOptions} from 'vite'
import vue from '@vitejs/plugin-vue'

interface WorkspaceViteOptions {
    base: string
    appProxies?: Record<string, number>
    warmupClientFiles?: string[]
}

const workspaceAppProxies: Record<string, number> = {
    '^/hk/?$': 9300,
    '/hk/auth': 9301,
    '/hk/demand': 9302,
    '/hk/basic-data': 9303,
    '/hk/system': 9305,
    '/hk/workflow': 9307
}

function toFilePath(fileUrl: string) {
    const pathname = decodeURIComponent(new URL('.', fileUrl).pathname)
    return pathname.replace(/^\/([A-Za-z]:\/)/, '$1').replace(/\/$/, '')
}

function joinPath(root: string, path: string) {
    return `${root.replace(/\/$/, '')}/${path}`
}

export function createWorkspaceViteConfig(
    appRootUrl: string,
    appTitle: string,
    port: number,
    options: WorkspaceViteOptions
) {
    return defineConfig(({mode}) => {
        const appRoot = toFilePath(appRootUrl)
        const workspaceRoot = toFilePath(new URL('../../', appRootUrl).href)
        const env = loadEnv(mode, workspaceRoot, '')
        const proxy: Record<string, ProxyOptions> = Object.fromEntries(
            Object.entries({...workspaceAppProxies, ...options.appProxies})
                .filter(([, targetPort]) => targetPort !== port)
                .map(([path, targetPort]) => [
                    path,
                    {
                        target: `http://127.0.0.1:${targetPort}`,
                        changeOrigin: true,
                        ws: true
                    }
                ])
        )

        if (env.VITE_GATEWAY_PROXY_TARGET) {
            proxy['/hk/api'] = {
                target: env.VITE_GATEWAY_PROXY_TARGET,
                changeOrigin: true,
                rewrite: (path: string) => path.replace(/^\/hk\/api/, '')
            }
        }

        return {
            root: appRoot,
            envDir: workspaceRoot,
            base: options.base,
            plugins: [vue()],
            build: {
                outDir: joinPath(appRoot, 'dist'),
                emptyOutDir: true
            },
            server: {
                host: '::',
                port,
                strictPort: true,
                proxy,
                warmup: options.warmupClientFiles?.length
                    ? {clientFiles: options.warmupClientFiles}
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

export type ServiceKey = 'auth' | 'demand' | 'item' | 'job' | 'system'

export interface ServiceDefinition {
    key: ServiceKey
    title: string
    description: string
    prefix: string
    accent: string
}

const env: ImportMetaEnv = import.meta.env

export const runtimeEnv = {
    appTitle: env.VITE_APP_TITLE || 'HK Cloud Next',
    appEnv: env.VITE_APP_ENV || 'local',
    gatewayOrigin: env.VITE_GATEWAY_ORIGIN || 'http://127.0.0.1:9999',
    prefixes: {
        auth: env.VITE_AUTH_PREFIX || '/auth',
        system: env.VITE_SYSTEM_PREFIX || '/system',
        job: env.VITE_JOB_PREFIX || '/job',
        file: env.VITE_FILE_PREFIX || '/file',
        item: env.VITE_ITEM_PREFIX || '/item',
        demand: env.VITE_DEMAND_PREFIX || '/demand',
        algorithm: env.VITE_ALGORITHM_PREFIX || '/algorithm',
        monitor: env.VITE_MONITOR_PREFIX || '/monitor'
    }
}

export const services: ServiceDefinition[] = [
    {
        key: 'auth',
        title: 'Auth Service',
        description: 'Login, register, token lifecycle, tenant entry and access control.',
        prefix: runtimeEnv.prefixes.auth,
        accent: '#2563eb'
    },
    {
        key: 'demand',
        title: 'Demand Service',
        description: 'Demand intake, review flow, collaboration board and requirement lifecycle.',
        prefix: runtimeEnv.prefixes.demand,
        accent: '#0891b2'
    },
    {
        key: 'item',
        title: 'Item Service',
        description: 'Item catalog, product metadata and inventory-facing operations.',
        prefix: runtimeEnv.prefixes.item,
        accent: '#7c3aed'
    },
    {
        key: 'job',
        title: 'Job Service',
        description: 'Schedule, job execution history and operational monitoring.',
        prefix: runtimeEnv.prefixes.job,
        accent: '#ea580c'
    },
    {
        key: 'system',
        title: 'System Service',
        description: 'User, role, dictionary, notice and platform configuration management.',
        prefix: runtimeEnv.prefixes.system,
        accent: '#16a34a'
    }
]

export function getService(serviceKey: ServiceKey): ServiceDefinition {
    const service = services.find(item => item.key === serviceKey)
    if (!service) {
        throw new Error(`Unknown service key: ${serviceKey}`)
    }
    return service
}

export function resolveGatewayUrl(prefix: string) {
    return `${runtimeEnv.gatewayOrigin}${prefix}`
}

export {legacyMigrationMap} from './legacy-map'

export type ServiceKey = 'auth' | 'demand' | 'basicData' | 'system' | 'workflow'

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
    gatewayOrigin: env.VITE_GATEWAY_ORIGIN || '/hk/api',
    prefixes: {
        auth: env.VITE_AUTH_PREFIX || '/auth',
        system: env.VITE_SYSTEM_PREFIX || '/system',
        file: env.VITE_FILE_PREFIX || '/file',
        basicData: env.VITE_BASIC_DATA_PREFIX || '/basic-data',
        demand: env.VITE_DEMAND_PREFIX || '/demand',
        algorithm: env.VITE_ALGORITHM_PREFIX || '/algorithm',
        monitor: env.VITE_MONITOR_PREFIX || '/monitor',
        job: env.VITE_JOB_PREFIX || '/job',
        workflow: env.VITE_WORKFLOW_PREFIX || '/workflow',
        integration: env.VITE_INTEGRATION_PREFIX || '/integration'
    }
}

export function resolveCurrentServicePrefix() {
    const base = String(env.BASE_URL || '').toLowerCase()
    const known = Object.values(runtimeEnv.prefixes)
    return known.find(prefix => base.includes(`${prefix.replace(/^\//, '')}/`)) || runtimeEnv.prefixes.system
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
        key: 'basicData',
        title: 'Basic Data Service',
        description: 'Basic data, item catalog, product metadata and inventory-facing operations.',
        prefix: runtimeEnv.prefixes.basicData,
        accent: '#7c3aed'
    },
    {
        key: 'system',
        title: 'System Service',
        description: 'User, role, dictionary, notice and platform configuration management.',
        prefix: runtimeEnv.prefixes.system,
        accent: '#16a34a'
    },
    {
        key: 'workflow',
        title: 'Workflow Service',
        description: 'Versioned business forms, process design, approvals and workflow notifications.',
        prefix: runtimeEnv.prefixes.workflow,
        accent: '#0f766e'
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

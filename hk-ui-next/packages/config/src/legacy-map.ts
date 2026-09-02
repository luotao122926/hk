import type {ServiceKey} from './index'

export interface LegacyMigrationGroup {
    service: ServiceKey
    sourceModules: string[]
    targetApp: string
    notes: string
}

export const legacyMigrationMap: LegacyMigrationGroup[] = [
    {
        service: 'auth',
        sourceModules: [
            'src/views/login.vue',
            'src/views/register.vue',
            'src/views/lock.vue',
            'src/api/login.js'
        ],
        targetApp: 'apps/auth',
        notes: 'Move login, register, unlock and token-related UI into the auth app first.'
    },
    {
        service: 'demand',
        sourceModules: [
            'src/views/demand/**',
            'src/api/demand/**'
        ],
        targetApp: 'apps/demand',
        notes: 'Demand pages can be migrated as a standalone domain without waiting for system pages.'
    },
    {
        service: 'item',
        sourceModules: [
            'src/views/item/**',
            'src/api/item/**'
        ],
        targetApp: 'apps/basic-data',
        notes: 'Catalog and item-facing pages should share a dedicated API layer inside the item app.'
    },
    {
        service: 'job',
        sourceModules: [
            'src/views/monitor/job/**',
            'src/api/monitor/job.js',
            'src/api/monitor/jobLog.js'
        ],
        targetApp: 'apps/job',
        notes: 'Scheduler and execution log pages are the first stable candidates for the job app.'
    },
    {
        service: 'system',
        sourceModules: [
            'src/views/system/**',
            'src/api/system/**',
            'src/api/menu.js',
            'src/api/monitor/online.js',
            'src/api/system/logininfor.js',
            'src/api/system/operlog.js'
        ],
        targetApp: 'apps/system',
        notes: 'The system app should absorb users, roles, dict, config and operational admin pages.'
    }
]


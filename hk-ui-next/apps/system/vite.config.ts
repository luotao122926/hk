import {createWorkspaceViteConfig} from '../../vite.shared'

export default createWorkspaceViteConfig(import.meta.url, 'HK System', 9305, {
    base: '/hk/system/',
    warmupClientFiles: [
        './src/App.vue',
        './src/router/index.ts',
        './src/components/SystemLayout.vue',
        './src/components/PermissionSidebar.vue',
        './src/components/SystemHistoryTabs.vue'
    ]
})

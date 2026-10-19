import { createWorkspaceViteConfig } from '../../vite.shared';
export default createWorkspaceViteConfig(import.meta.url, 'HK Workflow', 9307, {
    base: '/hk/workflow/',
    warmupClientFiles: ['./src/App.vue', './src/router/index.ts', './src/components/WorkflowShell.vue']
});

import {createWorkspaceViteConfig} from '../../vite.shared'

export default createWorkspaceViteConfig(import.meta.url, 'HK Platform', 9300, {
    base: '/hk/',
    appProxies: {
        '/hk/auth': 9301,
        '/hk/demand': 9302,
        '/hk/basic-data': 9303,
        '/hk/job': 9304,
        '/hk/system': 9305
    }
})

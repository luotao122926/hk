import {createRouter, createWebHistory} from 'vue-router'
import {
    getUnlockRedirectPath,
    getUserProfile,
    hasAccessToken,
    isLocked,
    resolveAccountHome,
    resolveLoginRedirect,
    setLockRedirectPath
} from '@hk/core'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            redirect: '/login'
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('../pages/LoginPage.vue'),
            meta: {public: true}
        },
        {
            path: '/register',
            name: 'register',
            component: () => import('../pages/RegisterPage.vue'),
            meta: {public: true}
        },
        {
            path: '/lock',
            name: 'lock',
            component: () => import('../pages/LockPage.vue')
        }
    ]
})

function resolveRuntimeAccountHome(fallback: string) {
    const platformAppOrigin = import.meta.env.VITE_PLATFORM_APP_ORIGIN || '/hk'
    const systemAppOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'

    if (fallback.includes('/hk/system')) {
        return `${systemAppOrigin.replace(/\/$/, '')}/workspace`
    }
    return platformAppOrigin.replace(/\/$/, '') || '/'
}

router.beforeEach((to) => {
    const loggedIn = hasAccessToken()
    const locked = isLocked()
    const isPublic = Boolean(to.meta.public)

    if (locked && to.path !== '/lock') {
        return {path: '/lock'}
    }

    if (!loggedIn && !isPublic) {
        return {path: '/login', query: {redirect: to.fullPath}}
    }

    if (loggedIn && (to.path === '/' || to.path === '/login' || to.path === '/register')) {
        const redirect = resolveLoginRedirect(to.query.redirect)
        if (/^https?:\/\//.test(redirect) || redirect.startsWith('/hk/')) {
            window.location.href = redirect
            return false
        }
        window.location.href = resolveRuntimeAccountHome(resolveAccountHome(getUserProfile()))
        return false
    }

    if (loggedIn && to.path === '/lock') {
        setLockRedirectPath(getUnlockRedirectPath() || '/workspace')
    }

    return true
})

export default router

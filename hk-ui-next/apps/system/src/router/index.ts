import { createRouter, createWebHistory } from 'vue-router'
import { getInfo, getUserProfile, hasAccessToken, isLocked, isSystemAccount } from '@hk/core'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/workspace' },
    { path: '/workspace', name: 'workspace', component: () => import('../pages/SystemWorkspacePage.vue') },
    { path: '/profile/:activeTab?', name: 'profile', component: () => import('../pages/SystemProfilePage.vue') },
    { path: '/users', name: 'users', component: () => import('../pages/SystemUsersPage.vue') },
    { path: '/roles', name: 'roles', component: () => import('../pages/SystemRolesPage.vue') },
    { path: '/roles/:roleId/users', name: 'role-users', component: () => import('../pages/SystemRoleUsersPage.vue') },
    { path: '/depts', name: 'depts', component: () => import('../pages/SystemDeptsPage.vue') },
    { path: '/posts', name: 'posts', component: () => import('../pages/SystemPostsPage.vue') },
    { path: '/configs', name: 'configs', component: () => import('../pages/SystemConfigsPage.vue') },
    { path: '/notices', name: 'notices', component: () => import('../pages/SystemNoticesPage.vue') },
    { path: '/menus', name: 'menus', component: () => import('../pages/SystemMenusPage.vue') },
    { path: '/dicts', name: 'dicts', component: () => import('../pages/SystemDictTypesPage.vue') },
    { path: '/dicts/:dictId/data', name: 'dict-data', component: () => import('../pages/SystemDictDataPage.vue') },
    { path: '/operlogs', name: 'operlogs', component: () => import('../pages/SystemOperlogsPage.vue') },
    { path: '/logininfor', name: 'logininfor', component: () => import('../pages/SystemLogininforsPage.vue') }
  ]
})

function resolvePlatformHome() {
  const platformAppOrigin = import.meta.env.VITE_PLATFORM_APP_ORIGIN || '/hk'
  return platformAppOrigin.replace(/\/$/, '') || '/'
}

router.beforeEach(async () => {
  const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || 'http://127.0.0.1:9301'
  if (isLocked()) {
    window.location.href = `${authAppOrigin}/lock`
    return false
  }
  if (!hasAccessToken()) {
    window.location.href = `${authAppOrigin}/login?redirect=${encodeURIComponent(window.location.href)}`
    return false
  }

  let profile = getUserProfile()
  if (!profile?.user_type && !profile?.userType) {
    try {
      const response = await getInfo()
      profile = response.user
    } catch {
      window.location.href = `${authAppOrigin}/login?redirect=${encodeURIComponent(window.location.href)}`
      return false
    }
  }

  if (!isSystemAccount(profile)) {
    window.location.href = resolvePlatformHome()
    return false
  }

  return true
})

export default router

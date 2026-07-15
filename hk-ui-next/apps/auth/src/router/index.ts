import { createRouter, createWebHistory } from 'vue-router'
import {
  getUnlockRedirectPath,
  hasAccessToken,
  isLocked,
  setLockRedirectPath
} from '@hk/core'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: () => hasAccessToken() ? '/workspace' : '/login'
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../pages/LoginPage.vue'),
      meta: { public: true }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../pages/RegisterPage.vue'),
      meta: { public: true }
    },
    {
      path: '/lock',
      name: 'lock',
      component: () => import('../pages/LockPage.vue')
    },
    {
      path: '/workspace',
      name: 'workspace',
      component: () => import('../pages/WorkspacePage.vue')
    }
  ]
})

router.beforeEach((to) => {
  const loggedIn = hasAccessToken()
  const locked = isLocked()
  const isPublic = Boolean(to.meta.public)

  if (locked && to.path !== '/lock') {
    return { path: '/lock' }
  }

  if (!loggedIn && !isPublic) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (loggedIn && (to.path === '/login' || to.path === '/register')) {
    return { path: '/workspace' }
  }

  if (loggedIn && to.path === '/lock') {
    setLockRedirectPath(getUnlockRedirectPath() || '/workspace')
  }

  return true
})

export default router

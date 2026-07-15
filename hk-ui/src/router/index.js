import Vue from 'vue'
import Router from 'vue-router'
import Layout from '@/layout'
import authRoutes from './modules/auth'
import demandRoutes from './modules/demand'
import itemRoutes from './modules/item'
import jobRoutes from './modules/job'
import systemRoutes from './modules/system'
import { filterStaticRoutesByMicroApp, getMicroAppId, isMicroAppMode } from '@/micro/runtime'

Vue.use(Router)

const activeMicroAppId = getMicroAppId()

const baseConstantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect')
      }
    ]
  },
  ...authRoutes,
  {
    path: '/404',
    component: () => import('@/views/error/404'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: 'index',
    children: [
      {
        path: 'index',
        component: isMicroAppMode()
          ? () => import('@/views/micro/ServiceWorkspace')
          : () => import('@/views/micro/ServiceHub'),
        name: 'Index',
        meta: {
          title: isMicroAppMode() ? 'Service Home' : 'Service Hub',
          icon: 'dashboard',
          affix: true,
          serviceId: activeMicroAppId || undefined
        }
      }
    ]
  },
  {
    path: '/micro',
    component: Layout,
    redirect: '/micro/auth',
    hidden: isMicroAppMode(),
    meta: { title: 'Service Center', icon: 'component' },
    children: [
      {
        path: 'auth',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroAuthEntry',
        meta: { title: 'Auth Service', icon: 'lock', serviceId: 'auth' }
      },
      {
        path: 'demand',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroDemandEntry',
        meta: { title: 'Demand Service', icon: 'clipboard', serviceId: 'demand' }
      },
      {
        path: 'item',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroItemEntry',
        meta: { title: 'Item Service', icon: 'shopping', serviceId: 'item' }
      },
      {
        path: 'job',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroJobEntry',
        meta: { title: 'Job Service', icon: 'time', serviceId: 'job' }
      },
      {
        path: 'system',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroSystemEntry',
        meta: { title: 'System Service', icon: 'setting', serviceId: 'system' }
      }
    ]
  },
  ...demandRoutes,
  ...itemRoutes,
  ...jobRoutes,
  ...systemRoutes
]

export const constantRoutes = filterStaticRoutesByMicroApp(baseConstantRoutes)

export const dynamicRoutes = filterStaticRoutesByMicroApp([])

const routerPush = Router.prototype.push
const routerReplace = Router.prototype.replace

Router.prototype.push = function push(location) {
  return routerPush.call(this, location).catch(err => err)
}

Router.prototype.replace = function replace(location) {
  return routerReplace.call(this, location).catch(err => err)
}

export default new Router({
  mode: 'history',
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

import Vue from 'vue'
import Router from 'vue-router'
import Layout from '@/layout'
import authRoutes from './modules/auth'
import demandRoutes from './modules/demand'
import itemRoutes from './modules/item'
import jobRoutes from './modules/job'
import systemRoutes from './modules/system'

Vue.use(Router)

export const constantRoutes = [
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
        component: () => import('@/views/micro/ServiceHub'),
        name: 'Index',
        meta: { title: '微服务工作台', icon: 'dashboard', affix: true }
      }
    ]
  },
  {
    path: '/micro',
    component: Layout,
    redirect: '/micro/auth',
    meta: { title: '服务中心', icon: 'component' },
    children: [
      {
        path: 'auth',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroAuthEntry',
        meta: { title: '认证服务', icon: 'lock', serviceId: 'auth' }
      },
      {
        path: 'demand',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroDemandEntry',
        meta: { title: '需求服务', icon: 'clipboard', serviceId: 'demand' }
      },
      {
        path: 'item',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroItemEntry',
        meta: { title: '商品服务', icon: 'shopping', serviceId: 'item' }
      },
      {
        path: 'job',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroJobEntry',
        meta: { title: '任务服务', icon: 'time', serviceId: 'job' }
      },
      {
        path: 'system',
        component: () => import('@/views/micro/ServiceWorkspace'),
        name: 'MicroSystemEntry',
        meta: { title: '系统服务', icon: 'setting', serviceId: 'system' }
      }
    ]
  },
  ...demandRoutes,
  ...itemRoutes,
  ...jobRoutes,
  ...systemRoutes
]

export const dynamicRoutes = []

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

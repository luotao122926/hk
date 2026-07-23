import {createRouter, createWebHistory} from 'vue-router'
import {
    getCachedPermissionResource,
    getInfo,
    getUserProfile,
    hasAccessToken,
    isLocked,
    isSystemAccount,
    type PermissionResource
} from '@hk/core'
import SystemLayout from '../components/SystemLayout.vue'
import {findPermissionPage, firstPermissionPage, permissionPageLocation} from '../composables/usePermissionNavigation'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/', redirect: '/users'},
        {
            path: '/',
            component: SystemLayout,
            children: [
                {
                    path: 'profile/:activeTab?',
                    name: 'profile',
                    component: () => import('../pages/SystemProfilePage.vue'),
                    meta: {title: '个人中心', description: '维护当前账号资料、安全设置与个人偏好。'}
                },
                {
                    path: 'users',
                    name: 'users',
                    component: () => import('../pages/SystemUsersPage.vue'),
                    meta: {title: '用户管理', description: '维护系统用户、状态、角色分配与密码重置。'}
                },
                {
                    path: 'roles',
                    name: 'roles',
                    component: () => import('../pages/SystemRolesPage.vue'),
                    meta: {title: '角色管理', description: '维护角色权限、数据权限与角色用户关系。'}
                },
                {
                    path: 'roles/:roleId/users',
                    name: 'role-users',
                    component: () => import('../pages/SystemRoleUsersPage.vue'),
                    meta: {title: '分配用户', description: '查看并维护角色下已分配和可分配用户。'}
                },
                {
                    path: 'depts',
                    name: 'depts',
                    component: () => import('../pages/SystemDeptsPage.vue'),
                    meta: {title: '部门管理', description: '维护组织架构、部门状态与排序关系。'}
                },
                {
                    path: 'posts',
                    name: 'posts',
                    component: () => import('../pages/SystemPostsPage.vue'),
                    meta: {title: '岗位管理', description: '维护岗位编码、岗位名称与启停状态。'}
                },
                {
                    path: 'configs',
                    name: 'configs',
                    component: () => import('../pages/SystemConfigsPage.vue'),
                    meta: {title: '参数配置', description: '维护系统参数键值、内置状态与运行配置。'}
                },
                {
                    path: 'systems',
                    name: 'systems',
                    component: () => import('../pages/SystemModulesPage.vue'),
                    meta: {title: '系统模块管理', description: '维护系统模块、访问入口、显示顺序与菜单归属。'}
                },
                {
                    path: 'notices',
                    name: 'notices',
                    component: () => import('../pages/SystemNoticesPage.vue'),
                    meta: {title: '通知公告', description: '维护平台通知、公告发布与阅读状态。'}
                },
                {
                    path: 'menus',
                    name: 'menus',
                    component: () => import('../pages/SystemMenusPage.vue'),
                    meta: {title: '菜单管理', description: '维护系统菜单、路由、按钮权限与显示顺序。'}
                },
                {
                    path: 'pages',
                    name: 'pages',
                    component: () => import('../pages/SystemPagesPage.vue'),
                    meta: {title: '页面管理', description: '维护页面路由及其菜单、按钮和列绑定。'}
                },
                {
                    path: 'buttons',
                    name: 'buttons',
                    component: () => import('../pages/SystemBtnsPage.vue'),
                    meta: {title: '按钮管理', description: '维护页面按钮权限定义。'}
                },
                {
                    path: 'columns',
                    name: 'columns',
                    component: () => import('../pages/SystemColumnsPage.vue'),
                    meta: {title: '列管理', description: '维护页面数据列定义。'}
                },
                {
                    path: 'dicts',
                    name: 'dicts',
                    component: () => import('../pages/SystemDictTypesPage.vue'),
                    meta: {title: '字典管理', description: '维护字典类型与业务枚举配置。'}
                },
                {
                    path: 'dicts/:dictId/data',
                    name: 'dict-data',
                    component: () => import('../pages/SystemDictDataPage.vue'),
                    meta: {title: '字典数据', description: '维护字典类型下的数据项、样式与默认值。'}
                },
                {
                    path: 'operlogs',
                    name: 'operlogs',
                    component: () => import('../pages/SystemOperlogsPage.vue'),
                    meta: {title: '操作日志', description: '查询系统操作记录、请求信息与执行结果。'}
                },
                {
                    path: 'logininfor',
                    name: 'logininfor',
                    component: () => import('../pages/SystemLogininforsPage.vue'),
                    meta: {title: '登录日志', description: '查询账号登录记录、登录状态与访问来源。'}
                }
            ]
        },
        {path: '/workspace', redirect: '/users'}
    ]
})

function resolvePlatformHome() {
    const platformAppOrigin = import.meta.env.VITE_PLATFORM_APP_ORIGIN || '/hk'
    return platformAppOrigin.replace(/\/$/, '') || '/'
}

router.beforeEach(async (to) => {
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
    let resource = getCachedPermissionResource() as PermissionResource | null
    if (!profile?.user_type && !profile?.userType || !resource) {
        try {
            const response = await getInfo()
            profile = response.user
            resource = response.permissionResource || resource
        } catch {
            window.location.href = `${authAppOrigin}/login?redirect=${encodeURIComponent(window.location.href)}`
            return false
        }
    }

    if (!isSystemAccount(profile)) {
        window.location.href = resolvePlatformHome()
        return false
    }

    if (to.path === '/' || to.path === '/workspace') {
        const first = firstPermissionPage(resource)
        return first ? permissionPageLocation(first) : '/users'
    }

    if (to.path.startsWith('/profile')) return true

    const permitted = findPermissionPage(resource, to.path, typeof to.name === 'string' ? to.name : undefined)
    if (!permitted) {
        const first = firstPermissionPage(resource)
        return first ? permissionPageLocation(first) : false
    }

    const expected = permissionPageLocation(permitted)
    if (String(to.query.systemId || '') !== String(expected.query.systemId)
        || String(to.query.menuId || '') !== String(expected.query.menuId)
        || String(to.query.pageId || '') !== String(expected.query.pageId)) {
        return {path: to.path, query: {...to.query, ...expected.query}}
    }

    return true
})

export default router

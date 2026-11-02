import {createRouter, createWebHistory} from 'vue-router'
import {
    createLoginRedirect,
    getInfo,
    getUserProfile,
    hasAccessToken,
    isLocked,
    isSystemAccount,
    type UserProfile
} from '@hk/core/auth'
import {getCachedPermissionResource, type PermissionResource} from '@hk/core/permission'
import {setPermissionContext} from '@hk/core'
import SystemLayout from '../components/SystemLayout.vue'
import {getPageComponent} from '../../../shared/pageComponentRegistry'
import {getNavigationSystems} from '../../../shared/pageNavigationResources'
import {
    findPermissionPage,
    isLegacySystemInterfacePath,
    permissionPageLocation
} from '../composables/usePermissionNavigation'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            component: SystemLayout,
            children: [
                {
                    path: '',
                    name: 'system-empty',
                    component: getPageComponent('system-empty')
                },
                {
                    path: 'profile/:activeTab?',
                    name: 'profile',
                    component: getPageComponent('profile'),
                    meta: {title: '个人中心', description: '维护当前账号资料、安全设置与个人偏好。'}
                },
                {
                    path: 'users',
                    alias: '/user',
                    name: 'users',
                    component: getPageComponent('users'),
                    meta: {title: '用户管理', description: '维护系统用户、状态、角色分配与密码重置。'}
                },
                {
                    path: 'tenants',
                    alias: '/tenant',
                    name: 'tenants',
                    component: getPageComponent('tenants'),
                    meta: {title: '租户管理', description: '维护租户编码、名称、数据源绑定与启停状态。'}
                },
                {
                    path: 'roles',
                    alias: '/role',
                    name: 'roles',
                    component: getPageComponent('roles'),
                    meta: {title: '角色管理', description: '维护角色权限、数据权限与角色用户关系。'}
                },
                {
                    path: 'roles/:roleId/users',
                    name: 'role-users',
                    component: getPageComponent('role-users'),
                    meta: {title: '分配用户', description: '查看并维护角色下已分配和可分配用户。'}
                },
                {
                    path: 'depts',
                    alias: '/dept',
                    name: 'depts',
                    component: getPageComponent('depts'),
                    meta: {title: '部门管理', description: '维护组织架构、部门状态与排序关系。'}
                },
                {
                    path: 'posts',
                    alias: '/post',
                    name: 'posts',
                    component: getPageComponent('posts'),
                    meta: {title: '岗位管理', description: '维护岗位编码、岗位名称与启停状态。'}
                },
                {
                    path: 'configs',
                    alias: '/config',
                    name: 'configs',
                    component: getPageComponent('configs'),
                    meta: {title: '参数配置', description: '维护系统参数键值、内置状态与运行配置。'}
                },
                {
                    path: 'calculation-rules',
                    alias: '/calculationRule',
                    name: 'calculation-rules',
                    component: getPageComponent('calculation-rules'),
                    meta: {title: '计算规则', description: '配置输入参数、计算公式并在线验证计算结果。'}
                },
                {
                    path: 'data-source-configs',
                    alias: '/dataSourceConfig',
                    name: 'data-source-configs',
                    component: getPageComponent('data-source-configs'),
                    meta: {title: '数据源配置', description: '维护租户业务数据库连接、连接池和启停状态。'}
                },
                {
                    path: 'systems',
                    alias: '/system',
                    name: 'systems',
                    component: getPageComponent('systems'),
                    meta: {title: '系统模块管理', description: '维护系统模块、访问入口、显示顺序与菜单归属。'}
                },
                {
                    path: 'notices',
                    alias: '/notice',
                    name: 'notices',
                    component: getPageComponent('notices'),
                    meta: {title: '通知公告', description: '维护平台通知、公告发布与阅读状态。'}
                },
                {
                    path: 'menus',
                    alias: '/menu',
                    name: 'menus',
                    component: getPageComponent('menus'),
                    meta: {title: '菜单管理', description: '维护系统菜单、路由、按钮权限与显示顺序。'}
                },
                {
                    path: 'pages',
                    alias: '/page',
                    name: 'pages',
                    component: getPageComponent('pages'),
                    meta: {title: '页面管理', description: '维护页面路由及其菜单、按钮和列绑定。'}
                },
                {
                    path: 'buttons',
                    alias: '/btn',
                    name: 'buttons',
                    component: getPageComponent('buttons'),
                    meta: {title: '按钮管理', description: '维护页面按钮权限定义。'}
                },
                {
                    path: 'columns',
                    alias: '/column',
                    name: 'columns',
                    component: getPageComponent('columns'),
                    meta: {title: '列管理', description: '维护页面数据列定义。'}
                },
                {
                    path: 'dicts',
                    alias: '/dict',
                    name: 'dicts',
                    component: getPageComponent('dicts'),
                    meta: {title: '字典管理', description: '维护字典类型与业务枚举配置。'}
                },
                {
                    path: 'dict-data',
                    name: 'dict-data',
                    component: getPageComponent('dict-data'),
                    meta: {title: '字典数据', description: '维护字典类型下的数据项、样式与默认值。'}
                },
                {
                    path: 'dicts/:dictId/data',
                    name: 'dict-data-detail',
                    component: getPageComponent('dict-data'),
                    meta: {
                        title: '字典数据',
                        description: '维护字典类型下的数据项、样式与默认值。',
                        permissionPath: '/dict-data',
                        permissionRouteName: 'dict-data'
                    }
                },
                {
                    path: 'operlogs',
                    alias: '/operlog',
                    name: 'operlogs',
                    component: getPageComponent('operlogs'),
                    meta: {title: '操作日志', description: '查询系统操作记录、请求信息与执行结果。'}
                },
                {
                    path: 'loginInfo',
                    name: 'loginInfo',
                    component: getPageComponent('loginInfo'),
                    meta: {title: '登录日志', description: '查询账号登录记录、登录状态与访问来源。'}
                },
                {
                    path: 'messages',
                    alias: '/message',
                    name: 'messages',
                    component: getPageComponent('messages'),
                    meta: {title: '消息日志', description: '查询消息发送记录、重试状态与失败原因。'}
                },
                {
                    path: 'file-operation-logs',
                    name: 'file-operation-logs',
                    component: getPageComponent('file-operation-logs'),
                    meta: {title: '上传文件日志', description: '查询文件上传、下载及存储操作记录。'}
                },
                {
                    path: 'import-logs',
                    name: 'import-logs',
                    component: getPageComponent('import-logs'),
                    meta: {title: '导入日志', description: '查询数据导入记录、处理数量与错误明细。'}
                },
                {
                    path: 'job/tasks',
                    name: 'jobs',
                    component: getPageComponent('jobs'),
                    meta: {title: '定时任务', description: '维护定时任务及其调度策略。'}
                },
                {
                    path: 'job/executors',
                    name: 'executors',
                    component: getPageComponent('executors'),
                    meta: {title: '执行器管理', description: '维护任务执行器注册信息。'}
                },
                {
                    path: 'job/logs',
                    name: 'logs',
                    component: getPageComponent('logs'),
                    meta: {title: '运行日志', description: '查询任务调度与执行日志。'}
                },
                // 工作流页面由系统宿主统一承载，组件来源于共享页面注册表。
                // 权限导航返回的是页面 path；若只在独立 workflow 应用中注册，
                // 系统平台中的 permissionPageLocation 将无法匹配路由而显示空白。
                {
                    path: 'workflow/business-types',
                    name: 'workflow-business-types',
                    component: getPageComponent('workflow/business-types'),
                    meta: {title: '流程定义', description: '维护工作流业务类型与版本绑定。'}
                },
                {
                    path: 'workflow/processes',
                    name: 'workflow-processes',
                    component: getPageComponent('workflow/processes'),
                    meta: {title: '流程设计', description: '维护工作流节点、审批规则与版本。'}
                },
                {
                    path: 'workflow/start',
                    name: 'workflow-start',
                    component: getPageComponent('workflow/start'),
                    meta: {title: '发起流程', description: '选择可用业务流程并发起申请。'}
                },
                {
                    path: 'workflow/applications',
                    name: 'workflow-applications',
                    component: getPageComponent('workflow/applications'),
                    meta: {title: '我的申请', description: '查看当前账号发起的流程申请。'}
                },
                {
                    path: 'workflow/applications/:applicationId',
                    name: 'workflow-application-detail',
                    component: getPageComponent('workflow/application-detail'),
                    meta: {
                        title: '申请详情',
                        description: '查看工作流申请表单、当前任务与审批时间线。',
                        permissionPath: '/workflow/applications',
                        permissionRouteName: 'workflow-applications'
                    }
                },
                {
                    path: 'workflow/tasks',
                    name: 'workflow-tasks',
                    component: getPageComponent('workflow/tasks'),
                    meta: {title: '任务中心', description: '查看工作流待办与已办任务。'}
                },
                {
                    path: 'workflow/outbox',
                    name: 'workflow-outbox',
                    component: getPageComponent('workflow/outbox'),
                    meta: {title: '事件投递', description: '查看工作流事件投递与重试状态。'}
                },
                {
                    path: 'interfaces',
                    alias: ['/swagger', '/system-interface'],
                    name: 'interfaces',
                    component: getPageComponent('interfaces'),
                    meta: {title: '系统接口', description: '维护第三方系统接口的访问方向、请求参数与分批配置。'}
                }
            ]
        },
        {path: '/workspace', redirect: '/'}
    ]
})

function resolvePlatformHome() {
    const platformAppOrigin = import.meta.env.VITE_PLATFORM_APP_ORIGIN || '/hk'
    return platformAppOrigin.replace(/\/$/, '') || '/'
}

interface RouterSessionInfo {
    user: UserProfile
    permissionResource?: PermissionResource
}

let sessionInfoPromise: Promise<RouterSessionInfo> | null = null
let backgroundRefreshScheduled = false

function requestSessionInfo() {
    if (!sessionInfoPromise) {
        sessionInfoPromise = getInfo().finally(() => {
            sessionInfoPromise = null
        })
    }
    return sessionInfoPromise
}

function refreshSessionInfoInBackground() {
    if (backgroundRefreshScheduled) {
        return
    }
    backgroundRefreshScheduled = true
    window.requestAnimationFrame(() => {
        void requestSessionInfo()
            .catch(() => undefined)
            .finally(() => {
                backgroundRefreshScheduled = false
            })
    })
}

function loadSessionInfo() {
    const user = getUserProfile()
    const permissionResource = getCachedPermissionResource()
    if (user && permissionResource) {
        return Promise.resolve({user, permissionResource})
    }
    const stalePermissionResource = getCachedPermissionResource({allowExpired: true})
    if (user && stalePermissionResource) {
        refreshSessionInfoInBackground()
        return Promise.resolve({user, permissionResource: stalePermissionResource})
    }
    return requestSessionInfo()
}

function redirectTo(target: string) {
    const targetUrl = new URL(target, window.location.origin)
    if (targetUrl.href !== window.location.href) {
        window.location.replace(targetUrl.href)
    }
}

function firstRenderablePermissionPage(resource: PermissionResource | null) {
    const flattenMenus = (menus: PermissionResource['systems'][number]['menus']): PermissionResource['systems'][number]['menus'] =>
        menus.flatMap((menu) => [menu, ...(menu.children ? flattenMenus(menu.children) : [])])
    const flattenPages = (pages: NonNullable<PermissionResource['systems'][number]['menus'][number]['pages']>): NonNullable<PermissionResource['systems'][number]['menus'][number]['pages']> =>
        pages.flatMap((page) => [page, ...(page.children ? flattenPages(page.children) : [])])
    for (const system of getNavigationSystems(resource?.systems)) {
        const menus = flattenMenus(system.menus)
        for (const menu of menus) {
            const pages = flattenPages(menu.pages)
            for (const page of pages) {
                const item = {system, menu, page}
                const location = permissionPageLocation(item)
                if (router.resolve(location).matched.some((record) => record.components)) {
                    return item
                }
            }
        }
    }
    return null
}

router.beforeEach(async (to) => {
    if (isLegacySystemInterfacePath(to.path)) {
        return {path: '/interfaces', query: to.query}
    }

    const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth'
    if (isLocked()) {
        redirectTo(`${authAppOrigin}/lock`)
        return false
    }
    if (!hasAccessToken()) {
        const redirect = createLoginRedirect('system', to.fullPath)
        redirectTo(`${authAppOrigin}/login?redirect=${encodeURIComponent(redirect)}`)
        return false
    }

    let profile
    let resource: PermissionResource | null
    try {
        const response = await loadSessionInfo()
        profile = response.user
        resource = response.permissionResource || null
    } catch {
        if (!hasAccessToken()) {
            const redirect = createLoginRedirect('system', to.fullPath)
            redirectTo(`${authAppOrigin}/login?redirect=${encodeURIComponent(redirect)}`)
        }
        return false
    }

    if (!isSystemAccount(profile)) {
        redirectTo(resolvePlatformHome())
        return false
    }

    if (to.path === '/' || to.path === '/workspace') {
        return true
    }

    if (to.path.startsWith('/profile')) {
        return true
    }

    const routeName = typeof to.name === 'string' ? to.name : undefined
    let permitted = findPermissionPage(resource, to.path, routeName)
    if (!permitted && (to.meta.permissionPath || to.meta.permissionRouteName)) {
        const permissionRouteName = typeof to.meta.permissionRouteName === 'string'
            ? to.meta.permissionRouteName
            : routeName
        const permissionPath = typeof to.meta.permissionPath === 'string'
            ? to.meta.permissionPath
            : to.path
        permitted = findPermissionPage(resource, permissionPath, permissionRouteName)
    }
    if (!permitted) {
        const first = firstRenderablePermissionPage(resource)
        if (first) {
            const target = permissionPageLocation(first)
            if (target.path !== to.path) {
                return target
            }
        }
        return to.path === '/users' ? true : '/users'
    }

    setPermissionContext({
        systemId: permitted.system.systemId,
        menuId: permitted.menu.menuId,
        pageId: permitted.page.pageId
    })

    // 兼容旧书签：首次访问带资源 ID 的地址时立即规范化，地址栏不再暴露权限 ID。
    if ('systemId' in to.query || 'menuId' in to.query || 'pageId' in to.query) {
        const query = {...to.query}
        delete query.systemId
        delete query.menuId
        delete query.pageId
        return {path: to.path, query}
    }

    return true
})

export default router

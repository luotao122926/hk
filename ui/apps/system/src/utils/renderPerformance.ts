import type {App, ComponentPublicInstance} from 'vue'
import type {Router} from 'vue-router'

const COMPONENT_WARN_MS = 16
const ROUTE_WARN_MS = 100
const LONG_TASK_WARN_MS = 50
const PERFORMANCE_LOG_KEY = 'hk-render-performance'

type TimedComponent = ComponentPublicInstance & {
    $options: {
        name?: string
        __name?: string
    }
}

function isPerformanceLoggingEnabled() {
    return localStorage.getItem(PERFORMANCE_LOG_KEY) !== 'false'
}

function componentName(component: TimedComponent) {
    return component.$options.name || component.$options.__name || 'AnonymousComponent'
}

function logDuration(type: string, name: string, duration: number, warnAt: number) {
    const message = `[HK性能][${type}] ${name}: ${duration.toFixed(2)}ms`
    if (duration >= warnAt) {
        console.warn(message)
    } else {
        console.info(message)
    }
}

function observeLongTasks() {
    if (!('PerformanceObserver' in window)
        || !PerformanceObserver.supportedEntryTypes.includes('longtask')) {
        return
    }
    const observer = new PerformanceObserver((list) => {
        list.getEntries().forEach((entry) => {
            logDuration('长任务', '主线程阻塞', entry.duration, LONG_TASK_WARN_MS)
        })
    })
    observer.observe({entryTypes: ['longtask']})
}

function logStartupResources(mainReadyAt: number) {
    const navigation = performance.getEntriesByType('navigation')[0] as PerformanceNavigationTiming | undefined
    const navigationStartedAt = navigation?.startTime || 0
    logDuration('入口加载', '导航开始到 main.ts 执行', mainReadyAt - navigationStartedAt, ROUTE_WARN_MS)

    const resources = (performance.getEntriesByType('resource') as PerformanceResourceTiming[])
        .filter(entry => entry.responseEnd <= mainReadyAt)
        .sort((left, right) => right.duration - left.duration)
        .slice(0, 8)
        .map(entry => ({
            资源: new URL(entry.name, window.location.href).pathname,
            总耗时: `${entry.duration.toFixed(2)}ms`,
            排队: `${Math.max(0, entry.fetchStart - entry.startTime).toFixed(2)}ms`,
            DNS: `${Math.max(0, entry.domainLookupEnd - entry.domainLookupStart).toFixed(2)}ms`,
            连接: `${Math.max(0, entry.connectEnd - entry.connectStart).toFixed(2)}ms`,
            首字节: `${Math.max(0, entry.responseStart - entry.requestStart).toFixed(2)}ms`,
            下载: `${Math.max(0, entry.responseEnd - entry.responseStart).toFixed(2)}ms`,
            传输大小: `${entry.transferSize}B`
        }))

    if (resources.length > 0) {
        console.info('[HK性能][入口资源] main.ts 执行前耗时最高的并行资源（总耗时不可相加）：')
        console.table(resources)
    }
}

export function installRenderPerformance(app: App, router: Router) {
    if (!isPerformanceLoggingEnabled()) {
        return
    }

    const appStartedAt = performance.now()
    const mountStarts = new WeakMap<object, number>()
    const updateStarts = new WeakMap<object, number>()
    const navigationStarts = new Map<string, number>()
    let firstRouteRendered = false

    logStartupResources(appStartedAt)
    app.config.performance = true
    app.mixin({
        beforeCreate() {
            mountStarts.set(this, performance.now())
        },
        mounted() {
            const startedAt = mountStarts.get(this)
            if (startedAt === undefined) {
                return
            }
            const duration = performance.now() - startedAt
            if (duration >= COMPONENT_WARN_MS) {
                logDuration('组件挂载', componentName(this as TimedComponent), duration, COMPONENT_WARN_MS)
            }
            mountStarts.delete(this)
        },
        beforeUpdate() {
            updateStarts.set(this, performance.now())
        },
        updated() {
            const startedAt = updateStarts.get(this)
            if (startedAt === undefined) {
                return
            }
            const duration = performance.now() - startedAt
            if (duration >= COMPONENT_WARN_MS) {
                logDuration('组件更新', componentName(this as TimedComponent), duration, COMPONENT_WARN_MS)
            }
            updateStarts.delete(this)
        }
    })

    router.beforeEach((to) => {
        navigationStarts.set(to.fullPath, performance.now())
        return true
    })
    router.afterEach((to) => {
        const startedAt = navigationStarts.get(to.fullPath) ?? appStartedAt
        navigationStarts.delete(to.fullPath)
        requestAnimationFrame(() => {
            requestAnimationFrame(() => {
                logDuration('路由渲染', to.fullPath, performance.now() - startedAt, ROUTE_WARN_MS)
                if (!firstRouteRendered) {
                    firstRouteRendered = true
                    logDuration('首屏', '应用启动到首屏完成', performance.now() - appStartedAt, ROUTE_WARN_MS)
                }
            })
        })
    })

    observeLongTasks()
    console.info('[HK性能] 渲染诊断已启用；执行 localStorage.setItem("hk-render-performance", "false") 后刷新可关闭。')
}

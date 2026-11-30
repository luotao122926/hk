import {computed, onBeforeUnmount, reactive, shallowRef} from 'vue'
import {
    listResourceCalendarInstances, listResourcePools, listResources, showError,
    type ResourceCalendarInstanceRow
} from 'core'
import type {ResourceCalendarPoolNode, ResourceCalendarTarget} from './resourceCalendarViewTypes'

function dateKey(year: number, month: number, day: number) {
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
}

/** 资源池分页、资源展开与单月日历查询共用的页面状态。 */
export function useResourceCalendarView() {
    const today = new Date()
    const filters = reactive({poolCode: '', poolName: '', pageNum: 1, pageSize: 10})
    const monthFilter = reactive<{year: number | null; month: number | null}>({
        year: today.getFullYear(), month: today.getMonth() + 1
    })
    const displayed = reactive({year: today.getFullYear(), month: today.getMonth() + 1})
    const nodes = shallowRef<ResourceCalendarPoolNode[]>([])
    const total = shallowRef(0)
    const poolsLoading = shallowRef(false)
    const monthLoading = shallowRef(false)
    const monthFailed = shallowRef(false)
    const poolFailed = shallowRef(false)
    const selected = shallowRef<ResourceCalendarTarget | null>(null)
    const selectedDate = shallowRef(dateKey(today.getFullYear(), today.getMonth() + 1, today.getDate()))
    const rows = shallowRef<ResourceCalendarInstanceRow[]>([])
    let poolRevision = 0
    let monthRevision = 0
    const resourcePages = new Map<number, number>()
    const resourceRequests = new Set<number>()
    const selectedKey = computed(() => selected.value ? `${selected.value.objectType}:${selected.value.objectId}` : '')
    const activeRow = computed(() => rows.value.find(row => row.calDate?.slice(0, 10) === selectedDate.value))
    const calendarQuery = computed<Record<string, unknown>>(() => ({
        ...(selected.value ? {objectType: selected.value.objectType, objectId: selected.value.objectId,
            objectCode: selected.value.objectCode} : {}),
        calDateStart: dateKey(displayed.year, displayed.month, 1),
        calDateEnd: dateKey(displayed.year, displayed.month, new Date(displayed.year, displayed.month, 0).getDate())
    }))

    function updateNode(poolId: number, patch: Partial<ResourceCalendarPoolNode>) {
        nodes.value = nodes.value.map(node => node.pool.id === poolId ? {...node, ...patch} : node)
    }

    async function loadMonth() {
        const revision = ++monthRevision
        rows.value = []
        monthFailed.value = false
        if (!selected.value) {
            monthLoading.value = false
            return
        }
        monthLoading.value = true
        try {
            const response = await listResourceCalendarInstances({...calendarQuery.value, pageNum: 1, pageSize: 31})
            if (revision === monthRevision) {
                rows.value = response.rows || []
            }
        } catch (error) {
            if (revision === monthRevision) {
                monthFailed.value = true
                void showError(error instanceof Error ? error.message : '加载资源日历失败')
            }
        } finally {
            if (revision === monthRevision) {
                monthLoading.value = false
            }
        }
    }

    async function selectTarget(target: ResourceCalendarTarget) {
        if (selectedKey.value === `${target.objectType}:${target.objectId}`) {
            return
        }
        selected.value = target
        await loadMonth()
    }

    async function loadResources(poolId: number) {
        const node = nodes.value.find(item => item.pool.id === poolId)
        if (!node || !node.hasMore || resourceRequests.has(poolId)) {
            return
        }
        const revision = poolRevision
        const pageNum = (resourcePages.get(poolId) || 0) + 1
        resourceRequests.add(poolId)
        updateNode(poolId, {loading: true, failed: false})
        try {
            const response = await listResources({poolId, pageNum, pageSize: 10})
            if (revision !== poolRevision) {
                return
            }
            const current = nodes.value.find(item => item.pool.id === poolId)
            if (!current) {
                return
            }
            const resources = [...new Map([...current.resources, ...(response.rows || [])]
                .map(resource => [resource.id, resource])).values()]
            resourcePages.set(poolId, pageNum)
            updateNode(poolId, {resources, hasMore: pageNum * 10 < response.total})
        } catch (error) {
            if (revision === poolRevision) {
                updateNode(poolId, {failed: true})
                void showError(error instanceof Error ? error.message : '加载资源失败')
            }
        } finally {
            if (revision === poolRevision) {
                resourceRequests.delete(poolId)
                updateNode(poolId, {loading: false})
            }
        }
    }

    async function loadPools() {
        const revision = ++poolRevision
        ++monthRevision
        selected.value = null
        rows.value = []
        nodes.value = []
        monthLoading.value = false
        monthFailed.value = false
        resourcePages.clear()
        resourceRequests.clear()
        poolsLoading.value = true
        poolFailed.value = false
        try {
            const response = await listResourcePools(filters)
            if (revision !== poolRevision) {
                return
            }
            total.value = response.total || 0
            nodes.value = (response.rows || []).map(pool => ({
                pool, resources: pool.resourceList || [], expanded: true, loading: false,
                hasMore: !Array.isArray(pool.resourceList), failed: false
            }))
            const first = nodes.value[0]?.pool
            const monthRequest = first?.id != null ? selectTarget({
                objectType: 'RESOURCE_POOL', objectId: first.id, objectCode: first.poolCode, objectName: first.poolName
            }) : Promise.resolve()
            await Promise.all([monthRequest, ...nodes.value.flatMap(node => node.pool.id == null || !node.hasMore
                ? [] : [loadResources(node.pool.id)])])
        } catch (error) {
            if (revision === poolRevision) {
                poolFailed.value = true
                total.value = 0
                void showError(error instanceof Error ? error.message : '加载资源池失败')
            }
        } finally {
            if (revision === poolRevision) {
                poolsLoading.value = false
            }
        }
    }

    async function searchPools() {
        filters.pageNum = 1
        await loadPools()
    }

    async function resetPools() {
        filters.poolCode = ''
        filters.poolName = ''
        await searchPools()
    }

    function togglePool(poolId: number) {
        const node = nodes.value.find(item => item.pool.id === poolId)
        if (node) {
            updateNode(poolId, {expanded: !node.expanded})
        }
    }

    async function searchMonth() {
        const now = new Date()
        if (monthFilter.year !== null && (!Number.isInteger(monthFilter.year) || monthFilter.year < 1000 || monthFilter.year > 9999)) {
            void showError('请输入四位有效年份')
            return
        }
        displayed.year = monthFilter.year ?? now.getFullYear()
        displayed.month = monthFilter.month ?? now.getMonth() + 1
        monthFilter.year = displayed.year
        monthFilter.month = displayed.month
        selectedDate.value = dateKey(displayed.year, displayed.month,
            displayed.year === now.getFullYear() && displayed.month === now.getMonth() + 1 ? now.getDate() : 1)
        await loadMonth()
    }

    async function moveMonth(offset: number) {
        const next = new Date(displayed.year, displayed.month - 1 + offset, 1)
        monthFilter.year = next.getFullYear()
        monthFilter.month = next.getMonth() + 1
        await searchMonth()
    }

    async function currentMonth() {
        monthFilter.year = null
        monthFilter.month = null
        await searchMonth()
    }

    onBeforeUnmount(() => {
        ++poolRevision
        ++monthRevision
    })

    return {
        filters, monthFilter, displayed, nodes, total, poolsLoading, monthLoading, monthFailed, poolFailed,
        selected, selectedKey, selectedDate, activeRow, rows, calendarQuery,
        loadMonth, loadPools, searchPools, resetPools, loadResources, selectTarget, togglePool,
        searchMonth, moveMonth, currentMonth
    }
}

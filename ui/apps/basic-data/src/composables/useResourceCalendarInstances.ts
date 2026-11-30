import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyResourceCalendarInstance, deleteResourceCalendarInstance, getResourceCalendarInstance, listResourceCalendarInstances, saveResourceCalendarInstance,
    refreshAllResourceCalendarInstances, type ResourceCalendarInstanceRow, showError, showWarn, showNotice
} from 'core'

export function useResourceCalendarInstances(reload?: () => Promise<void>) {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const refreshing = shallowRef(false)
    const detailLoading = shallowRef(false)
    const dialogError = shallowRef('')
    const rows = ref<ResourceCalendarInstanceRow[]>([])
    const total = shallowRef(0)
    const query = reactive<Record<string, unknown> & {pageNum: number; pageSize: number}>({pageNum: 1, pageSize: 10})
    const formOpen = shallowRef(false)
    const formModel = ref(createEmptyResourceCalendarInstance())
    const formTitle = shallowRef('新增资源日历实例')
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        try {
            const response = await listResourceCalendarInstances(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            void showError(error instanceof Error ? error.message : '加载资源日历实例失败')
        } finally {
            loading.value = false
        }
    }

    function openCreate(initial: Partial<ResourceCalendarInstanceRow> = {}) {
        formModel.value = {...createEmptyResourceCalendarInstance(), ...initial}
        formTitle.value = '新增资源日历实例'
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEdit(id?: number) {
        if (!id) {
            return
        }
        formModel.value = {...createEmptyResourceCalendarInstance(), id}
        formTitle.value = '编辑资源日历实例'
        dialogError.value = ''
        detailLoading.value = true
        formOpen.value = true
        try {
            const response = await getResourceCalendarInstance(id)
            if (!response.data) {
                throw new Error('数据不存在或无权查看')
            }
            formModel.value = response.data
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '加载详情失败'
        } finally {
            detailLoading.value = false
        }
    }

    async function submitForm(payload: ResourceCalendarInstanceRow) {
        if (saving.value || detailLoading.value) {
            return
        }
        dialogError.value = ''
        saving.value = true
        try {
            if (!payload.calDate) {
                throw new Error('日期不能为空')
            }
            if (!payload.objectId || !payload.objectCode) {
                throw new Error('请选择对象')
            }
            if (payload.remark && payload.remark.length > 500) {
                throw new Error('备注不能超过500个字符')
            }
            await saveResourceCalendarInstance(payload)
            formOpen.value = false
            await (reload ? reload() : fetchRows())
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存资源日历实例失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return false
        }
        try {
            await deleteResourceCalendarInstance(id)
            await (reload ? reload() : fetchRows())
            return true
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除资源日历实例失败')
            return false
        }
    }

    async function refreshAll() {
        if (refreshing.value) {
            return
        }
        refreshing.value = true
        try {
            if (!await showNotice('确认按当前计划周期重新生成全部资源池日历吗？已有可用时间将按异常日历重新计算。')) {
                return
            }
            const response = await refreshAllResourceCalendarInstances()
            if (response.data) {
                await (reload ? reload() : fetchRows())
            }
            void showWarn(response.msg, {title: response.data ? '刷新完成' : '已排队'})
        } catch (error) {
            void showError(error instanceof Error ? error.message : '全量刷新失败')
        } finally {
            refreshing.value = false
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => Reflect.deleteProperty(query, key))
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, refreshing, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery, refreshAll
    }
}

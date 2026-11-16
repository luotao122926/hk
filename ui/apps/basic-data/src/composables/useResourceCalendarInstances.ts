import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEmptyResourceCalendarInstance, deleteResourceCalendarInstance, getResourceCalendarInstance, listResourceCalendarInstances, saveResourceCalendarInstance,
    type ResourceCalendarInstanceRow, showError
} from 'core'

export function useResourceCalendarInstances() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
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

    function openCreate() {
        formModel.value = createEmptyResourceCalendarInstance()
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
            if (!payload.calDate) throw new Error('日期不能为空')
            if (!payload.objectId || !payload.objectCode) throw new Error('请选择对象')
            if (payload.remark && payload.remark.length > 500) throw new Error('备注不能超过500个字符')
            await saveResourceCalendarInstance(payload)
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存资源日历实例失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id?: number) {
        if (!id) {
            return
        }
        try {
            await deleteResourceCalendarInstance(id)
            await fetchRows()
        } catch (error) {
            void showError(error instanceof Error ? error.message : '删除资源日历实例失败')
        }
    }

    async function resetQuery() {
        Object.keys(query).forEach(key => Reflect.deleteProperty(query, key))
        Object.assign(query, {pageNum: 1, pageSize: 10})
        await fetchRows()
    }

    return {
        loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
        fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
    }
}

import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createWarehouse,
    deleteWarehouse,
    getWarehouse,
    listWarehouses,
    updateWarehouse,
    type WarehouseQuery,
    type WarehouseRow
} from '@hk/core'

function createEmptyWarehouse(): WarehouseRow {
    return {
        warehouseCode: '', warehouseName: '', orgId: undefined, orgCode: '', orgName: '',
        warehouseAddress: '', status: '0', remark: ''
    }
}

export function useWarehouses() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<WarehouseRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增仓库')
    const formModel = ref<WarehouseRow>(createEmptyWarehouse())
    const query = reactive<WarehouseQuery>({
        pageNum: 1, pageSize: 10, warehouseCode: '', warehouseName: '', orgName: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchWarehouses() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listWarehouses(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取仓库列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增仓库'
        formModel.value = createEmptyWarehouse()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑仓库'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getWarehouse(id)
            formModel.value = {...createEmptyWarehouse(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取仓库详情失败'
        }
    }

    async function submitForm(payload: WarehouseRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.warehouseCode.trim()) {
              throw new Error('请输入仓库代码')
            }
            if (!payload.warehouseName.trim()) {
              throw new Error('请输入仓库名称')
            }
            if (payload.orgId === undefined || payload.orgId === null) {
              throw new Error('请选择所属组织')
            }
            if (payload.id) {
              await updateWarehouse(payload)
            }
            else {
              await createWarehouse(payload)
            }
            formOpen.value = false
            await fetchWarehouses()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存仓库失败'
        } finally {
            saving.value = false
        }
    }

    async function removeWarehouse(id: string | number) {
        listError.value = ''
        try {
            await deleteWarehouse(id)
            await fetchWarehouses()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除仓库失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, warehouseCode: '', warehouseName: '', orgName: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchWarehouses, openCreateForm, openEditForm, submitForm, removeWarehouse, closeForm, resetFilters
    }
}

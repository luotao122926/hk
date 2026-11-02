import {computed, reactive, ref, shallowRef} from 'vue'
import {createItem, deleteItem, getItem, type ItemQuery, type ItemRow, listItems, updateItem} from '@hk/core'

function createEmptyItem(): ItemRow {
    return {
        materialCode: '', materialName: '', productGroupId: undefined, productGroupCode: '', productGroupName: '',
        manufacturingEnabled: '0', purchasingEnabled: '0', materialCategory: 'FINISHED', unit: '', grade: 0,
        packagingType: '', manufacturingCycle: 0, purchasingCycle: 0, keyMaterial: '0',
        customSpecEnabled: '0', status: '0', remark: ''
    }
}

export function useItems() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ItemRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增物料')
    const formModel = ref<ItemRow>(createEmptyItem())
    const query = reactive<ItemQuery>({
        pageNum: 1, pageSize: 10, materialCode: '', materialName: '', productGroupName: '',
        materialCategory: '', keyMaterial: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchItems() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listItems(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取物料主数据失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增物料'
        formModel.value = createEmptyItem()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑物料'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getItem(id)
            formModel.value = {...createEmptyItem(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取物料详情失败'
        }
    }

    async function submitForm(payload: ItemRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.materialCode.trim()) {
                throw new Error('请输入物料代码')
            }
            if (!payload.materialName.trim()) {
                throw new Error('请输入物料名称')
            }
            if (payload.productGroupId === undefined || payload.productGroupId === null) {
                throw new Error('请选择产品组')
            }
            if (!payload.unit.trim()) {
                throw new Error('请输入计量单位')
            }
            if (!payload.packagingType.trim()) {
                throw new Error('请输入包装类型')
            }
            if (payload.grade < 0 || payload.manufacturingCycle < 0 || payload.purchasingCycle < 0) {
                throw new Error('等级和周期不能小于0')
            }
            if (payload.id) {
                await updateItem(payload)
            } else {
                await createItem(payload)
            }
            formOpen.value = false
            await fetchItems()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料失败'
        } finally {
            saving.value = false
        }
    }

    async function removeItem(id: string | number) {
        listError.value = ''
        try {
            await deleteItem(id)
            await fetchItems()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除物料失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, materialCode: '', materialName: '', productGroupName: '',
            materialCategory: '', keyMaterial: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchItems, openCreateForm, openEditForm, submitForm, removeItem, closeForm, resetFilters
    }
}

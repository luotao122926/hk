import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createItemFamily,
    deleteItemFamily,
    getItemFamily,
    listItemFamilies,
    type ItemFamilyQuery,
    type ItemFamilyRow,
    updateItemFamily
} from 'core'

function createEmptyItemFamily(): ItemFamilyRow {
    return {
        itemFamilyCode: '', itemFamilyName: '', aggLevel: 1, status: '0', remark: ''
    }
}

export function useItemFamilies() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ItemFamilyRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增物料组')
    const formModel = ref<ItemFamilyRow>(createEmptyItemFamily())
    const query = reactive<ItemFamilyQuery>({
        pageNum: 1,
        pageSize: 10,
        itemFamilyCode: '',
        itemFamilyName: '',
        aggLevel: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchItemFamilies() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listItemFamilies(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取物料组列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增物料组'
        formModel.value = createEmptyItemFamily()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑物料组'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getItemFamily(id)
            formModel.value = {...createEmptyItemFamily(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取物料组详情失败'
        }
    }

    async function submitForm(payload: ItemFamilyRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.itemFamilyCode.trim()) {
                throw new Error('请输入物料组编码')
            }
            if (!payload.itemFamilyName.trim()) {
                throw new Error('请输入物料组名称')
            }
            if (payload.itemFamilyCode.length > 20) {
                throw new Error('物料组编码不能超过20个字符')
            }
            if (payload.itemFamilyName.length > 50) {
                throw new Error('物料组名称不能超过50个字符')
            }
            if (!Number.isInteger(payload.aggLevel) || payload.aggLevel < 1 || payload.aggLevel > 99) {
                throw new Error('聚合层级必须为1至99的整数')
            }
            if (payload.id) {
                await updateItemFamily(payload)
            } else {
                await createItemFamily(payload)
            }
            formOpen.value = false
            await fetchItemFamilies()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存物料组失败'
        } finally {
            saving.value = false
        }
    }

    async function removeItemFamily(id: string | number) {
        listError.value = ''
        try {
            await deleteItemFamily(id)
            await fetchItemFamilies()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除物料组失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1,
            pageSize: 10,
            itemFamilyCode: '',
            itemFamilyName: '',
            aggLevel: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchItemFamilies, openCreateForm, openEditForm, submitForm, removeItemFamily, closeForm, resetFilters
    }
}

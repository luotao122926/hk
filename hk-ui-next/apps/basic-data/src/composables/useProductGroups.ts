import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createProductGroup,
    deleteProductGroup,
    getProductGroup,
    listProductGroups,
    type ProductGroupQuery,
    type ProductGroupRow,
    updateProductGroup
} from '@hk/core'

function createEmptyProductGroup(): ProductGroupRow {
    return {
        productGroupCode: '', productGroupName: '', customSpecEnabled: '0', status: '0', remark: ''
    }
}

export function useProductGroups() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ProductGroupRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增产品组')
    const formModel = ref<ProductGroupRow>(createEmptyProductGroup())
    const query = reactive<ProductGroupQuery>({
        pageNum: 1,
        pageSize: 10,
        productGroupCode: '',
        productGroupName: '',
        customSpecEnabled: '',
        status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchProductGroups() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listProductGroups(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取产品组列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增产品组'
        formModel.value = createEmptyProductGroup()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑产品组'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getProductGroup(id)
            formModel.value = {...createEmptyProductGroup(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取产品组详情失败'
        }
    }

    async function submitForm(payload: ProductGroupRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.productGroupCode.trim()) {
              throw new Error('请输入产品组代码')
            }
            if (!payload.productGroupName.trim()) {
              throw new Error('请输入产品组名称')
            }
            if (payload.id) {
              await updateProductGroup(payload)
            }
            else {
              await createProductGroup(payload)
            }
            formOpen.value = false
            await fetchProductGroups()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存产品组失败'
        } finally {
            saving.value = false
        }
    }

    async function removeProductGroup(id: string | number) {
        listError.value = ''
        try {
            await deleteProductGroup(id)
            await fetchProductGroups()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除产品组失败'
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
            productGroupCode: '',
            productGroupName: '',
            customSpecEnabled: '',
            status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchProductGroups, openCreateForm, openEditForm, submitForm, removeProductGroup, closeForm, resetFilters
    }
}

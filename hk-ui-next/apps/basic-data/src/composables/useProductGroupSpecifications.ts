import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createProductGroupSpecification,
    deleteProductGroupSpecification,
    getProductGroupSpecification,
    listProductGroupSpecifications,
    type ProductGroupSpecificationQuery,
    type ProductGroupSpecificationRow,
    updateProductGroupSpecification
} from '@hk/core'

function createEmptyModel(): ProductGroupSpecificationRow {
    return {
        productGroupId: undefined, productGroupCode: '', productGroupName: '', specification: '',
        specificationData: '', status: '0', remark: ''
    }
}

export function useProductGroupSpecifications() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ProductGroupSpecificationRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增产品组规格')
    const formModel = ref<ProductGroupSpecificationRow>(createEmptyModel())
    const query = reactive<ProductGroupSpecificationQuery>({
        pageNum: 1, pageSize: 10, productGroupCode: '', productGroupName: '', specification: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchRows() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listProductGroupSpecifications(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取产品组规格失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增产品组规格'
        formModel.value = createEmptyModel()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑产品组规格'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getProductGroupSpecification(id)
            formModel.value = {...createEmptyModel(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取产品组规格详情失败'
        }
    }

    async function submitForm(payload: ProductGroupSpecificationRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (payload.productGroupId === undefined) {
              throw new Error('请选择产品组')
            }
            if (!payload.specification.trim()) {
              throw new Error('请输入规格')
            }
            if (payload.id) {
              await updateProductGroupSpecification(payload)
            }
            else {
              await createProductGroupSpecification(payload)
            }
            formOpen.value = false
            await fetchRows()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存产品组规格失败'
        } finally {
            saving.value = false
        }
    }

    async function removeRow(id: string | number) {
        listError.value = ''
        try {
            await deleteProductGroupSpecification(id)
            await fetchRows()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除产品组规格失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, productGroupCode: '', productGroupName: '', specification: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
    }
}

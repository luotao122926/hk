import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createProductFamily,
    deleteProductFamily,
    getProductFamily,
    listProductFamilies,
    type ProductFamilyQuery,
    type ProductFamilyRow,
    updateProductFamily
} from '@hk/core'

function createEmptyProductFamily(): ProductFamilyRow {
    return {
        productFamilyCode: '', productFamilyName: '', aggLevel: 1, enabledFlag: '是', status: '0', remark: ''
    }
}

export function useProductFamilies() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<ProductFamilyRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增产品组')
    const formModel = ref<ProductFamilyRow>(createEmptyProductFamily())
    const query = reactive<ProductFamilyQuery>({
        pageNum: 1,
        pageSize: 10,
        productFamilyCode: '',
        productFamilyName: '',
        aggLevel: '', enabledFlag: '',
        status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchProductFamilies() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listProductFamilies(query)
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
        formModel.value = createEmptyProductFamily()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑产品组'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getProductFamily(id)
            formModel.value = {...createEmptyProductFamily(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取产品组详情失败'
        }
    }

    async function submitForm(payload: ProductFamilyRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.productFamilyCode.trim()) {
                throw new Error('请输入产品组编码')
            }
            if (!payload.productFamilyName.trim()) {
                throw new Error('请输入产品组名称')
            }
            if (payload.productFamilyCode.length > 20) {
                throw new Error('产品组编码不能超过20个字符')
            }
            if (payload.productFamilyName.length > 50) {
                throw new Error('产品组名称不能超过50个字符')
            }
            if (!Number.isInteger(payload.aggLevel) || payload.aggLevel < 1 || payload.aggLevel > 99) {
                throw new Error('聚合层级必须为1至99的整数')
            }
            if (!['是', '否'].includes(payload.enabledFlag)) {
                throw new Error('是否启用只能为是或否')
            }
            if (payload.id) {
                await updateProductFamily(payload)
            } else {
                await createProductFamily(payload)
            }
            formOpen.value = false
            await fetchProductFamilies()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存产品组失败'
        } finally {
            saving.value = false
        }
    }

    async function removeProductFamily(id: string | number) {
        listError.value = ''
        try {
            await deleteProductFamily(id)
            await fetchProductFamilies()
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
            productFamilyCode: '',
            productFamilyName: '',
            aggLevel: '', enabledFlag: '',
            status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchProductFamilies, openCreateForm, openEditForm, submitForm, removeProductFamily, closeForm, resetFilters
    }
}

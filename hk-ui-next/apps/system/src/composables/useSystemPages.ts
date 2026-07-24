import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createPage,
    deletePage,
    getPage,
    listPageOptions,
    listPages,
    listSystemOptions,
    type PageRow,
    type SystemModuleRow,
    updatePage
} from '@hk/core'

function emptyPage(): PageRow {
    return {
        pageName: '',
        parentId: 0,
        orderNum: 0,
        path: '',
        component: '',
        routeName: '',
        isFrame: '1',
        isCache: '0',
        visible: '0',
        status: '0',
        icon: '',
        remark: ''
    }
}

export function useSystemPages() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<PageRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增页面')
    const formModel = ref<PageRow>(emptyPage())
    const systems = ref<SystemModuleRow[]>([])
    const pageOptions = ref<PageRow[]>([])
    const query = reactive({pageNum: 1, pageSize: 10, pageName: '', status: '', systemId: '' as string | number})
    const hasRows = computed(() => rows.value.length > 0)

    async function loadOptions() {
        const systemRes = await listSystemOptions()
        systems.value = systemRes.data || []
        if (!query.systemId && systems.value.length) {
            query.systemId = systems.value[0]?.systemId || ''
        }
        const pageRes = await listPageOptions()
        pageOptions.value = pageRes.data || []
    }

    async function fetchPages() {
        loading.value = true
        errorMessage.value = ''
        try {
            const res = await listPages(query)
            rows.value = res.rows || []
            total.value = res.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取页面列表失败'
        } finally {
            loading.value = false
        }
    }

    async function openCreateForm() {
        await loadOptions()
        formTitle.value = '新增页面'
        formModel.value = emptyPage()
        formOpen.value = true
    }

    async function openEditForm(pageId: string | number) {
        await loadOptions()
        const res = await getPage(pageId)
        formTitle.value = '编辑页面'
        formModel.value = {...emptyPage(), ...res.data}
        formOpen.value = true
    }

    async function submitForm(payload: PageRow) {
        saving.value = true
        try {
            const data = {
                ...payload,
                pageName: payload.pageName.trim(),
                path: payload.path.trim()
            }
            data.pageId ? await updatePage(data) : await createPage(data)
            formOpen.value = false
            await fetchPages()
        } finally {
            saving.value = false
        }
    }

    async function removePage(pageId: string | number) {
        await deletePage(pageId)
        await fetchPages()
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageName = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        systems,
        pageOptions,
        loadOptions,
        fetchPages,
        openCreateForm,
        openEditForm,
        submitForm,
        removePage,
        resetFilters,
        closeForm: () => {
            formOpen.value = false
        }
    }
}

import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createPage,
    deletePage,
    getPage,
    getSystemModuleMenus,
    listPageOptions,
    listPages,
    listSystemOptions,
    type PageRow,
    type SystemModuleRow,
    type TreeNode,
    updatePage
} from '@hk/core'

interface SelectOption {
    value: string | number
    label: string
}

function emptyPage(systemId: string | number = ''): PageRow {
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
        perms: '',
        icon: '',
        systemId,
        menuId: '',
        remark: ''
    }
}

function flattenMenus(nodes: TreeNode[], depth = 0): SelectOption[] {
    return nodes.flatMap((node) => {
        const own = node.menuType === 'M'
            ? [{
                value: String(node.id).replace(/^menu:/, ''),
                label: `${'  '.repeat(depth)}${depth ? '- ' : ''}${node.label}`
            }]
            : []
        return [...own, ...flattenMenus(node.children || [], depth + 1)]
    })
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
    const menuOptions = ref<SelectOption[]>([])
    const query = reactive({pageNum: 1, pageSize: 10, pageName: '', status: '', systemId: '' as string | number})
    const hasRows = computed(() => rows.value.length > 0)

    async function loadOptions() {
        const systemRes = await listSystemOptions()
        systems.value = systemRes.data || []
        if (!query.systemId && systems.value.length) {
            query.systemId = systems.value[0]?.systemId || ''
        }
        const [pageRes, menuRes] = await Promise.all([
            listPageOptions(),
            getSystemModuleMenus(query.systemId || 0)
        ])
        pageOptions.value = pageRes.data || []
        const checkedMenus = new Set((menuRes.checkedKeys || []).map(String))
        menuOptions.value = flattenMenus(menuRes.menus || []).filter((item) => checkedMenus.has(`menu:${item.value}`))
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
        formModel.value = emptyPage(query.systemId)
        formOpen.value = true
    }

    async function openEditForm(pageId: string | number) {
        await loadOptions()
        const res = await getPage(pageId)
        formTitle.value = '编辑页面'
        formModel.value = {...emptyPage(query.systemId), ...res.data, systemId: query.systemId}
        formOpen.value = true
    }

    async function submitForm(payload: PageRow) {
        saving.value = true
        try {
            const data = {
                ...payload,
                menuId: payload.menuId || undefined,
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
        menuOptions,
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

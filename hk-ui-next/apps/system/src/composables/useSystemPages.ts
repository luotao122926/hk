import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createPage,
    deletePage,
    getMenuTreeSelect,
    getPage,
    listPageOptions,
    listPages,
    listSystemOptions,
    type PageRow,
    type MenuTreeNode,
    type SystemModuleRow,
    updatePage
} from '@hk/core'

interface MenuOption {
    value: string | number
    label: string
}

function flattenMenuOptions(nodes: MenuTreeNode[], level = 0): MenuOption[] {
    return nodes.flatMap((node) => [
        {value: node.id, label: `${level > 0 ? `${'\u00a0\u00a0'.repeat(level)}- ` : ''}${node.label}`},
        ...flattenMenuOptions(node.children || [], level + 1)
    ])
}

function emptyPage(): PageRow {
    return {
        pageName: '',
        systemId: undefined,
        menuId: undefined,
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
    const menuOptions = ref<MenuOption[]>([])
    const pageOptions = ref<PageRow[]>([])
    const query = reactive({pageNum: 1, pageSize: 10, pageName: '', status: '', systemId: '' as string | number})
    const hasRows = computed(() => rows.value.length > 0)
    let systemOptionsLoaded = false
    let systemOptionsRequest: Promise<void> | null = null

    async function loadSystemOptions() {
        if (systemOptionsLoaded) return
        if (systemOptionsRequest) return systemOptionsRequest

        systemOptionsRequest = (async () => {
            const response = await listSystemOptions()
            systems.value = response.data || []
            if (!query.systemId && systems.value.length) {
                query.systemId = systems.value[0]?.systemId || ''
            }
            systemOptionsLoaded = true
        })()
        try {
            await systemOptionsRequest
        } finally {
            systemOptionsRequest = null
        }
    }

    async function loadMenuOptions(systemId: string | number) {
        menuOptions.value = []
        if (!systemId) return
        const response = await getMenuTreeSelect({systemId})
        menuOptions.value = flattenMenuOptions(response.data || [])
    }

    async function loadPageOptions(menuId?: string | number | null) {
        pageOptions.value = []
        if (!query.systemId || !menuId) return
        const response = await listPageOptions({systemId: query.systemId, menuId})
        pageOptions.value = response.data || []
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
        await loadMenuOptions(query.systemId)
        pageOptions.value = []
        formTitle.value = '新增页面'
        formModel.value = {...emptyPage(), systemId: query.systemId}
        formOpen.value = true
    }

    async function openEditForm(pageId: string | number) {
        const [, res] = await Promise.all([
            loadMenuOptions(query.systemId),
            getPage(pageId, query.systemId)
        ])
        formTitle.value = '编辑页面'
        formModel.value = {...emptyPage(), systemId: query.systemId, ...res.data}
        await loadPageOptions(formModel.value.menuId)
        formOpen.value = true
    }

    async function changeFormMenu(menuId: string | number | null) {
        await loadPageOptions(menuId)
    }

    async function submitForm(payload: PageRow) {
        saving.value = true
        try {
            if (!payload.systemId) {
                throw new Error('请选择所属系统')
            }
            if (!payload.menuId) {
                throw new Error('请选择所属菜单')
            }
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
        menuOptions,
        pageOptions,
        loadSystemOptions,
        fetchPages,
        openCreateForm,
        openEditForm,
        changeFormMenu,
        submitForm,
        removePage,
        resetFilters,
        closeForm: () => {
            formOpen.value = false
        }
    }
}

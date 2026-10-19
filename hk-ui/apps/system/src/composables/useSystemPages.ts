import {computed, reactive, ref, shallowRef} from 'vue'
import {
    copyPage,
    createPage,
    deletePage,
    getMenuTreeSelect,
    getPage,
    listAllPageOptions,
    listPages,
    listSystemOptions,
    type MenuTreeNode,
    type PageRow,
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
    const copySaving = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<PageRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const copyOpen = shallowRef(false)
    const copyErrorMessage = shallowRef('')
    const copySource = ref<PageRow | null>(null)
    const copySourceSystemId = shallowRef<string | number>('')
    const formTitle = shallowRef('新增页面')
    const formModel = ref<PageRow>(emptyPage())
    const systems = ref<SystemModuleRow[]>([])
    const menuOptions = ref<MenuOption[]>([])
    const copyMenuOptions = ref<MenuOption[]>([])
    const pageOptions = ref<PageRow[]>([])
    const query = reactive({pageNum: 1, pageSize: 10, pageName: '', status: '', systemId: '' as string | number})
    const hasRows = computed(() => rows.value.length > 0)
    let systemOptionsLoaded = false
    let systemOptionsRequest: Promise<void> | null = null

    async function loadSystemOptions() {
        if (systemOptionsLoaded) {
            return
        }
        if (systemOptionsRequest) {
            return systemOptionsRequest
        }

        systemOptionsRequest = (async () => {
            const response = await listSystemOptions()
            systems.value = response.data || []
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
        const response = await getMenuTreeSelect(systemId ? {systemId} : {})
        menuOptions.value = flattenMenuOptions(response.data || [])
    }

    async function loadPageOptions(menuId?: string | number | null, systemId: string | number = query.systemId) {
        pageOptions.value = []
        const queryParams = {
            ...(systemId ? {systemId} : {}),
            ...(menuId ? {menuId} : {})
        }
        const response = await listAllPageOptions(queryParams)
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
        // 未选择菜单时也加载当前系统下的全部页面，供父页面下拉选择。
        await loadPageOptions(undefined, query.systemId)
        formTitle.value = '新增页面'
        formModel.value = {...emptyPage(), systemId: query.systemId}
        formOpen.value = true
    }

    async function openEditForm(pageId: string | number) {
        const res = await getPage(pageId, query.systemId)
        formTitle.value = '编辑页面'
        formModel.value = {...emptyPage(), systemId: query.systemId, ...res.data}
        await Promise.all([
            loadMenuOptions(formModel.value.systemId || query.systemId),
            loadPageOptions(formModel.value.menuId, formModel.value.systemId || query.systemId)
        ])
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

    function openCopyForm(page: PageRow) {
        copySource.value = page
        copySourceSystemId.value = query.systemId
        copyMenuOptions.value = []
        copyErrorMessage.value = ''
        copyOpen.value = true
    }

    async function changeCopySystem(systemId: string | number | null) {
        copyMenuOptions.value = []
        copyErrorMessage.value = ''
        if (!systemId) {
            return
        }
        try {
            const response = await getMenuTreeSelect({systemId})
            copyMenuOptions.value = flattenMenuOptions(response.data || [])
        } catch (error) {
            copyErrorMessage.value = error instanceof Error ? error.message : '获取目标系统菜单失败'
        }
    }

    async function submitCopy(payload: { targetSystemId: string | number; targetMenuId: string | number }) {
        const pageId = copySource.value?.pageId
        if (!pageId || !copySourceSystemId.value) {
            copyErrorMessage.value = '缺少来源页面或来源系统'
            return
        }
        copySaving.value = true
        copyErrorMessage.value = ''
        try {
            await copyPage(pageId, {
                sourceSystemId: copySourceSystemId.value,
                targetSystemId: payload.targetSystemId,
                targetMenuId: payload.targetMenuId
            })
            copyOpen.value = false
            query.systemId = payload.targetSystemId
            query.pageNum = 1
            await fetchPages()
        } catch (error) {
            copyErrorMessage.value = error instanceof Error ? error.message : '复制页面关联失败'
            throw error
        } finally {
            copySaving.value = false
        }
    }

    function closeCopyForm() {
        copyOpen.value = false
        copyErrorMessage.value = ''
        copyMenuOptions.value = []
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageName = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        copySaving,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        copyOpen,
        copyErrorMessage,
        copySource,
        copySourceSystemId,
        formTitle,
        formModel,
        systems,
        menuOptions,
        copyMenuOptions,
        pageOptions,
        loadSystemOptions,
        fetchPages,
        openCreateForm,
        openEditForm,
        changeFormMenu,
        submitForm,
        removePage,
        openCopyForm,
        changeCopySystem,
        submitCopy,
        closeCopyForm,
        resetFilters,
        closeForm: () => {
            formOpen.value = false
        }
    }
}

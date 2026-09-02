import {computed, reactive, ref, shallowRef, watch} from 'vue'
import type {MenuMutationPayload, TreeNode} from '@hk/core'
import {
    copyMenu,
    createMenu,
    deleteMenu,
    getMenu,
    getMenuPageTree,
    getMenuTreeSelect,
    listMenus,
    listSystemOptions,
    type MenuRow,
    type MenuTreeNode,
    type SystemModuleRow,
    updateMenu,
    updateMenuSort
} from '@hk/core'

interface MenuOption {
    value: string | number
    label: string
}

interface MenuViewRow {
    row: MenuRow
    depth: number
}

function createEmptyMenu(parentId: string | number = 0, systemId: string | number = ''): MenuMutationPayload {
    return {
        menuId: undefined,
        systemId,
        parentId,
        menuName: '',
        icon: '',
        orderNum: 0,
        isFrame: '1',
        path: '',
        isCache: '0',
        visible: '0',
        status: '0',
        remark: ''
    }
}

function flattenOptions(nodes: MenuTreeNode[], level = 0, excludedMenuId?: string | number): MenuOption[] {
    return nodes.flatMap((node) => {
        if (excludedMenuId !== undefined && String(node.id) === String(excludedMenuId)) {
            return []
        }
        const prefix = level > 0 ? `${'\u00a0\u00a0'.repeat(level)}- ` : ''
        return [
            {value: node.id, label: `${prefix}${node.label}`},
            ...flattenOptions(node.children || [], level + 1, excludedMenuId)
        ]
    })
}

function flattenRows(nodes: MenuRow[], level = 0): MenuViewRow[] {
    return nodes.flatMap((node) => [
        {row: node, depth: level},
        ...flattenRows(node.children || [], level + 1)
    ])
}

function collectSortPayload(nodes: MenuRow[]): MenuRow[] {
    return nodes.flatMap((node) => [
        {
            menuId: node.menuId,
            orderNum: node.orderNum
        } as MenuRow,
        ...collectSortPayload(node.children || [])
    ])
}

export function useSystemMenus() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const sortSaving = shallowRef(false)
    const copySaving = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<MenuRow[]>([])
    const systems = ref<SystemModuleRow[]>([])
    const formOpen = shallowRef(false)
    const copyOpen = shallowRef(false)
    const copyErrorMessage = shallowRef('')
    const copySource = ref<MenuRow | null>(null)
    const copySourceSystemId = ref<string | number>('')
    const formTitle = shallowRef('新增菜单')
    const formModel = ref<MenuMutationPayload>(createEmptyMenu())
    const parentOptions = ref<MenuOption[]>([{value: 0, label: '顶级菜单'}])
    const pageOptions = ref<TreeNode[]>([])
    const pageCheckedKeys = ref<Array<string | number>>([])

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        systemId: '' as string | number,
        menuName: '',
        status: ''
    })

    const total = shallowRef(0)
    const viewRows = computed(() => flattenRows(rows.value))
    const hasRows = computed(() => total.value > 0)
    let optionsLoaded = false
    let optionsRequest: Promise<void> | null = null

    watch(
        () => [query.pageNum, query.pageSize],
        () => fetchMenus()
    )

    async function loadOptions() {
        if (optionsLoaded) return
        if (optionsRequest) return optionsRequest

        optionsRequest = (async () => {
            const response = await listSystemOptions()
            systems.value = response.data || []
            optionsLoaded = true
        })()
        try {
            await optionsRequest
        } finally {
            optionsRequest = null
        }
    }

    async function fetchMenus() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listMenus({
                pageNum: query.pageNum,
                pageSize: query.pageSize,
                systemId: query.systemId,
                menuName: query.menuName,
                status: query.status
            })
            rows.value = response.rows || []
            total.value = response.total || 0
            query.pageNum = Math.min(query.pageNum, Math.max(1, Math.ceil(total.value / query.pageSize)))
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取菜单列表失败'
        } finally {
            loading.value = false
        }
    }

    async function loadParentOptions(systemId: string | number, excludedMenuId?: string | number) {
        parentOptions.value = []
        if (!systemId) return

        const response = await getMenuTreeSelect({systemId})
        const menuTree = response.data || []
        parentOptions.value = menuTree.length
            ? [{value: 0, label: '顶级菜单'}, ...flattenOptions(menuTree, 0, excludedMenuId)]
            : []
    }

    async function loadPageOptions(menuId?: string | number) {
        pageOptions.value = []
        pageCheckedKeys.value = []
        const response = await getMenuPageTree(menuId)
        pageOptions.value = response.menus || []
        pageCheckedKeys.value = response.checkedKeys || []
    }

    async function openCreateForm(parent?: MenuRow) {
        await loadOptions()
        formTitle.value = '新增菜单'
        await Promise.all([loadParentOptions(query.systemId), loadPageOptions()])
        formModel.value = createEmptyMenu(parent?.menuId || 0, query.systemId)
        formOpen.value = true
    }

    async function openEditForm(menuId: string | number) {
        await loadOptions()
        formTitle.value = '编辑菜单'
        const [menuResponse] = await Promise.all([
            getMenu(menuId),
            loadParentOptions(query.systemId, menuId),
            loadPageOptions(menuId)
        ])
        formModel.value = {
            ...createEmptyMenu(0, query.systemId),
            ...menuResponse.data,
            systemId: query.systemId
        }
        formOpen.value = true
    }

    async function submitForm(payload: MenuMutationPayload) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.systemId) {
                throw new Error('请选择所属系统')
            }
            if (!payload.menuName?.trim()) {
                throw new Error('请输入菜单名称')
            }
            if (payload.orderNum === undefined || payload.orderNum === null) {
                throw new Error('请输入显示顺序')
            }
            if (!payload.path?.trim()) {
                throw new Error('请输入路由地址')
            }

            if (payload.menuId) {
                await updateMenu(payload)
            } else {
                await createMenu(payload)
            }
            formOpen.value = false
            await fetchMenus()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存菜单失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function submitSort() {
        sortSaving.value = true
        errorMessage.value = ''
        try {
            await updateMenuSort(collectSortPayload(rows.value))
            await fetchMenus()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存菜单排序失败'
            throw error
        } finally {
            sortSaving.value = false
        }
    }

    async function removeMenu(menuId: string | number) {
        await deleteMenu(menuId)
        await fetchMenus()
    }

    function openCopyForm(menu: MenuRow) {
        copySource.value = menu
        copySourceSystemId.value = query.systemId
        copyErrorMessage.value = ''
        copyOpen.value = true
    }

    async function submitCopy(targetSystemId: string | number) {
        const menuId = copySource.value?.menuId
        if (!menuId || !copySourceSystemId.value) {
            copyErrorMessage.value = '缺少来源菜单或来源系统'
            return
        }
        copySaving.value = true
        copyErrorMessage.value = ''
        try {
            await copyMenu(menuId, {
                sourceSystemId: copySourceSystemId.value,
                targetSystemId
            })
            copyOpen.value = false
            query.systemId = targetSystemId
            query.pageNum = 1
            await fetchMenus()
        } catch (error) {
            copyErrorMessage.value = error instanceof Error ? error.message : '复制菜单关联失败'
            throw error
        } finally {
            copySaving.value = false
        }
    }

    function closeCopyForm() {
        copyOpen.value = false
        copyErrorMessage.value = ''
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.menuName = ''
        query.status = ''
    }

    return {
        loading,
        saving,
        sortSaving,
        copySaving,
        errorMessage,
        query,
        total,
        viewRows,
        hasRows,
        formOpen,
        copyOpen,
        copyErrorMessage,
        copySource,
        copySourceSystemId,
        formTitle,
        formModel,
        parentOptions,
        pageOptions,
        pageCheckedKeys,
        systems,
        loadOptions,
        fetchMenus,
        openCreateForm,
        openEditForm,
        submitForm,
        submitSort,
        removeMenu,
        openCopyForm,
        submitCopy,
        closeCopyForm,
        closeForm,
        resetFilters
    }
}


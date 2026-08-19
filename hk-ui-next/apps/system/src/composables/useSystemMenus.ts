import {computed, reactive, ref, shallowRef} from 'vue'
import {
    copyMenu,
    createMenu,
    deleteMenu,
    getMenu,
    getMenuTreeSelect,
    listMenus,
    listSystemOptions,
    type MenuRow,
    type MenuTreeNode,
    type SystemModuleRow,
    updateMenu,
    updateMenuSort
} from '@hk/core'
import type {MenuMutationPayload} from '@hk/core'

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
        menuType: 'M',
        icon: '',
        orderNum: 0,
        isFrame: '1',
        path: '',
        component: '',
        routeName: '',
        query: '',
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

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        systemId: '' as string | number,
        menuName: '',
        status: ''
    })

    const allViewRows = computed(() => flattenRows(rows.value))
    const total = computed(() => allViewRows.value.length)
    const viewRows = computed(() => {
        const start = (query.pageNum - 1) * query.pageSize
        return allViewRows.value.slice(start, start + query.pageSize)
    })
    const hasRows = computed(() => total.value > 0)
    let optionsLoaded = false
    let optionsRequest: Promise<void> | null = null

    async function loadOptions() {
        if (optionsLoaded) return
        if (optionsRequest) return optionsRequest

        optionsRequest = (async () => {
            const response = await listSystemOptions()
            systems.value = response.data || []
            if (!query.systemId && systems.value.length) {
                query.systemId = systems.value[0]?.systemId || ''
            }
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
                systemId: query.systemId,
                menuName: query.menuName,
                status: query.status
            })
            rows.value = response.data || []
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

    async function openCreateForm(parent?: MenuRow) {
        await loadOptions()
        formTitle.value = '新增菜单'
        await loadParentOptions(query.systemId)
        formModel.value = createEmptyMenu(parent?.menuId || 0, query.systemId)
        formOpen.value = true
    }

    async function openEditForm(menuId: string | number) {
        await loadOptions()
        formTitle.value = '编辑菜单'
        const [menuResponse] = await Promise.all([
            getMenu(menuId),
            loadParentOptions(query.systemId, menuId)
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
            payload.menuType = 'M'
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

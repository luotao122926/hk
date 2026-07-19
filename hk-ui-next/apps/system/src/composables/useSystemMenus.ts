import { computed, reactive, ref } from 'vue'
import {
  createMenu,
  deleteMenu,
  getMenu,
  getMenuTreeSelect,
  listMenus,
  updateMenu,
  updateMenuSort,
  type MenuRow,
  type MenuTreeNode
} from '@hk/core'

interface MenuOption {
  value: string | number
  label: string
}

interface MenuViewRow {
  row: MenuRow
  depth: number
}

function createEmptyMenu(parentId: string | number = 0): MenuRow {
  return {
    menuId: undefined,
    parentId,
    menuName: '',
    menuType: 'M',
    icon: '',
    orderNum: 0,
    isFrame: '1',
    path: '',
    component: '',
    routeName: '',
    perms: '',
    query: '',
    isCache: '0',
    visible: '0',
    status: '0',
    remark: ''
  }
}

function flattenOptions(
  nodes: MenuTreeNode[],
  level = 0,
  excludedMenuId?: string | number
): MenuOption[] {
  return nodes.flatMap((node) => {
    if (excludedMenuId !== undefined && String(node.id) === String(excludedMenuId)) {
      return []
    }
    const prefix = level > 0 ? `${'  '.repeat(level)}- ` : ''
    return [
      { value: node.id, label: `${prefix}${node.label}` },
      ...flattenOptions(node.children || [], level + 1, excludedMenuId)
    ]
  })
}

function flattenRows(nodes: MenuRow[], level = 0): MenuViewRow[] {
  return nodes.flatMap((node) => [
    { row: node, depth: level },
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
  const loading = ref(false)
  const saving = ref(false)
  const sortSaving = ref(false)
  const errorMessage = ref('')
  const rows = ref<MenuRow[]>([])
  const formOpen = ref(false)
  const formTitle = ref('新增菜单')
  const formModel = ref<MenuRow>(createEmptyMenu())
  const parentOptions = ref<MenuOption[]>([{ value: 0, label: '顶级菜单' }])

  const query = reactive({
    pageNum: 1,
    pageSize: 10,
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

  async function fetchMenus() {
    loading.value = true
    errorMessage.value = ''
    try {
      const response = await listMenus({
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

  async function loadParentOptions(excludedMenuId?: string | number) {
    const response = await getMenuTreeSelect()
    parentOptions.value = [
      { value: 0, label: '顶级菜单' },
      ...flattenOptions(response.data || [], 0, excludedMenuId)
    ]
  }

  async function openCreateForm(parent?: MenuRow) {
    formTitle.value = '新增菜单'
    await loadParentOptions()
    formModel.value = createEmptyMenu(parent?.menuId || 0)
    formOpen.value = true
  }

  async function openEditForm(menuId: string | number) {
    formTitle.value = '编辑菜单'
    const [menuResponse] = await Promise.all([
      getMenu(menuId),
      loadParentOptions(menuId)
    ])
    formModel.value = {
      ...createEmptyMenu(),
      ...menuResponse.data
    }
    formOpen.value = true
  }

  async function submitForm(payload: MenuRow) {
    saving.value = true
    errorMessage.value = ''
    try {
      if (!payload.menuName?.trim()) {
        throw new Error('请输入菜单名称')
      }
      if (payload.orderNum === undefined || payload.orderNum === null) {
        throw new Error('请输入显示顺序')
      }
      if (payload.menuType !== 'F' && !payload.path?.trim()) {
        throw new Error('请输入路由地址')
      }
      if (payload.menuType === 'C' && !payload.component?.trim()) {
        throw new Error('请输入组件路径')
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
    errorMessage,
    query,
    total,
    viewRows,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    parentOptions,
    fetchMenus,
    openCreateForm,
    openEditForm,
    submitForm,
    submitSort,
    removeMenu,
    closeForm,
    resetFilters
  }
}

import { computed, reactive, ref } from 'vue'
import {
  createMenu,
  deleteMenu,
  getMenu,
  getMenuTreeSelect,
  listMenus,
  updateMenu,
  updateMenuSort,
  type MenuRow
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

function flattenOptions(nodes: MenuRow[], level = 0): MenuOption[] {
  return nodes.flatMap((node) => {
    const prefix = level > 0 ? `${'  '.repeat(level)}- ` : ''
    return [
      { value: node.menuId || 0, label: `${prefix}${node.menuName}` },
      ...flattenOptions(node.children || [], level + 1)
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
    menuName: '',
    status: ''
  })

  const viewRows = computed(() => flattenRows(rows.value))
  const hasRows = computed(() => rows.value.length > 0)

  async function fetchMenus() {
    loading.value = true
    errorMessage.value = ''
    try {
      const response = await listMenus(query)
      rows.value = response.data || []
    } catch (error) {
      errorMessage.value = error instanceof Error ? error.message : '获取菜单列表失败'
    } finally {
      loading.value = false
    }
  }

  async function loadParentOptions() {
    const response = await getMenuTreeSelect()
    parentOptions.value = [
      { value: 0, label: '顶级菜单' },
      ...flattenOptions(response.data || [])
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
      loadParentOptions()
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
    query.menuName = ''
    query.status = ''
  }

  return {
    loading,
    saving,
    sortSaving,
    errorMessage,
    query,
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

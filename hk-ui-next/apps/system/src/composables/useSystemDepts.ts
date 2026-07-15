import { computed, reactive, ref } from 'vue'
import {
  createDept,
  deleteDept,
  getDept,
  listDeptExcludeChild,
  listDepts,
  updateDept,
  updateDeptSort,
  type DeptRow
} from '@hk/core'

interface ParentOption {
  value: string | number
  label: string
}

interface DeptViewRow {
  row: DeptRow
  depth: number
}

function createEmptyDept(parentId: string | number = 0): DeptRow {
  return {
    deptId: undefined,
    parentId,
    deptName: '',
    orderNum: 0,
    leader: '',
    phone: '',
    email: '',
    status: '0'
  }
}

function flattenOptions(nodes: DeptRow[], level = 0): ParentOption[] {
  return nodes.flatMap((node) => {
    const prefix = level > 0 ? `${'  '.repeat(level)}- ` : ''
    return [
      { value: node.deptId || 0, label: `${prefix}${node.deptName}` },
      ...flattenOptions(node.children || [], level + 1)
    ]
  })
}

function flattenRows(nodes: DeptRow[], level = 0): DeptViewRow[] {
  return nodes.flatMap((node) => [
    { row: node, depth: level },
    ...flattenRows(node.children || [], level + 1)
  ])
}

function collectSortPayload(nodes: DeptRow[]): DeptRow[] {
  return nodes.flatMap((node) => [
    {
      deptId: node.deptId,
      orderNum: node.orderNum
    } as DeptRow,
    ...collectSortPayload(node.children || [])
  ])
}

export function useSystemDepts() {
  const loading = ref(false)
  const saving = ref(false)
  const sortSaving = ref(false)
  const errorMessage = ref('')
  const rows = ref<DeptRow[]>([])
  const formOpen = ref(false)
  const formTitle = ref('新增部门')
  const formModel = ref<DeptRow>(createEmptyDept())
  const parentOptions = ref<ParentOption[]>([{ value: 0, label: '顶级部门' }])

  const query = reactive({
    deptName: '',
    status: ''
  })

  const viewRows = computed(() => flattenRows(rows.value))
  const hasRows = computed(() => rows.value.length > 0)

  async function fetchDepts() {
    loading.value = true
    errorMessage.value = ''
    try {
      const response = await listDepts(query)
      rows.value = response.data || []
    } catch (error) {
      errorMessage.value = error instanceof Error ? error.message : '获取部门列表失败'
    } finally {
      loading.value = false
    }
  }

  async function loadParentOptions(mode: 'create' | 'edit', deptId?: string | number) {
    const response = mode === 'edit' && deptId !== undefined
      ? await listDeptExcludeChild(deptId)
      : await listDepts({})
    parentOptions.value = [
      { value: 0, label: '顶级部门' },
      ...flattenOptions(response.data || [])
    ]
  }

  async function openCreateForm(parent?: DeptRow) {
    formTitle.value = '新增部门'
    await loadParentOptions('create')
    formModel.value = createEmptyDept(parent?.deptId || 0)
    formOpen.value = true
  }

  async function openEditForm(deptId: string | number) {
    formTitle.value = '编辑部门'
    const [deptResponse] = await Promise.all([
      getDept(deptId),
      loadParentOptions('edit', deptId)
    ])
    formModel.value = {
      ...createEmptyDept(),
      ...deptResponse.data
    }
    formOpen.value = true
  }

  async function submitForm(payload: DeptRow) {
    saving.value = true
    errorMessage.value = ''
    try {
      if (!payload.deptName?.trim()) {
        throw new Error('请输入部门名称')
      }
      if (payload.orderNum === undefined || payload.orderNum === null) {
        throw new Error('请输入显示顺序')
      }
      if (payload.deptId) {
        await updateDept(payload)
      } else {
        await createDept(payload)
      }
      formOpen.value = false
      await fetchDepts()
    } catch (error) {
      errorMessage.value = error instanceof Error ? error.message : '保存部门失败'
      throw error
    } finally {
      saving.value = false
    }
  }

  async function submitSort() {
    sortSaving.value = true
    errorMessage.value = ''
    try {
      await updateDeptSort(collectSortPayload(rows.value))
      await fetchDepts()
    } catch (error) {
      errorMessage.value = error instanceof Error ? error.message : '保存部门排序失败'
      throw error
    } finally {
      sortSaving.value = false
    }
  }

  async function removeDept(deptId: string | number) {
    await deleteDept(deptId)
    await fetchDepts()
  }

  function closeForm() {
    formOpen.value = false
  }

  function resetFilters() {
    query.deptName = ''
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
    fetchDepts,
    openCreateForm,
    openEditForm,
    submitForm,
    submitSort,
    removeDept,
    closeForm,
    resetFilters
  }
}

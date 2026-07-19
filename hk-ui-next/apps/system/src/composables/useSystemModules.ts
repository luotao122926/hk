import { computed, reactive, ref } from 'vue'
import {
  createSystemModule,
  deleteSystemModule,
  getSystemModule,
  getSystemModuleMenus,
  listSystemModules,
  updateSystemModule,
  type SystemModuleRow,
  type TreeNode
} from '@hk/core'

function createEmptySystemModule(): SystemModuleRow {
  return {
    systemId: undefined,
    systemCode: '',
    systemName: '',
    icon: '',
    path: '',
    orderNum: 0,
    status: '0',
    menuIds: [],
    remark: ''
  }
}

export function useSystemModules() {
  const loading = ref(false)
  const saving = ref(false)
  const errorMessage = ref('')
  const rows = ref<SystemModuleRow[]>([])
  const total = ref(0)
  const formOpen = ref(false)
  const formTitle = ref('新增系统模块')
  const formModel = ref<SystemModuleRow>(createEmptySystemModule())
  const menuOptions = ref<TreeNode[]>([])

  const query = reactive({
    pageNum: 1,
    pageSize: 10,
    systemCode: '',
    systemName: '',
    status: '',
    beginTime: '',
    endTime: ''
  })

  const hasRows = computed(() => rows.value.length > 0)

  async function fetchSystemModules() {
    loading.value = true
    errorMessage.value = ''
    try {
      const response = await listSystemModules(query)
      rows.value = response.rows || []
      total.value = response.total || 0
    } catch (error) {
      errorMessage.value = error instanceof Error ? error.message : '获取系统模块列表失败'
    } finally {
      loading.value = false
    }
  }

  async function openCreateForm() {
    formTitle.value = '新增系统模块'
    const menuResponse = await getSystemModuleMenus(0)
    menuOptions.value = menuResponse.menus || []
    formModel.value = createEmptySystemModule()
    formOpen.value = true
  }

  async function openEditForm(systemId: string | number) {
    formTitle.value = '编辑系统模块'
    const [systemResponse, menuResponse] = await Promise.all([
      getSystemModule(systemId),
      getSystemModuleMenus(systemId)
    ])
    menuOptions.value = menuResponse.menus || []
    formModel.value = {
      ...createEmptySystemModule(),
      ...systemResponse.data,
      menuIds: menuResponse.checkedKeys || systemResponse.data?.menuIds || []
    }
    formOpen.value = true
  }

  async function submitForm(payload: SystemModuleRow) {
    saving.value = true
    errorMessage.value = ''
    try {
      if (!payload.systemCode.trim()) {
        throw new Error('请输入系统编码')
      }
      if (!payload.systemName.trim()) {
        throw new Error('请输入系统名称')
      }
      if (payload.systemId) {
        await updateSystemModule(payload)
      } else {
        await createSystemModule(payload)
      }
      formOpen.value = false
      await fetchSystemModules()
    } catch (error) {
      errorMessage.value = error instanceof Error ? error.message : '保存系统模块失败'
      throw error
    } finally {
      saving.value = false
    }
  }

  async function removeSystemModule(systemId: string | number) {
    await deleteSystemModule(systemId)
    if (rows.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    await fetchSystemModules()
  }

  function closeForm() {
    formOpen.value = false
  }

  function resetFilters() {
    query.pageNum = 1
    query.pageSize = 10
    query.systemCode = ''
    query.systemName = ''
    query.status = ''
    query.beginTime = ''
    query.endTime = ''
  }

  return {
    loading,
    saving,
    errorMessage,
    rows,
    total,
    formOpen,
    formTitle,
    formModel,
    menuOptions,
    query,
    hasRows,
    fetchSystemModules,
    openCreateForm,
    openEditForm,
    submitForm,
    removeSystemModule,
    closeForm,
    resetFilters
  }
}

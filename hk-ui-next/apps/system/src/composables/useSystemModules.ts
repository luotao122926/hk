import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createSystemModule,
    deleteSystemModule,
    getSystemModule,
    getSystemModuleMenus,
    listSystemModules,
    type SystemModuleRow,
    type SystemType,
    type TreeNode,
    updateSystemModule
} from '@hk/core'

function createEmptySystemModule(): SystemModuleRow {
    return {
        systemId: undefined,
        systemCode: '',
        systemName: '',
        systemType: '1',
        icon: '',
        path: '',
        orderNum: 0,
        status: '0',
        menuIds: [],
        remark: ''
    }
}

export function useSystemModules() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const errorMessage = shallowRef('')
    const rows = ref<SystemModuleRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增系统模块')
    const formModel = ref<SystemModuleRow>(createEmptySystemModule())
    const menuOptions = ref<TreeNode[]>([])
    const resourceCheckedKeys = ref<Array<string | number>>([])

    const query: {
        pageNum: number
        pageSize: number
        systemCode: string
        systemName: string
        systemType: SystemType | ''
        status: string
    } = reactive({
        pageNum: 1,
        pageSize: 10,
        systemCode: '',
        systemName: '',
        systemType: '',
        status: ''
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
        resourceCheckedKeys.value = menuResponse.checkedKeys || []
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
        resourceCheckedKeys.value = menuResponse.checkedKeys || []
        formModel.value = {
            ...createEmptySystemModule(),
            ...systemResponse.data,
            menuIds: (menuResponse.checkedKeys || systemResponse.data?.menuIds || [])
                .map(String)
                .filter((key) => key.startsWith('menu:'))
                .map((key) => key.replace(/^menu:/, ''))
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

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.systemCode = ''
        query.systemName = ''
        query.systemType = ''
        query.status = ''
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
        resourceCheckedKeys,
        query,
        hasRows,
        fetchSystemModules,
        openCreateForm,
        openEditForm,
        submitForm,
        removeSystemModule,
        resetFilters,
        closeForm: () => {
            formOpen.value = false
        }
    }
}

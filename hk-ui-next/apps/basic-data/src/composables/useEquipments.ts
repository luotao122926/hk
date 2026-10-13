import {computed, reactive, ref, shallowRef} from 'vue'
import {
    createEquipment,
    deleteEquipment,
    type EquipmentQuery,
    type EquipmentRow,
    getEquipment,
    listEquipments,
    updateEquipment
} from '@hk/core'

function createEmptyEquipment(): EquipmentRow {
    return {equipmentCode: '', equipmentName: '', arrivalTime: '', status: '0', remark: ''}
}

export function useEquipments() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const listError = shallowRef('')
    const dialogError = shallowRef('')
    const rows = ref<EquipmentRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增设备')
    const formModel = ref<EquipmentRow>(createEmptyEquipment())
    const query = reactive<EquipmentQuery>({
        pageNum: 1, pageSize: 10, equipmentCode: '', equipmentName: '', status: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchEquipments() {
        loading.value = true
        listError.value = ''
        try {
            const response = await listEquipments(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '获取设备列表失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增设备'
        formModel.value = createEmptyEquipment()
        dialogError.value = ''
        formOpen.value = true
    }

    async function openEditForm(id: string | number) {
        formTitle.value = '编辑设备'
        dialogError.value = ''
        formOpen.value = true
        try {
            const response = await getEquipment(id)
            formModel.value = {...createEmptyEquipment(), ...response.data}
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取设备详情失败'
        }
    }

    async function submitForm(payload: EquipmentRow) {
        saving.value = true
        dialogError.value = ''
        try {
            if (!payload.equipmentCode.trim()) {
              throw new Error('请输入设备代码')
            }
            if (!payload.equipmentName.trim()) {
              throw new Error('请输入设备名称')
            }
            if (!payload.arrivalTime) {
              throw new Error('请选择到货时间')
            }
            if (payload.id) {
              await updateEquipment(payload)
            }
            else {
              await createEquipment(payload)
            }
            formOpen.value = false
            await fetchEquipments()
        } catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存设备失败'
        } finally {
            saving.value = false
        }
    }

    async function removeEquipment(id: string | number) {
        listError.value = ''
        try {
            await deleteEquipment(id)
            await fetchEquipments()
        } catch (error) {
            listError.value = error instanceof Error ? error.message : '删除设备失败'
        }
    }

    function closeForm() {
        formOpen.value = false
        dialogError.value = ''
    }

    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, equipmentCode: '', equipmentName: '', status: ''
        })
    }

    return {
        loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
        fetchEquipments, openCreateForm, openEditForm, submitForm, removeEquipment, closeForm, resetFilters
    }
}

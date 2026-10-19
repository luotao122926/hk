import { computed, reactive, ref, shallowRef } from 'vue';
import { createBom, deleteBom, getBom, listBoms, updateBom } from '@hk/core';
function createEmptyModel() {
    return {
        materialCode: '', materialName: '', parentMaterialCode: '', parentMaterialName: '',
        quantity: 1, virtualPart: '0', version: '', status: '0', remark: ''
    };
}
export function useBoms() {
    const loading = shallowRef(false);
    const saving = shallowRef(false);
    const listError = shallowRef('');
    const dialogError = shallowRef('');
    const rows = ref([]);
    const total = shallowRef(0);
    const formOpen = shallowRef(false);
    const formTitle = shallowRef('新增标准BOM数据');
    const formModel = ref(createEmptyModel());
    const query = reactive({
        pageNum: 1, pageSize: 10, materialCode: '', materialName: '', parentMaterialCode: '',
        parentMaterialName: '', virtualPart: '', version: '', status: ''
    });
    const hasRows = computed(() => rows.value.length > 0);
    async function fetchRows() {
        loading.value = true;
        listError.value = '';
        try {
            const response = await listBoms(query);
            rows.value = response.rows || [];
            total.value = response.total || 0;
        }
        catch (error) {
            listError.value = error instanceof Error ? error.message : '获取标准BOM数据失败';
        }
        finally {
            loading.value = false;
        }
    }
    function openCreateForm() {
        formTitle.value = '新增标准BOM数据';
        formModel.value = createEmptyModel();
        dialogError.value = '';
        formOpen.value = true;
    }
    async function openEditForm(id) {
        formTitle.value = '编辑标准BOM数据';
        dialogError.value = '';
        formOpen.value = true;
        try {
            const response = await getBom(id);
            formModel.value = { ...createEmptyModel(), ...response.data };
        }
        catch (error) {
            dialogError.value = error instanceof Error ? error.message : '获取标准BOM详情失败';
        }
    }
    async function submitForm(payload) {
        saving.value = true;
        dialogError.value = '';
        try {
            if (!payload.materialCode.trim() || !payload.materialName.trim()) {
                throw new Error('请填写物料信息');
            }
            if (!payload.parentMaterialCode.trim() || !payload.parentMaterialName.trim()) {
                throw new Error('请填写父件信息');
            }
            if (!payload.quantity || payload.quantity <= 0) {
                throw new Error('数量必须大于0');
            }
            if (!payload.version.trim()) {
                throw new Error('请输入版本号');
            }
            if (payload.id) {
                await updateBom(payload);
            }
            else {
                await createBom(payload);
            }
            formOpen.value = false;
            await fetchRows();
        }
        catch (error) {
            dialogError.value = error instanceof Error ? error.message : '保存标准BOM数据失败';
        }
        finally {
            saving.value = false;
        }
    }
    async function removeRow(id) {
        listError.value = '';
        try {
            await deleteBom(id);
            await fetchRows();
        }
        catch (error) {
            listError.value = error instanceof Error ? error.message : '删除标准BOM数据失败';
        }
    }
    function closeForm() {
        formOpen.value = false;
        dialogError.value = '';
    }
    function resetFilters() {
        Object.assign(query, {
            pageNum: 1, pageSize: 10, materialCode: '', materialName: '', parentMaterialCode: '',
            parentMaterialName: '', virtualPart: '', version: '', status: ''
        });
    }
    return {
        loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters
    };
}

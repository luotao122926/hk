import { computed, reactive, ref } from 'vue';
import { createConfig, deleteConfig, getConfig, listConfigs, refreshConfigCache, updateConfig, showError } from '@hk/core';
function createEmptyConfig() {
    return {
        configId: undefined,
        configName: '',
        configKey: '',
        configValue: '',
        configType: 'N',
        remark: ''
    };
}
export function useSystemConfigs() {
    const loading = ref(false);
    const saving = ref(false);
    const refreshing = ref(false);
    const errorMessage = ref('');
    const rows = ref([]);
    const total = ref(0);
    const formOpen = ref(false);
    const formTitle = ref('新增参数');
    const formModel = ref(createEmptyConfig());
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        configName: '',
        configKey: '',
        configType: '',
        beginTime: '',
        endTime: ''
    });
    const hasRows = computed(() => rows.value.length > 0);
    async function fetchConfigs() {
        loading.value = true;
        errorMessage.value = '';
        try {
            const response = await listConfigs(query);
            rows.value = response.rows || [];
            total.value = response.total || 0;
        }
        catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取参数配置失败';
            await showError(errorMessage.value);
        }
        finally {
            loading.value = false;
        }
    }
    function openCreateForm() {
        formTitle.value = '新增参数';
        formModel.value = createEmptyConfig();
        formOpen.value = true;
    }
    async function openEditForm(configId) {
        formTitle.value = '编辑参数';
        const response = await getConfig(configId);
        formModel.value = {
            ...createEmptyConfig(),
            ...response.data
        };
        formOpen.value = true;
    }
    async function submitForm(payload) {
        saving.value = true;
        errorMessage.value = '';
        try {
            if (!payload.configName?.trim()) {
                throw new Error('请输入参数名称');
            }
            if (!payload.configKey?.trim()) {
                throw new Error('请输入参数键名');
            }
            if (!payload.configValue?.trim()) {
                throw new Error('请输入参数键值');
            }
            if (payload.configId) {
                await updateConfig(payload);
            }
            else {
                await createConfig(payload);
            }
            formOpen.value = false;
            await fetchConfigs();
        }
        catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存参数失败';
            throw error;
        }
        finally {
            saving.value = false;
        }
    }
    async function removeConfig(configId) {
        await deleteConfig(configId);
        await fetchConfigs();
    }
    async function refreshCache() {
        refreshing.value = true;
        errorMessage.value = '';
        try {
            await refreshConfigCache();
        }
        catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '刷新参数缓存失败';
            await showError(errorMessage.value);
            throw error;
        }
        finally {
            refreshing.value = false;
        }
    }
    function closeForm() {
        formOpen.value = false;
    }
    function resetFilters() {
        query.pageNum = 1;
        query.pageSize = 10;
        query.configName = '';
        query.configKey = '';
        query.configType = '';
        query.beginTime = '';
        query.endTime = '';
    }
    return {
        loading,
        saving,
        refreshing,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        formOpen,
        formTitle,
        formModel,
        fetchConfigs,
        openCreateForm,
        openEditForm,
        submitForm,
        removeConfig,
        refreshCache,
        closeForm,
        resetFilters
    };
}

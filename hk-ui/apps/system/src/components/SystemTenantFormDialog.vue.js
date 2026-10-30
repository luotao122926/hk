import { computed, reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    id: undefined,
    tenantCode: '',
    tenantName: '',
    dataSourceKey: '',
    orderNum: 0,
    status: '0',
    remark: ''
});
const dataSourceSelectOptions = computed(() => props.dataSourceOptions.map((item) => ({
    value: item.dataSourceKey,
    label: item.dataSourceKey
})));
const statusOptions = [
    { value: '0', label: '启用' },
    { value: '1', label: '停用' }
];
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        tenantCode: '',
        tenantName: '',
        dataSourceKey: '',
        orderNum: 0,
        status: '0',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', { ...localModel });
}

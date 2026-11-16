import { computed, reactive, shallowRef, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    id: undefined,
    roleName: '',
    roleKey: '',
    tenantIds: []
});
const tenantSearch = shallowRef('');
watch(() => props.modelValue, (value) => {
    form.id = value.id;
    form.roleName = value.roleName || '';
    form.roleKey = value.roleKey || '';
    form.tenantIds = Array.isArray(value.tenantIds) ? [...value.tenantIds] : [];
    tenantSearch.value = '';
}, { immediate: true, deep: true });
const selectedTenantIds = computed(() => new Set((form.tenantIds || []).map(String)));
const selectedTenantCount = computed(() => form.tenantIds?.length || 0);
const enabledTenantIds = computed(() => props.tenantOptions
    .filter((tenant) => tenant.status === '0')
    .map((tenant) => tenant.id));
const allEnabledSelected = computed(() => enabledTenantIds.value.length > 0
    && enabledTenantIds.value.every((tenantId) => selectedTenantIds.value.has(String(tenantId))));
const filteredTenantOptions = computed(() => {
    const keyword = tenantSearch.value.trim().toLowerCase();
    if (!keyword) {
        return props.tenantOptions;
    }
    return props.tenantOptions.filter((tenant) => `${tenant.tenantName || ''} ${tenant.tenantCode || ''}`.toLowerCase().includes(keyword));
});
function toggleTenant(tenantId, checked) {
    const ids = form.tenantIds || [];
    form.tenantIds = checked
        ? [...ids.filter((id) => String(id) !== String(tenantId)), tenantId]
        : ids.filter((id) => String(id) !== String(tenantId));
}
function toggleAll(checked) {
    const disabledSelected = (form.tenantIds || []).filter((tenantId) => {
        const tenant = props.tenantOptions.find((item) => String(item.id) === String(tenantId));
        return tenant?.status !== '0';
    });
    form.tenantIds = checked ? [...disabledSelected, ...enabledTenantIds.value] : disabledSelected;
}
function submit() {
    emit('submit', {
        id: form.id,
        tenantIds: [...(form.tenantIds || [])]
    });
}

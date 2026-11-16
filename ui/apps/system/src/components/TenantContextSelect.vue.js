import { computed } from 'vue';
const props = defineProps();
const emit = defineEmits();
const options = computed(() => props.tenants.map((tenant) => ({
    value: tenant.id,
    label: `${tenant.tenantName} (${tenant.tenantCode})`
})));
function handleChange(value) {
    if (value == null || Array.isArray(value)) {
        return;
    }
    emit('change', value);
}

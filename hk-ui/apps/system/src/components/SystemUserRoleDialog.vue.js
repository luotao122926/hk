import { computed, ref, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const selectedRoleIds = ref([]);
watch(() => props.open, (open) => {
    if (open) {
        selectedRoleIds.value = props.roles.filter((item) => item.flag).map((item) => item.id);
    }
}, { immediate: true });
const availableRoles = computed(() => props.roles.filter((role) => String(role.status ?? '0') === '0'));
function handleToggle(roleId) {
    if (selectedRoleIds.value.includes(roleId)) {
        selectedRoleIds.value = selectedRoleIds.value.filter((item) => item !== roleId);
    }
    else {
        selectedRoleIds.value = [...selectedRoleIds.value, roleId];
    }
}
function handleSubmit() {
    emit('submit', selectedRoleIds.value);
}

import { computed, shallowRef, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const targetSystemId = shallowRef('');
const targetMenuId = shallowRef('');
const sourceSystemName = computed(() => props.systems.find((system) => String(system.id) === String(props.sourceSystemId))?.systemName || '-');
const canSubmit = computed(() => targetSystemId.value !== '' && targetMenuId.value !== '');
watch(() => props.open, (open) => {
    if (open) {
        targetSystemId.value = '';
        targetMenuId.value = '';
    }
});
function handleSystemChange(value) {
    const systemId = Array.isArray(value) ? null : value;
    targetSystemId.value = systemId ?? '';
    targetMenuId.value = '';
    emit('systemChange', systemId);
}
function handleSubmit() {
    if (!canSubmit.value) {
        return;
    }
    emit('submit', {
        targetSystemId: targetSystemId.value,
        targetMenuId: targetMenuId.value
    });
}

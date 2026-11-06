import { computed, ref, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const targetSystemId = ref('');
const sourceSystemName = computed(() => props.systems.find((system) => String(system.id) === String(props.sourceSystemId))?.systemName || '-');
const targetSystems = computed(() => props.systems.filter((system) => String(system.id) !== String(props.sourceSystemId)));
watch(() => props.open, (open) => {
    if (open) {
        targetSystemId.value = '';
    }
});
function handleSubmit() {
    if (targetSystemId.value !== '') {
        emit('submit', targetSystemId.value);
    }
}

import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    id: undefined,
    configName: '',
    configKey: '',
    configValue: '',
    configType: 'N',
    remark: ''
});
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        configName: '',
        configKey: '',
        configValue: '',
        configType: 'N',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', {
        ...localModel
    });
}

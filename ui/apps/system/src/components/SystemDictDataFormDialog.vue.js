import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    id: undefined,
    dictSort: 0,
    dictLabel: '',
    dictValue: '',
    dictType: '',
    cssClass: '',
    listClass: 'default',
    isDefault: 'N',
    status: '0',
    remark: ''
});
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        dictSort: 0,
        dictLabel: '',
        dictValue: '',
        dictType: '',
        cssClass: '',
        listClass: 'default',
        isDefault: 'N',
        status: '0',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', { ...localModel });
}

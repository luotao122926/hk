import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    id: undefined,
    noticeTitle: '',
    noticeType: '1',
    noticeContent: '',
    status: '0'
});
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        noticeTitle: '',
        noticeType: '1',
        noticeContent: '',
        status: '0',
        ...value
    });
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', {
        ...localModel
    });
}

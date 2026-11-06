import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    id: undefined,
    parentId: 0,
    deptName: '',
    orderNum: 0,
    leader: '',
    phone: '',
    email: '',
    status: '0'
});
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        parentId: 0,
        deptName: '',
        orderNum: 0,
        leader: '',
        phone: '',
        email: '',
        status: '0',
        ...value
    });
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', {
        ...localModel
    });
}

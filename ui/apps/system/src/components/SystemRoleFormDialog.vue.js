import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    id: undefined,
    roleName: '',
    roleKey: '',
    roleSort: 0,
    status: '0',
    remark: ''
});
watch(() => props.modelValue, (value) => {
    form.id = value.id;
    form.roleName = value.roleName || '';
    form.roleKey = value.roleKey || '';
    form.roleSort = value.roleSort ?? 0;
    form.status = value.status || '0';
    form.remark = value.remark || '';
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', {
        ...form,
        roleName: form.roleName.trim(),
        roleKey: form.roleKey.trim(),
        remark: form.remark?.trim()
    });
}

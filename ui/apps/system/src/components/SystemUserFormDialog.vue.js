import { computed, reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    id: undefined,
    deptId: undefined,
    userName: '',
    userType: '00',
    nickName: '',
    password: '',
    phonenumber: '',
    email: '',
    sex: '0',
    status: '0',
    remark: '',
    postIds: [],
    roleIds: []
});
function applyModel(payload) {
    form.id = payload.id;
    form.deptId = payload.deptId;
    form.userName = payload.userName || '';
    form.userType = payload.userType || '00';
    form.nickName = payload.nickName || '';
    form.password = payload.password || '';
    form.phonenumber = payload.phonenumber || '';
    form.email = payload.email || '';
    form.sex = payload.sex || '0';
    form.status = payload.status || '0';
    form.remark = payload.remark || '';
    form.postIds = Array.isArray(payload.postIds) ? [...payload.postIds] : [];
    form.roleIds = Array.isArray(payload.roleIds) ? [...payload.roleIds] : [];
}
watch(() => props.modelValue, (value) => applyModel(value), { immediate: true, deep: true });
const flattenedDeptOptions = computed(() => {
    const items = [];
    function walk(nodes, prefix = '') {
        nodes.forEach((node) => {
            const label = prefix ? `${prefix} / ${node.label}` : node.label;
            items.push({ id: node.id, label });
            if (node.children?.length) {
                walk(node.children, label);
            }
        });
    }
    walk(props.deptOptions);
    return items;
});
const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)));
function canShowField(...codes) {
    return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code));
}
function handleSubmit() {
    emit('submit', {
        ...form,
        userName: form.userName?.trim(),
        nickName: form.nickName?.trim(),
        phonenumber: form.phonenumber?.trim(),
        email: form.email?.trim(),
        remark: form.remark?.trim()
    });
}

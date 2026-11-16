import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    id: undefined,
    systemCode: '',
    systemName: '',
    systemType: '1',
    icon: '',
    path: '',
    orderNum: 0,
    status: '0',
    menuIds: [],
    remark: ''
});
const localCheckedKeys = reactive([]);
watch(() => props.modelValue, (value) => {
    Object.assign(form, {
        id: undefined,
        systemCode: '',
        systemName: '',
        systemType: '1',
        icon: '',
        path: '',
        orderNum: 0,
        status: '0',
        menuIds: [],
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
watch(() => props.checkedKeys, (value) => {
    localCheckedKeys.splice(0, localCheckedKeys.length, ...value.map(String));
}, { immediate: true, deep: true });
function collectKeys(node, keys = []) {
    keys.push(String(node.id));
    for (const child of node.children || []) {
        collectKeys(child, keys);
    }
    return keys;
}
function toggleNode(node, checked) {
    const next = new Set(localCheckedKeys);
    for (const key of collectKeys(node)) {
        if (checked) {
            next.add(key);
        }
        else {
            next.delete(key);
        }
    }
    localCheckedKeys.splice(0, localCheckedKeys.length, ...next);
}
function extractMenuIds() {
    return localCheckedKeys
        .filter((key) => key.startsWith('menu:'))
        .map((key) => key.replace(/^menu:/, ''));
}
function handleSubmit() {
    emit('submit', {
        ...form,
        systemCode: form.systemCode.trim(),
        systemName: form.systemName.trim(),
        icon: form.icon?.trim(),
        path: form.path?.trim(),
        remark: form.remark?.trim(),
        menuIds: extractMenuIds()
    });
}

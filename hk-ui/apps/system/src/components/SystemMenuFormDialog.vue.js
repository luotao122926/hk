import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    id: undefined,
    systemId: '',
    parentId: 0,
    menuName: '',
    icon: '',
    orderNum: 0,
    isFrame: '1',
    path: '',
    isCache: '0',
    visible: '0',
    status: '0',
    remark: ''
});
const localPageCheckedKeys = reactive([]);
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        systemId: '',
        parentId: 0,
        menuName: '',
        icon: '',
        orderNum: 0,
        isFrame: '1',
        path: '',
        isCache: '0',
        visible: '0',
        status: '0',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
watch(() => props.pageCheckedKeys, (value) => {
    localPageCheckedKeys.splice(0, localPageCheckedKeys.length, ...value.map(String));
}, { immediate: true, deep: true });
function collectKeys(node, keys = []) {
    keys.push(String(node.id));
    for (const child of node.children || []) {
        collectKeys(child, keys);
    }
    return keys;
}
function togglePageNode(node, checked) {
    const next = new Set(localPageCheckedKeys);
    for (const key of collectKeys(node)) {
        if (checked) {
            next.add(key);
        }
        else {
            next.delete(key);
        }
    }
    localPageCheckedKeys.splice(0, localPageCheckedKeys.length, ...next);
}
function extractPageIds() {
    return localPageCheckedKeys
        .filter((key) => key.startsWith('page:'))
        .map((key) => key.replace(/^page:/, ''));
}
function handleSubmit() {
    emit('submit', {
        ...localModel,
        menuName: localModel.menuName.trim(),
        path: localModel.path?.trim(),
        remark: localModel.remark?.trim(),
        pageIds: extractPageIds()
    });
}

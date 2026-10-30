import { DataPermissionOperator, DataPermissionValueType, DeptDataScope } from '@hk/core';
import { computed, shallowRef } from 'vue';
const props = defineProps();
const emit = defineEmits();
const initialPage = props.modelValue.columns[0]?.pageId;
const selectedPage = shallowRef(props.metadata.pages.some(page => String(page.id) === String(initialPage))
    ? String(initialPage) : null);
const pageOptions = computed(() => props.metadata.pages.map(item => ({
    value: String(item.id),
    label: item.pageName
})));
const canAddCondition = computed(() => props.metadata.columns.some(item => String(item.pageId) === String(selectedPage.value)));
const departments = computed(() => {
    const result = [];
    function walk(nodes, prefix = '') {
        nodes.forEach(node => {
            const label = prefix ? prefix + ' / ' + node.label : node.label;
            result.push({ value: node.id, label });
            walk(node.children || [], label);
        });
    }
    walk(props.deptOptions);
    return result;
});
const scopeOptions = computed(() => [
    { value: DeptDataScope.ALL, label: '全部数据' }, { value: DeptDataScope.CUSTOM, label: '自定义部门' },
    { value: DeptDataScope.DEPT, label: '本部门' }, { value: DeptDataScope.DEPT_AND_CHILD, label: '本部门及下级' },
    { value: DeptDataScope.SELF, label: '仅本人' }
]);
function update(patch) {
    emit('update:modelValue', { ...props.modelValue, ...patch });
}
function updateScope(value) {
    const scope = Object.values(DeptDataScope).find(item => item === value);
    if (!scope) {
        return;
    }
    update(scope === DeptDataScope.CUSTOM ? { dataScope: scope } : { dataScope: scope, deptIds: [], includeChildren: false });
}
function updateCondition(index, condition) {
    const columns = [...props.modelValue.columns];
    columns[index] = condition;
    update({ columns });
}
function addCondition() {
    update({
        columns: [...props.modelValue.columns, {
                pageId: selectedPage.value || undefined,
                operator: DataPermissionOperator.EQ,
                valueType: DataPermissionValueType.FIXED,
                valueContent: [],
                valueLabels: []
            }]
    });
}

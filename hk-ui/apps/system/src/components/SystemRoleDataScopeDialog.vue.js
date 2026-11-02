import { DataPermissionOperator, DataPermissionValueType, DeptDataScope } from '@hk/core';
import { computed, ref, shallowRef, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const draft = ref([]);
const selected = shallowRef(null);
const localError = shallowRef('');
watch(() => props.rules, value => {
    draft.value = JSON.parse(JSON.stringify(value));
    selected.value = value.length ? 0 : null;
    localError.value = '';
}, { immediate: true });
const ruleOptions = computed(() => draft.value.map((rule, index) => ({
    value: index,
    label: rule.scopeName || '未命名规则'
})));
function addRule() {
    draft.value.push({
        scopeName: '',
        dataScope: DeptDataScope.SELF,
        deptIds: [],
        includeChildren: false,
        status: '0',
        columns: []
    });
    selected.value = draft.value.length - 1;
}
function removeRule() {
    if (selected.value == null || !window.confirm('移除此权限规则？保存后生效。')) {
        return;
    }
    draft.value.splice(selected.value, 1);
    selected.value = draft.value.length ? Math.min(selected.value, draft.value.length - 1) : null;
}
function submit() {
    localError.value = '';
    for (const rule of draft.value) {
        if (!rule.scopeName.trim() || !Object.values(DeptDataScope).some(scope => scope === rule.dataScope)
            || (rule.dataScope === DeptDataScope.CUSTOM && !rule.deptIds.length)) {
            localError.value = '请填写每条权限名称并选择有效部门范围；自定义范围必须选择部门';
            return;
        }
        for (const condition of rule.columns) {
            if (!props.metadata.pages.some(page => String(page.id) === String(condition.pageId))
                || !props.metadata.columns.some(column => String(column.pageId) === String(condition.pageId)
                    && String(column.id) === String(condition.columnId))) {
                localError.value = '规则中的页面已无角色授权，或字段已失效、不支持过滤，请重新选择或明确移除条件后保存';
                return;
            }
            if (!condition.pageId || !condition.columnId || !condition.operator
                || (condition.valueType === DataPermissionValueType.FIXED && !new Set([DataPermissionOperator.IS_NULL, DataPermissionOperator.IS_NOT_NULL]).has(condition.operator)
                    && (!condition.valueContent.length || condition.valueContent.some(value => !value.trim())))) {
                localError.value = '请补齐页面、字段、运算符及过滤值';
                return;
            }
        }
    }
    if (!draft.value.length && !window.confirm('取消全部数据授权后，受保护接口将拒绝访问，是否保存？')) {
        return;
    }
    emit('submit', draft.value.map(rule => ({
        ...rule,
        columns: rule.columns.map((condition, orderNum) => ({ ...condition, orderNum }))
    })));
}

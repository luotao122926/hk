import { DataPermissionOperator, DataPermissionValueType, DataType } from '@hk/core';
import { computed } from 'vue';
import { useDataScopeConditionOptions } from '../composables/useDataScopeConditionOptions';
const props = defineProps();
const emit = defineEmits();
const column = computed(() => props.metadata.columns.find(item => String(item.pageId) === String(props.modelValue.pageId)
    && String(item.id) === String(props.modelValue.columnId)));
const unavailable = computed(() => Boolean(props.modelValue.pageId)
    && (!props.metadata.pages.some(page => String(page.id) === String(props.modelValue.pageId))
        || Boolean(props.modelValue.columnId) && !column.value));
const pageOptions = computed(() => props.metadata.pages.map(item => ({
    value: String(item.id),
    label: item.pageName
})));
const columnOptions = computed(() => props.metadata.columns.filter(item => String(item.pageId) === String(props.modelValue.pageId))
    .map(item => ({ value: String(item.id), label: item.columnName })));
const selectedPageId = computed(() => pageOptions.value.some(page => page.value === String(props.modelValue.pageId))
    ? String(props.modelValue.pageId) : null);
const selectedColumnId = computed(() => column.value ? String(column.value.id) : null);
const { options, loading, hasMore, optionError, loadMore, reload } = useDataScopeConditionOptions(props);
const multi = computed(() => new Set([DataPermissionOperator.IN, DataPermissionOperator.NOT_IN]).has(props.modelValue.operator));
const noValue = computed(() => new Set([DataPermissionOperator.IS_NULL, DataPermissionOperator.IS_NOT_NULL]).has(props.modelValue.operator));
const dataType = computed(() => column.value?.dataType || props.modelValue.dataType || DataType.STRING);
const usesOptions = computed(() => new Set([DataType.ENUM, DataType.API, DataType.BOOLEAN]).has(dataType.value));
const isDate = computed(() => new Set([DataType.DATE, DataType.DATETIME]).has(dataType.value) && !multi.value);
const operators = computed(() => {
    const all = [
        { value: DataPermissionOperator.EQ, label: '等于' }, {
            value: DataPermissionOperator.NE,
            label: '不等于'
        }, { value: DataPermissionOperator.IN, label: '属于' }, { value: DataPermissionOperator.NOT_IN, label: '不属于' },
        { value: DataPermissionOperator.GT, label: '大于' }, {
            value: DataPermissionOperator.GE,
            label: '大于等于'
        }, { value: DataPermissionOperator.LT, label: '小于' }, { value: DataPermissionOperator.LE, label: '小于等于' },
        { value: DataPermissionOperator.BETWEEN, label: '区间' }, {
            value: DataPermissionOperator.LIKE,
            label: '模糊匹配'
        }, { value: DataPermissionOperator.IS_NULL, label: '为空' }, {
            value: DataPermissionOperator.IS_NOT_NULL,
            label: '非空'
        }
    ];
    return all.filter(item => item.value === DataPermissionOperator.LIKE ? dataType.value === DataType.STRING
        : new Set([DataPermissionOperator.GT, DataPermissionOperator.GE, DataPermissionOperator.LT, DataPermissionOperator.LE, DataPermissionOperator.BETWEEN]).has(item.value) ? new Set([DataType.NUMBER, DataType.DATE, DataType.DATETIME]).has(dataType.value) : true);
});
const valueTypes = computed(() => [
    { value: DataPermissionValueType.FIXED, label: '固定值' },
    ...(new Set([DataType.NUMBER, DataType.API]).has(dataType.value) ? [{
            value: DataPermissionValueType.CURRENT_USER,
            label: '当前用户'
        }, { value: DataPermissionValueType.CURRENT_DEPT, label: '当前部门' }] : [])
]);
const selectedValues = computed(() => multi.value ? props.modelValue.valueContent : props.modelValue.valueContent[0] || null);
const textValue = computed(() => props.modelValue.valueContent.join(multi.value ? ',' : ''));
function update(patch) {
    emit('update:modelValue', { ...props.modelValue, ...patch });
}
function selectPage(value) {
    if (props.modelValue.columnId && !window.confirm('切换页面将清空当前条件，是否继续？')) {
        return;
    }
    update({
        pageId: value ? String(value) : undefined,
        columnId: undefined,
        valueContent: [],
        valueLabels: [],
        operator: DataPermissionOperator.EQ,
        valueType: DataPermissionValueType.FIXED
    });
}
function selectColumn(value) {
    const selected = props.metadata.columns.find(item => String(item.id) === String(value));
    update({
        columnId: value ? String(value) : undefined,
        fieldCode: selected?.columnCode,
        dataType: selected?.dataType,
        dataSource: selected?.dataSource,
        columnLabel: selected?.columnName,
        operator: DataPermissionOperator.EQ,
        valueType: DataPermissionValueType.FIXED,
        valueContent: [],
        valueLabels: []
    });
}
function setValues(value) {
    const values = (Array.isArray(value) ? value : value == null || value === '' ? [] : [value]).map(String);
    update({
        valueContent: values,
        valueLabels: values.map(item => options.value.find(option => String(option.value) === item)?.label || item)
    });
}
function setValueAt(index, value) {
    const values = [...props.modelValue.valueContent];
    values[index] = value == null ? '' : String(value);
    update({ valueContent: values });
}

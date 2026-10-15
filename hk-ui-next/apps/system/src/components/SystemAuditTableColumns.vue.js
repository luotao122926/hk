import { computed } from 'vue';
import { formatDisplayTime } from '@hk/core';
const props = withDefaults(defineProps(), {
    fields: () => ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark'],
    row: () => ({})
});
const definitions = {
    createBy: { code: 'createBy', label: '创建人' },
    createTime: { code: 'createTime', label: '创建时间' },
    updateBy: { code: 'updateBy', label: '更新人' },
    updateTime: { code: 'updateTime', label: '更新时间' },
    remark: { code: 'remark', label: '备注' }
};
const baseFieldOrder = ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark'];
const columns = computed(() => baseFieldOrder
    .filter(field => props.fields.includes(field))
    .map(field => definitions[field]));
function displayValue(code) {
    const value = props.row[code];
    if (code === 'createTime' || code === 'updateTime') {
        return formatDisplayTime(value);
    }
    return value === undefined || value === null || value === '' ? '-' : value;
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    fields: () => ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark'],
    row: () => ({})
};
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
for (const [column] of __VLS_getVForSourceType((__VLS_ctx.columns))) {
    (column.code);
    // @ts-ignore
    [columns,];
    if (__VLS_ctx.mode === 'header') {
        // @ts-ignore
        [mode,];
        __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
            'data-column-code': (column.code),
            ...{ class: "system-base-column" },
        });
        (column.label);
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
            ...{ class: "system-base-column" },
        });
        (__VLS_ctx.displayValue(column.code));
        // @ts-ignore
        [displayValue,];
    }
}
/** @type {__VLS_StyleScopedClasses['system-base-column']} */ ;
/** @type {__VLS_StyleScopedClasses['system-base-column']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

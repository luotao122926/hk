/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
const props = withDefaults(defineProps(), { permissions: () => ({}), prefix: '' });
const visible = computed(() => props.fields.filter(node => props.permissions[props.prefix + node.field.key] !== 'HIDDEN'));
function value(node) {
    const data = node.displayValue;
    if (data == null || data === '') {
        return '-';
    }
    if (Array.isArray(data)) {
        return data.map(String).join('、');
    }
    return String(data);
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = { permissions: () => ({}), prefix: '' };
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.dl, __VLS_elements.dl)({
    ...{ class: "workflow-data-detail" },
});
for (const [node] of __VLS_getVForSourceType((__VLS_ctx.visible))) {
    // @ts-ignore
    [visible,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        key: (node.field.key),
        ...{ class: "workflow-data-detail__field" },
        ...{ class: ({ 'workflow-data-detail__field--wide': node.nodeType !== 'FIELD' }) },
    });
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    (node.field.label);
    if (node.nodeType === 'OBJECT') {
        __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
        const __VLS_0 = {}.WorkflowDataDetail;
        /** @type {[typeof __VLS_components.WorkflowDataDetail, ]} */ ;
        // @ts-ignore
        WorkflowDataDetail;
        // @ts-ignore
        const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
            fields: (node.children),
            permissions: (__VLS_ctx.permissions),
            prefix: (__VLS_ctx.prefix + node.field.key + '.'),
        }));
        const __VLS_2 = __VLS_1({
            fields: (node.children),
            permissions: (__VLS_ctx.permissions),
            prefix: (__VLS_ctx.prefix + node.field.key + '.'),
        }, ...__VLS_functionalComponentArgsRest(__VLS_1));
        // @ts-ignore
        [permissions, prefix,];
    }
    else if (node.nodeType === 'DATASET') {
        __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({
            ...{ class: "workflow-data-detail__dataset" },
        });
        __VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({});
        __VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
        __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
        for (const [field] of __VLS_getVForSourceType((node.field.children.filter(field => __VLS_ctx.permissions[__VLS_ctx.prefix + node.field.key + '.' + field.key] !== 'HIDDEN')))) {
            // @ts-ignore
            [permissions, prefix,];
            __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
                key: (field.key),
            });
            (field.label);
        }
        __VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
        for (const [row, index] of __VLS_getVForSourceType((node.children))) {
            __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
                key: (index),
            });
            for (const [cell] of __VLS_getVForSourceType((row.children.filter(cell => __VLS_ctx.permissions[__VLS_ctx.prefix + node.field.key + '.' + cell.field.key] !== 'HIDDEN')))) {
                // @ts-ignore
                [permissions, prefix,];
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
                    key: (cell.field.key),
                });
                if (cell.nodeType !== 'FIELD') {
                    const __VLS_5 = {}.WorkflowDataDetail;
                    /** @type {[typeof __VLS_components.WorkflowDataDetail, ]} */ ;
                    // @ts-ignore
                    WorkflowDataDetail;
                    // @ts-ignore
                    const __VLS_6 = __VLS_asFunctionalComponent(__VLS_5, new __VLS_5({
                        fields: ([cell]),
                        permissions: (__VLS_ctx.permissions),
                        prefix: (__VLS_ctx.prefix + node.field.key + '.'),
                    }));
                    const __VLS_7 = __VLS_6({
                        fields: ([cell]),
                        permissions: (__VLS_ctx.permissions),
                        prefix: (__VLS_ctx.prefix + node.field.key + '.'),
                    }, ...__VLS_functionalComponentArgsRest(__VLS_6));
                    // @ts-ignore
                    [permissions, prefix,];
                }
                else {
                    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                    (__VLS_ctx.value(cell));
                    // @ts-ignore
                    [value,];
                }
            }
        }
        if (!node.children.length) {
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
                ...{ class: "workflow-data-detail__empty" },
            });
        }
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
        (__VLS_ctx.value(node));
        // @ts-ignore
        [value,];
    }
}
/** @type {__VLS_StyleScopedClasses['workflow-data-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-data-detail__field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-data-detail__field--wide']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-data-detail__dataset']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-data-detail__empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

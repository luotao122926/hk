/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {formatDisplayTime} from '@hk/core';

const __VLS_props = defineProps();
const emit = defineEmits();
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['dialog-header']} */
;
/** @type {__VLS_StyleScopedClasses['field']} */
;
/** @type {__VLS_StyleScopedClasses['field']} */
;
/** @type {__VLS_StyleScopedClasses['stat']} */
;
/** @type {__VLS_StyleScopedClasses['table']} */
;
/** @type {__VLS_StyleScopedClasses['table']} */
;
/** @type {__VLS_StyleScopedClasses['table']} */
;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "dialog-mask"},
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{class: "dialog-card"},
    });
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{class: "dialog-header"},
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "dialog-eyebrow"},
    });
    __VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
    (__VLS_ctx.title);
    // @ts-ignore
    [title,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            }
        },
        ...{class: "dialog-close"},
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "toolbar"},
    });
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onInput: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('updateSearchValue', $event.target.value);
                // @ts-ignore
                [emit,];
            }
        },
        ...{
            onKeyup: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('query');
                // @ts-ignore
                [emit,];
            }
        },
        value: (__VLS_ctx.searchValue),
        placeholder: "请输入关键字",
        type: "text",
    });
    // @ts-ignore
    [searchValue,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "actions"},
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('query');
                // @ts-ignore
                [emit,];
            }
        },
        disabled: (__VLS_ctx.loading),
        ...{class: "btn"},
    });
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '查询中...' : '查询');
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('reset');
                // @ts-ignore
                [emit,];
            }
        },
        ...{class: "btn btn--plain"},
    });
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "stat"},
    });
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    (__VLS_ctx.total);
    // @ts-ignore
    [total,];
    if (__VLS_ctx.errorMessage) {
        // @ts-ignore
        [errorMessage,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{class: "error"},
        });
        (__VLS_ctx.errorMessage);
        // @ts-ignore
        [errorMessage,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "table-wrap"},
    });
    __VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
        ...{class: "table"},
    });
    __VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
    __VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
    for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
        // @ts-ignore
        [rows,];
        __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
            key: (`${row.userId}-${row.readTime}`),
        });
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.userName || '-');
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.nickName || '-');
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.deptName || '-');
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.phonenumber || '-');
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (__VLS_ctx.formatDisplayTime(row.readTime));
        // @ts-ignore
        [formatDisplayTime,];
    }
    if (!__VLS_ctx.rows.length && !__VLS_ctx.loading) {
        // @ts-ignore
        [loading, rows,];
        __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
            ...{class: "empty"},
            colspan: "5",
        });
    }
}
/** @type {__VLS_StyleScopedClasses['dialog-mask']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-card']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-header']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-eyebrow']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-close']} */
;
/** @type {__VLS_StyleScopedClasses['toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['field']} */
;
/** @type {__VLS_StyleScopedClasses['actions']} */
;
/** @type {__VLS_StyleScopedClasses['btn']} */
;
/** @type {__VLS_StyleScopedClasses['btn']} */
;
/** @type {__VLS_StyleScopedClasses['btn--plain']} */
;
/** @type {__VLS_StyleScopedClasses['stat']} */
;
/** @type {__VLS_StyleScopedClasses['error']} */
;
/** @type {__VLS_StyleScopedClasses['table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['table']} */
;
/** @type {__VLS_StyleScopedClasses['empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, ref, watch} from 'vue';
import SystemDialog from './SystemDialog.vue';

const props = defineProps();
const emit = defineEmits();
const keyword = ref('');
const draftCodes = ref([]);
const visibleFields = computed(() => {
    const value = keyword.value.trim().toLowerCase();
    if (!value) {
        return props.fields;
    }
    return props.fields.filter(field => field.label.toLowerCase().includes(value) || field.code.toLowerCase().includes(value));
});
watch(() => props.open, (open) => {
    if (!open) {
        return;
    }
    keyword.value = '';
    draftCodes.value = [...props.selectedCodes];
}, {immediate: true});

function toggle(code) {
    draftCodes.value = draftCodes.value.includes(code)
        ? draftCodes.value.filter(item => item !== code)
        : [...draftCodes.value, code];
}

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
/** @type {__VLS_StyleScopedClasses['query-field-dialog__search']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__search']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__check']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__list']} */
;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    confirmText: "确定",
    title: "查询字段设置",
    width: "min(620px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    confirmText: "确定",
    title: "查询字段设置",
    width: "min(620px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({close: {}},
    {
        onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [open, emit,];
        }
    });
const __VLS_6 = ({submit: {}},
    {
        onSubmit: (...[$event]) => {
            __VLS_ctx.emit('confirm', __VLS_ctx.draftCodes);
            // @ts-ignore
            [emit, draftCodes,];
        }
    });
var __VLS_7 = {};
const {default: __VLS_8} = __VLS_2.slots;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "query-field-dialog"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "query-field-dialog__search"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    placeholder: "输入字段名称或编码",
    type: "search",
});
(__VLS_ctx.keyword);
// @ts-ignore
[keyword,];
if (__VLS_ctx.visibleFields.length) {
    // @ts-ignore
    [visibleFields,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "query-field-dialog__list"},
    });
    for (const [field] of __VLS_getVForSourceType((__VLS_ctx.visibleFields))) {
        // @ts-ignore
        [visibleFields,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.visibleFields.length))
                        return;
                    __VLS_ctx.toggle(field.code);
                    // @ts-ignore
                    [toggle,];
                }
            },
            key: (field.code),
            'aria-pressed': (__VLS_ctx.draftCodes.includes(field.code)),
            ...{class: "query-field-dialog__item"},
            type: "button",
        });
        // @ts-ignore
        [draftCodes,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            'aria-hidden': "true",
            ...{class: "query-field-dialog__check"},
        });
        (__VLS_ctx.draftCodes.includes(field.code) ? '✓' : '');
        // @ts-ignore
        [draftCodes,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        (field.label);
        __VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
        (field.code);
    }
} else {
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "query-field-dialog__empty"},
    });
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['query-field-dialog']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__search']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__list']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__check']} */
;
/** @type {__VLS_StyleScopedClasses['query-field-dialog__empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

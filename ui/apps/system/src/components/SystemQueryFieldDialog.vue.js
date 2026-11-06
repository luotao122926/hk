/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {computed, ref, watch} from 'vue';
import SystemDialog from './SystemDialog.vue';

const {defineProps, defineEmits,} = {};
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

const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(visibleFields, {});
// @ts-ignore
__VLS_withDotValue(draftCodes, {});
void {};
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
const __VLS_0 = SystemDialog || SystemDialog;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{'onClose': {}}, ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    confirmText: "确定",
    title: "查询字段设置",
    width: "min(620px, 100%)",
}));
const __VLS_2 = __VLS_1({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    confirmText: "确定",
    title: "查询字段设置",
    width: "min(620px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.close} */
    onClose: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('close'));
            // @ts-ignore
            [open, emit,];
        },
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.submit} */
    onSubmit: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('confirm', draftCodes.value));
            // @ts-ignore
            [emit, draftCodes,];
        },
};
void __VLS_7;
const {default: __VLS_8} = __VLS_nonNull(__VLS_3.slots);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "query-field-dialog"},
});
/** @type {__VLS_StyleScopedClasses['query-field-dialog']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "query-field-dialog__search"},
});
/** @type {__VLS_StyleScopedClasses['query-field-dialog__search']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    placeholder: "输入字段名称或编码",
    type: "search",
});
(__VLS_unwrap(keyword, {}));
if (visibleFields.value.length) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "query-field-dialog__list"},
    });
    /** @type {__VLS_StyleScopedClasses['query-field-dialog__list']} */
    ;
    const __VLS_9 = __VLS_tryAsConstant((visibleFields.value));
    for (const [field] of __VLS_vFor(__VLS_nonNull(__VLS_9))) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
            ...{
                onClick: // @ts-ignore
                    (...[$event]) => {
                        void $event;
                        if (!(visibleFields.value.length))
                            throw 0;
                        return (toggle(field.code));
                        // @ts-ignore
                        [keyword, visibleFields, visibleFields,];
                    }
            },
            key: (field.code),
            'aria-pressed': (draftCodes.value.includes(field.code)),
            ...{class: "query-field-dialog__item"},
            type: "button",
        });
        /** @type {__VLS_StyleScopedClasses['query-field-dialog__item']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            'aria-hidden': "true",
            ...{class: "query-field-dialog__check"},
        });
        /** @type {__VLS_StyleScopedClasses['query-field-dialog__check']} */
        ;
        (draftCodes.value.includes(field.code) ? '✓' : '');
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
        __VLS_asFunctionalElement1(__VLS_intrinsics.strong, __VLS_intrinsics.strong)({});
        (field.label);
        __VLS_asFunctionalElement1(__VLS_intrinsics.small, __VLS_intrinsics.small)({});
        (field.code);
        // @ts-ignore
        [draftCodes, draftCodes,];
    }
} else {
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
        ...{class: "query-field-dialog__empty"},
    });
    /** @type {__VLS_StyleScopedClasses['query-field-dialog__empty']} */
    ;
}
// @ts-ignore
[];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

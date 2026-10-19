/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemDialog from '../../../system/src/components/SystemDialog.vue';

const __VLS_props = withDefaults(defineProps(), {
    errorMessage: '',
    width: 'min(760px, 100%)'
});
const emit = defineEmits();
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    errorMessage: '',
    width: 'min(760px, 100%)'
};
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
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    eyebrow: (__VLS_ctx.eyebrow),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    width: (__VLS_ctx.width),
}));
const __VLS_1 = __VLS_0({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    eyebrow: (__VLS_ctx.eyebrow),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    width: (__VLS_ctx.width),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({close: {}},
    {
        onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [eyebrow, loading, open, title, width, emit,];
        }
    });
const __VLS_6 = ({submit: {}},
    {
        onSubmit: (...[$event]) => {
            __VLS_ctx.emit('submit');
            // @ts-ignore
            [emit,];
        }
    });
var __VLS_7 = {};
const {default: __VLS_8} = __VLS_2.slots;
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "system-dialog-error"},
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-slot"},
});
var __VLS_9 = {};
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-slot']} */
;
// @ts-ignore
var __VLS_10 = __VLS_9;
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};

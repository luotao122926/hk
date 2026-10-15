/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemButton from './SystemButton.vue';
const __VLS_props = defineProps();
const emit = defineEmits();
function close() {
    emit('close');
}
function submit() {
    emit('submit');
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
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-footer']} */ ;
const __VLS_0 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */ ;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const { default: __VLS_4 } = __VLS_3.slots;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-dialog-mask" },
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{ style: ({ width: __VLS_ctx.width || 'min(720px, 100%)' }) },
        ...{ class: "system-dialog-panel" },
    });
    // @ts-ignore
    [width,];
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{ class: "system-dialog-header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    if (__VLS_ctx.eyebrow) {
        // @ts-ignore
        [eyebrow,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "system-dialog-eyebrow" },
        });
        (__VLS_ctx.eyebrow);
        // @ts-ignore
        [eyebrow,];
    }
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
        ...{ class: "system-dialog-title" },
    });
    (__VLS_ctx.title);
    // @ts-ignore
    [title,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.close) },
        'aria-label': "关闭",
        ...{ class: "system-dialog-close" },
        type: "button",
    });
    // @ts-ignore
    [close,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-dialog-body" },
    });
    var __VLS_5 = {};
    __VLS_asFunctionalElement(__VLS_elements.footer, __VLS_elements.footer)({
        ...{ class: "system-dialog-footer" },
    });
    if (__VLS_ctx.statusText) {
        // @ts-ignore
        [statusText,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "system-dialog-status" },
        });
        (__VLS_ctx.statusText);
        // @ts-ignore
        [statusText,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-dialog-actions" },
    });
    var __VLS_7 = {
        close: (__VLS_ctx.close),
        submit: (__VLS_ctx.submit),
    };
    // @ts-ignore
    [close, submit,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_9 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_10 = __VLS_9({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_9));
    let __VLS_12;
    let __VLS_13;
    const __VLS_14 = ({ click: {} },
        { onClick: (__VLS_ctx.close) });
    const { default: __VLS_15 } = __VLS_11.slots;
    // @ts-ignore
    [close,];
    (__VLS_ctx.cancelText || '取消');
    // @ts-ignore
    [cancelText,];
    var __VLS_11;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_16 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_17 = __VLS_16({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_16));
    let __VLS_19;
    let __VLS_20;
    const __VLS_21 = ({ click: {} },
        { onClick: (__VLS_ctx.submit) });
    const { default: __VLS_22 } = __VLS_18.slots;
    // @ts-ignore
    [submit, loading,];
    (__VLS_ctx.loading ? '保存中...' : __VLS_ctx.confirmText || '保存');
    // @ts-ignore
    [loading, confirmText,];
    var __VLS_18;
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-footer']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-status']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-actions']} */ ;
// @ts-ignore
var __VLS_6 = __VLS_5, __VLS_8 = __VLS_7;
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
const __VLS_export = {};
export default {};

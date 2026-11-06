/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import SystemButton from './SystemButton.vue';

const {defineProps, defineEmits,} = {};
const __VLS_props = defineProps();
const emit = defineEmits();

function close() {
    emit('close');
}

function submit() {
    emit('submit');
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
void {};
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-close']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-actions']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-mask']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-header']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-body']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-footer']} */
;
let __VLS_0;
/** @ts-ignore @type { | typeof __VLS_components.Teleport | typeof __VLS_components.Teleport} */
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_5} = __VLS_nonNull(__VLS_3.slots);
if (__VLS_ctx.open) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-dialog-mask"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-mask']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
        ...{style: ({width: __VLS_ctx.width || 'min(720px, 100%)'})},
        ...{class: "system-dialog-panel"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-panel']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.header, __VLS_intrinsics.header)({
        ...{class: "system-dialog-header"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-header']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({});
    if (__VLS_ctx.eyebrow) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
            ...{class: "system-dialog-eyebrow"},
        });
        /** @type {__VLS_StyleScopedClasses['system-dialog-eyebrow']} */
        ;
        (__VLS_ctx.eyebrow);
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.h2, __VLS_intrinsics.h2)({
        ...{class: "system-dialog-title"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-title']} */
    ;
    (__VLS_ctx.title);
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (close)},
        'aria-label': "关闭",
        ...{class: "system-dialog-close"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-close']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-dialog-body"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-body']} */
    ;
    var __VLS_6 = {};
    __VLS_asFunctionalElement1(__VLS_intrinsics.footer, __VLS_intrinsics.footer)({
        ...{class: "system-dialog-footer"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-footer']} */
    ;
    if (__VLS_ctx.statusText) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            ...{class: "system-dialog-status"},
        });
        /** @type {__VLS_StyleScopedClasses['system-dialog-status']} */
        ;
        (__VLS_ctx.statusText);
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-dialog-actions"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dialog-actions']} */
    ;
    var __VLS_8 = {
        close: (close),
        submit: (submit),
    };
    const __VLS_10 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_11 = __VLS_asFunctionalComponent1(__VLS_10, new __VLS_10({
        // @ts-ignore
        ...{'onClick': {}}, size: "dialog", variant: "ghost",
    }));
    const __VLS_12 = __VLS_11({
        ...{'onClick': {}},
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_11));
    let __VLS_15;
    const __VLS_16 = {
        /** @type {typeof __VLS_15.click} */
        onClick: (close),
    };
    void __VLS_16;
    const {default: __VLS_17} = __VLS_nonNull(__VLS_13.slots);
    (__VLS_ctx.cancelText || '取消');
    // @ts-ignore
    [open, width, eyebrow, eyebrow, title, statusText, statusText, cancelText,];
    var __VLS_13;
    var __VLS_14;
    const __VLS_18 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_19 = __VLS_asFunctionalComponent1(__VLS_18, new __VLS_18({
        // @ts-ignore
        ...{'onClick': {}},
        disabled: (__VLS_ctx.loading || __VLS_ctx.confirmDisabled),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_20 = __VLS_19({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.loading || __VLS_ctx.confirmDisabled),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_19));
    let __VLS_23;
    const __VLS_24 = {
        /** @type {typeof __VLS_23.click} */
        onClick: (submit),
    };
    void __VLS_24;
    const {default: __VLS_25} = __VLS_nonNull(__VLS_21.slots);
    (__VLS_ctx.loading ? '保存中...' : __VLS_ctx.confirmText || '保存');
    // @ts-ignore
    [loading, loading, confirmDisabled, confirmText,];
    var __VLS_21;
    var __VLS_22;
}
// @ts-ignore
[];
var __VLS_3;
var __VLS_7 = __VLS_6, __VLS_9 = __VLS_8;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
const __VLS_export = {};
export default {};

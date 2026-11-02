/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch} from 'vue';
import {resolvePrompt, subscribePrompt} from '@hk/core/prompt';

const activePrompt = shallowRef(null);
const confirmButton = useTemplateRef('confirmButton');
let unsubscribe;
let previousFocus = null;
let previousBodyOverflow = '';
const iconText = computed(() => {
    if (activePrompt.value?.type === 'notice') {
        return 'i';
    }
    if (activePrompt.value?.type === 'error') {
        return 'x';
    }
    return '!';
});

function settle(confirmed) {
    if (activePrompt.value) {
        resolvePrompt(activePrompt.value.id, confirmed);
    }
}

watch(activePrompt, async (request, previousRequest) => {
    if (request) {
        if (!previousRequest) {
            previousFocus = document.activeElement instanceof HTMLElement ? document.activeElement : null;
            previousBodyOverflow = document.body.style.overflow;
            document.body.style.overflow = 'hidden';
        }
        await nextTick();
        confirmButton.value?.focus();
        return;
    }
    document.body.style.overflow = previousBodyOverflow;
    previousFocus?.focus();
    previousFocus = null;
});
onMounted(() => {
    unsubscribe = subscribePrompt((request) => {
        activePrompt.value = request;
    });
});
onBeforeUnmount(() => {
    unsubscribe?.();
    document.body.style.overflow = previousBodyOverflow;
});
const __VLS_ctx = {};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(activePrompt, {});
void {};
/** @type {__VLS_StyleScopedClasses['system-prompt__heading']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt-enter-active']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt-leave-active']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt-enter-from']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt-leave-to']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__heading']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__message']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__actions']} */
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
let __VLS_6;
/** @ts-ignore @type { | typeof __VLS_components.Transition | typeof __VLS_components.Transition} */
Transition;
// @ts-ignore
const __VLS_7 = __VLS_asFunctionalComponent1(__VLS_6, new __VLS_6({
    // @ts-ignore
    name: "system-prompt",
}));
const __VLS_8 = __VLS_7({
    name: "system-prompt",
}, ...__VLS_functionalComponentArgsRest(__VLS_7));
const {default: __VLS_11} = __VLS_nonNull(__VLS_9.slots);
if (activePrompt.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-prompt-mask"},
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt-mask']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
        ...{class: (`system-prompt--${activePrompt.value.type}`)},
        'aria-describedby': "system-prompt-message",
        'aria-labelledby': "system-prompt-title",
        'aria-modal': "true",
        ...{class: "system-prompt"},
        role: "alertdialog",
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "system-prompt__heading"},
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt__heading']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        'aria-hidden': "true",
        ...{class: "system-prompt__icon"},
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt__icon']} */
    ;
    (__VLS_unwrap(iconText, {}));
    __VLS_asFunctionalElement1(__VLS_intrinsics.h2, __VLS_intrinsics.h2)({
        id: "system-prompt-title",
    });
    (activePrompt.value.title);
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
        id: "system-prompt-message",
        ...{class: "system-prompt__message"},
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt__message']} */
    ;
    (activePrompt.value.message);
    __VLS_asFunctionalElement1(__VLS_intrinsics.footer, __VLS_intrinsics.footer)({
        ...{class: "system-prompt__actions"},
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt__actions']} */
    ;
    if (activePrompt.value.showCancel) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
            ...{
                onClick: // @ts-ignore
                    (...[$event]) => {
                        void $event;
                        if (!(activePrompt.value))
                            throw 0;
                        if (!(activePrompt.value.showCancel))
                            throw 0;
                        return (settle(false));
                        // @ts-ignore
                        [activePrompt, activePrompt, activePrompt, activePrompt, activePrompt, iconText,];
                    }
            },
            ...{class: "system-prompt__button system-prompt__button--cancel"},
            type: "button",
        });
        /** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
        ;
        /** @type {__VLS_StyleScopedClasses['system-prompt__button--cancel']} */
        ;
        (activePrompt.value.cancelText);
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(activePrompt.value))
                        throw 0;
                    return (settle(true));
                    // @ts-ignore
                    [activePrompt,];
                }
        },
        ref: "confirmButton",
        ...{class: "system-prompt__button system-prompt__button--confirm"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
    ;
    /** @type {__VLS_StyleScopedClasses['system-prompt__button--confirm']} */
    ;
    (activePrompt.value.confirmText);
}
// @ts-ignore
[activePrompt,];
var __VLS_9;
// @ts-ignore
[];
var __VLS_3;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

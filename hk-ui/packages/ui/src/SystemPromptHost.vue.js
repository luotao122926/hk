/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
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
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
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
const __VLS_0 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */
;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_4} = __VLS_3.slots;
const __VLS_5 = {}.Transition;
/** @type {[typeof __VLS_components.Transition, typeof __VLS_components.Transition, ]} */
;
// @ts-ignore
Transition;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(__VLS_5, new __VLS_5({
    name: "system-prompt",
}));
const __VLS_7 = __VLS_6({
    name: "system-prompt",
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
const {default: __VLS_9} = __VLS_8.slots;
if (__VLS_ctx.activePrompt) {
    // @ts-ignore
    [activePrompt,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "system-prompt-mask"},
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{class: (`system-prompt--${__VLS_ctx.activePrompt.type}`)},
        'aria-describedby': "system-prompt-message",
        'aria-labelledby': "system-prompt-title",
        'aria-modal': "true",
        ...{class: "system-prompt"},
        role: "alertdialog",
    });
    // @ts-ignore
    [activePrompt,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "system-prompt__heading"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{class: "system-prompt__icon"},
    });
    (__VLS_ctx.iconText);
    // @ts-ignore
    [iconText,];
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
        id: "system-prompt-title",
    });
    (__VLS_ctx.activePrompt.title);
    // @ts-ignore
    [activePrompt,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        id: "system-prompt-message",
        ...{class: "system-prompt__message"},
    });
    (__VLS_ctx.activePrompt.message);
    // @ts-ignore
    [activePrompt,];
    __VLS_asFunctionalElement(__VLS_elements.footer, __VLS_elements.footer)({
        ...{class: "system-prompt__actions"},
    });
    if (__VLS_ctx.activePrompt.showCancel) {
        // @ts-ignore
        [activePrompt,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.activePrompt))
                        return;
                    if (!(__VLS_ctx.activePrompt.showCancel))
                        return;
                    __VLS_ctx.settle(false);
                    // @ts-ignore
                    [settle,];
                }
            },
            ...{class: "system-prompt__button system-prompt__button--cancel"},
            type: "button",
        });
        (__VLS_ctx.activePrompt.cancelText);
        // @ts-ignore
        [activePrompt,];
    }
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.activePrompt))
                    return;
                __VLS_ctx.settle(true);
                // @ts-ignore
                [settle,];
            }
        },
        ref: "confirmButton",
        ...{class: "system-prompt__button system-prompt__button--confirm"},
        type: "button",
    });
    /** @type {typeof __VLS_ctx.confirmButton} */
    ;
    // @ts-ignore
    [confirmButton,];
    (__VLS_ctx.activePrompt.confirmText);
    // @ts-ignore
    [activePrompt,];
}
var __VLS_8;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-prompt-mask']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__heading']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__icon']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__message']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__actions']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button--cancel']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button']} */
;
/** @type {__VLS_StyleScopedClasses['system-prompt__button--confirm']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

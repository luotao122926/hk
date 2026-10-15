/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, nextTick, onUnmounted, reactive, shallowRef, useTemplateRef, watch } from 'vue';
const props = withDefaults(defineProps(), {
    maxLength: 200
});
const triggerRef = useTemplateRef('trigger');
const open = shallowRef(false);
const position = reactive({ left: 12, top: 12 });
let closeTimer;
const characters = computed(() => Array.from(props.message || ''));
const overflowed = computed(() => characters.value.length > props.maxLength);
const displayMessage = computed(() => overflowed.value
    ? `${characters.value.slice(0, props.maxLength).join('')}...`
    : props.message);
function clearCloseTimer() {
    if (closeTimer !== undefined) {
        clearTimeout(closeTimer);
        closeTimer = undefined;
    }
}
function updatePosition() {
    const trigger = triggerRef.value;
    if (!trigger) {
        return;
    }
    const rect = trigger.getBoundingClientRect();
    const gap = 8;
    const margin = 12;
    const panelWidth = Math.min(520, window.innerWidth - margin * 2);
    const panelHeight = Math.min(320, window.innerHeight - margin * 2);
    const left = Math.min(Math.max(margin, rect.left), window.innerWidth - panelWidth - margin);
    const belowTop = rect.bottom + gap;
    const top = belowTop + panelHeight <= window.innerHeight - margin
        ? belowTop
        : Math.max(margin, rect.top - panelHeight - gap);
    position.left = left;
    position.top = top;
}
async function showFullMessage() {
    clearCloseTimer();
    if (!overflowed.value) {
        return;
    }
    open.value = true;
    await nextTick();
    updatePosition();
    window.addEventListener('resize', updatePosition);
    window.addEventListener('scroll', updatePosition, true);
}
function hideFullMessage() {
    clearCloseTimer();
    open.value = false;
    window.removeEventListener('resize', updatePosition);
    window.removeEventListener('scroll', updatePosition, true);
}
function scheduleHide() {
    clearCloseTimer();
    closeTimer = setTimeout(hideFullMessage, 120);
}
watch(() => props.message, hideFullMessage);
onUnmounted(hideFullMessage);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    maxLength: 200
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
/** @type {__VLS_StyleScopedClasses['auth-error-message']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-error-message']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-error-tooltip']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ onBlur: (__VLS_ctx.scheduleHide) },
    ...{ onFocus: (__VLS_ctx.showFullMessage) },
    ...{ onMouseenter: (__VLS_ctx.showFullMessage) },
    ...{ onMouseleave: (__VLS_ctx.scheduleHide) },
    ref: "trigger",
    ...{ class: ({ 'auth-error-message--overflowed': __VLS_ctx.overflowed }) },
    ...{ class: "auth-error-message" },
    role: "alert",
    tabindex: "0",
});
/** @type {typeof __VLS_ctx.trigger} */ ;
// @ts-ignore
[scheduleHide, scheduleHide, showFullMessage, showFullMessage, overflowed, trigger,];
(__VLS_ctx.displayMessage);
// @ts-ignore
[displayMessage,];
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
        ...{ onMouseenter: (__VLS_ctx.clearCloseTimer) },
        ...{ onMouseleave: (__VLS_ctx.scheduleHide) },
        ...{ style: ({ left: `${__VLS_ctx.position.left}px`, top: `${__VLS_ctx.position.top}px` }) },
        ...{ class: "auth-error-tooltip" },
        role: "tooltip",
    });
    // @ts-ignore
    [scheduleHide, clearCloseTimer, position, position,];
    (__VLS_ctx.message);
    // @ts-ignore
    [message,];
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['auth-error-message--overflowed']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-error-message']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-error-tooltip']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

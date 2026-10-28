/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import { onBeforeUnmount } from 'vue';
const { defineProps, } = {};
const __VLS_props = defineProps();
const animations = new Map();
function cancel(element) {
    const target = element;
    const animation = animations.get(target);
    if (animation) {
        animation.onfinish = null;
        animation.cancel();
        animations.delete(target);
    }
}
function animate(element, done, expanding) {
    const target = element;
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        target.style.height = '';
        target.style.opacity = '';
        done();
        return;
    }
    const start = target.getBoundingClientRect().height;
    const opacity = Number.parseFloat(getComputedStyle(target).opacity);
    const end = expanding ? target.scrollHeight : 0;
    // 只在切换时测量端点，由浏览器推进高度动画，让后续菜单连续移动。
    const animation = target.animate([
        { height: `${start}px`, opacity },
        { height: `${end}px`, opacity: expanding ? 1 : 0.35 }
    ], { duration: 180, easing: 'cubic-bezier(0.22, 1, 0.36, 1)', fill: 'both' });
    animations.set(target, animation);
    animation.onfinish = () => {
        done();
        cancel(target);
        target.style.height = '';
        target.style.opacity = '';
    };
}
function beforeEnter(element) {
    const target = element;
    const animation = animations.get(target);
    const height = animation || target.style.height ? target.getBoundingClientRect().height : 0;
    cancel(target);
    target.style.height = `${height}px`;
    if (!target.style.opacity) {
        target.style.opacity = '0.35';
    }
}
function enter(element, done) {
    animate(element, done, true);
}
function leave(element, done) {
    animate(element, done, false);
}
function interrupted(element) {
    const target = element;
    const height = target.getBoundingClientRect().height;
    const opacity = getComputedStyle(target).opacity;
    cancel(target);
    target.style.height = `${height}px`;
    target.style.opacity = opacity;
}
onBeforeUnmount(() => {
    for (const element of animations.keys()) {
        cancel(element);
    }
});
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
void {};
let __VLS_0;
/** @ts-ignore @type { | typeof __VLS_components.Transition | typeof __VLS_components.Transition} */
Transition;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{ 'onEnter': {} }, ...{ 'onLeave': {} }, ...{ 'onBeforeEnter': {} }, ...{ 'onEnterCancelled': {} }, ...{ 'onLeaveCancelled': {} }, css: (false),
}));
const __VLS_2 = __VLS_1({
    ...{ 'onEnter': {} },
    ...{ 'onLeave': {} },
    ...{ 'onBeforeEnter': {} },
    ...{ 'onEnterCancelled': {} },
    ...{ 'onLeaveCancelled': {} },
    css: (false),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.enter} */
    onEnter: (enter),
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.leave} */
    onLeave: (leave),
};
void __VLS_7;
const __VLS_8 = {
    /** @type {typeof __VLS_5.beforeEnter} */
    onBeforeEnter: (beforeEnter),
};
void __VLS_8;
const __VLS_9 = {
    /** @type {typeof __VLS_5.enterCancelled} */
    onEnterCancelled: (interrupted),
};
void __VLS_9;
const __VLS_10 = {
    /** @type {typeof __VLS_5.leaveCancelled} */
    onLeaveCancelled: (interrupted),
};
void __VLS_10;
const { default: __VLS_11 } = __VLS_nonNull(__VLS_3.slots);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    inert: (!__VLS_ctx.open),
    ...{ class: "sidebar-collapse" },
});
__VLS_asFunctionalDirective(__VLS_directives.vShow, {})(__VLS_nonNull(null), { ...__VLS_directiveBindingRestFields, value: (__VLS_ctx.open), }, __VLS_nonNull(null), __VLS_nonNull(null));
/** @type {__VLS_StyleScopedClasses['sidebar-collapse']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{ class: "sidebar-collapse__content" },
});
/** @type {__VLS_StyleScopedClasses['sidebar-collapse__content']} */ ;
var __VLS_12 = {};
// @ts-ignore
[open, open,];
var __VLS_3;
var __VLS_4;
var __VLS_13 = __VLS_12;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeProps: {},
});
const __VLS_export = {};
export default {};

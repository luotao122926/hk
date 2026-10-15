/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { shallowRef, useTemplateRef, watch } from 'vue';
import { useWorkspaceFloatingMenu } from './useWorkspaceFloatingMenu';
const props = defineProps();
const emit = defineEmits();
const triggerRef = useTemplateRef('trigger');
const panelRef = useTemplateRef('panel');
const { open, panelStyle, close, toggle } = useWorkspaceFloatingMenu(triggerRef, panelRef, 180);
const avatarFailed = shallowRef(false);
watch(() => props.userAvatar, () => {
    avatarFailed.value = false;
});
function handleLogout() {
    close();
    emit('logout');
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
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-image']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-fallback']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-head']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-body']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item--danger']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "hk-user-menu" },
});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.toggle) },
    ref: "trigger",
    'aria-expanded': (__VLS_ctx.open),
    'aria-label': (`${props.userLabel || '当前用户'}，打开用户功能`),
    title: (props.userLabel || '当前用户'),
    'aria-haspopup': "menu",
    ...{ class: "hk-header-user" },
    type: "button",
});
/** @type {typeof __VLS_ctx.trigger} */ ;
// @ts-ignore
[toggle, open, trigger,];
if (props.userAvatar && !__VLS_ctx.avatarFailed) {
    // @ts-ignore
    [avatarFailed,];
    __VLS_asFunctionalElement(__VLS_elements.img)({
        ...{ onError: (...[$event]) => {
                if (!(props.userAvatar && !__VLS_ctx.avatarFailed))
                    return;
                __VLS_ctx.avatarFailed = true;
                // @ts-ignore
                [avatarFailed,];
            } },
        src: (props.userAvatar),
        alt: "",
        ...{ class: "hk-header-user__avatar-image" },
    });
}
else {
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{ class: "hk-header-user__avatar-fallback" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "hk-header-user__avatar-head" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "hk-header-user__avatar-body" },
    });
}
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
        ref: "panel",
        ...{ style: (__VLS_ctx.panelStyle) },
        'aria-label': "用户功能",
        ...{ class: "hk-user-panel" },
        role: "menu",
    });
    /** @type {typeof __VLS_ctx.panel} */ ;
    // @ts-ignore
    [panelStyle, panel,];
    if (props.userHref) {
        __VLS_asFunctionalElement(__VLS_elements.a, __VLS_elements.a)({
            ...{ onClick: (__VLS_ctx.close) },
            href: (props.userHref),
            ...{ class: "hk-user-panel__item" },
            role: "menuitem",
        });
        // @ts-ignore
        [close,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            'aria-hidden': "true",
            ...{ class: "hk-user-panel__icon" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    }
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.handleLogout) },
        ...{ class: "hk-user-panel__item hk-user-panel__item--danger" },
        role: "menuitem",
        type: "button",
    });
    // @ts-ignore
    [handleLogout,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{ class: "hk-user-panel__icon" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['hk-user-menu']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-image']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-fallback']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-head']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-body']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item--danger']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__icon']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

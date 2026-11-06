/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {shallowRef, useTemplateRef, watch} from 'vue';
import {useWorkspaceFloatingMenu} from './useWorkspaceFloatingMenu';

const {defineProps, defineEmits,} = {};
const props = defineProps();
const emit = defineEmits();
const triggerRef = useTemplateRef('trigger');
const panelRef = useTemplateRef('panel');
const {open, panelStyle, close, toggle} = useWorkspaceFloatingMenu(triggerRef, panelRef, 180);
const avatarFailed = shallowRef(false);
watch(() => props.userAvatar, () => {
    avatarFailed.value = false;
});

function handleLogout() {
    close();
    emit('logout');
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
__VLS_withDotValue(avatarFailed, {});
// @ts-ignore
__VLS_withDotValue(open, {});
void {};
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-image']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-fallback']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-head']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-body']} */
;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-user-panel__item--danger']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "hk-user-menu"},
});
/** @type {__VLS_StyleScopedClasses['hk-user-menu']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
    ...{onClick: (__VLS_unwrap(toggle, {}))},
    ref: "trigger",
    'aria-expanded': (open.value),
    'aria-label': (`${props.userLabel || '当前用户'}，打开用户功能`),
    title: (props.userLabel || '当前用户'),
    'aria-haspopup': "menu",
    ...{class: "hk-header-user"},
    type: "button",
});
/** @type {__VLS_StyleScopedClasses['hk-header-user']} */
;
if (props.userAvatar && !avatarFailed.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.img)({
        ...{
            onError: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(props.userAvatar && !avatarFailed.value))
                        throw 0;
                    return (avatarFailed.value = true);
                    // @ts-ignore
                    [toggle, open, avatarFailed, avatarFailed,];
                }
        },
        src: (props.userAvatar),
        alt: "",
        ...{class: "hk-header-user__avatar-image"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-image']} */
    ;
} else {
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        'aria-hidden': "true",
        ...{class: "hk-header-user__avatar-fallback"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-fallback']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "hk-header-user__avatar-head"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-head']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "hk-header-user__avatar-body"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-header-user__avatar-body']} */
    ;
}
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
if (open.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ref: "panel",
        ...{style: (__VLS_unwrap(panelStyle, {}))},
        'aria-label': "用户功能",
        ...{class: "hk-user-panel"},
        role: "menu",
    });
    /** @type {__VLS_StyleScopedClasses['hk-user-panel']} */
    ;
    if (props.userHref) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.a, __VLS_intrinsics.a)({
            ...{onClick: (__VLS_unwrap(close, {}))},
            href: (props.userHref),
            ...{class: "hk-user-panel__item"},
            role: "menuitem",
        });
        /** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            'aria-hidden': "true",
            ...{class: "hk-user-panel__icon"},
        });
        /** @type {__VLS_StyleScopedClasses['hk-user-panel__icon']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (handleLogout)},
        ...{class: "hk-user-panel__item hk-user-panel__item--danger"},
        role: "menuitem",
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['hk-user-panel__item']} */
    ;
    /** @type {__VLS_StyleScopedClasses['hk-user-panel__item--danger']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        'aria-hidden': "true",
        ...{class: "hk-user-panel__icon"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-user-panel__icon']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
}
// @ts-ignore
[open, panelStyle, close,];
var __VLS_3;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

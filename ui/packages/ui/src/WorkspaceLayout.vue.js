/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import WorkspaceAppearanceMenu from './WorkspaceAppearanceMenu.vue';
import WorkspaceUserMenu from './WorkspaceUserMenu.vue';

const {defineProps, defineEmits,} = {};
const props = defineProps();
const emit = defineEmits();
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
/** @type {__VLS_StyleScopedClasses['hk-workspace-header']} */
;
/** @type {__VLS_StyleScopedClasses['hk-workspace-content']} */
;
/** @type {__VLS_StyleScopedClasses['hk-workspace-header']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "hk-workspace-layout"},
});
/** @type {__VLS_StyleScopedClasses['hk-workspace-layout']} */
;
var __VLS_0 = {};
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{class: "hk-workspace-main"},
});
/** @type {__VLS_StyleScopedClasses['hk-workspace-main']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.header, __VLS_intrinsics.header)({
    ...{class: "hk-workspace-header"},
});
/** @type {__VLS_StyleScopedClasses['hk-workspace-header']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.h1, __VLS_intrinsics.h1)({});
(__VLS_ctx.title);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "hk-workspace-header__actions"},
});
/** @type {__VLS_StyleScopedClasses['hk-workspace-header__actions']} */
;
var __VLS_2 = {};
const __VLS_4 = WorkspaceAppearanceMenu;
// @ts-ignore
const __VLS_5 = __VLS_asFunctionalComponent1(__VLS_4, new __VLS_4({
    // @ts-ignore
    userId: (props.userId),
}));
const __VLS_6 = __VLS_5({
    userId: (props.userId),
}, ...__VLS_functionalComponentArgsRest(__VLS_5));
const __VLS_9 = WorkspaceUserMenu;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    ...{'onLogout': {}}, userAvatar: (props.userAvatar), userHref: (props.userHref), userLabel: (props.userLabel),
}));
const __VLS_11 = __VLS_10({
    ...{'onLogout': {}},
    userAvatar: (props.userAvatar),
    userHref: (props.userHref),
    userLabel: (props.userLabel),
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
let __VLS_14;
const __VLS_15 = {
    /** @type {typeof __VLS_14.logout} */
    onLogout: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('logout'));
            // @ts-ignore
            [title, emit,];
        },
};
void __VLS_15;
var __VLS_12;
var __VLS_13;
var __VLS_16 = {};
__VLS_asFunctionalElement1(__VLS_intrinsics.main, __VLS_intrinsics.main)({
    ...{class: "hk-workspace-content"},
});
/** @type {__VLS_StyleScopedClasses['hk-workspace-content']} */
;
var __VLS_18 = {};
var __VLS_1 = __VLS_0, __VLS_3 = __VLS_2, __VLS_17 = __VLS_16, __VLS_19 = __VLS_18;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
const __VLS_export = {};
export default {};

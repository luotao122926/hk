import WorkspaceAppearanceMenu from './WorkspaceAppearanceMenu.vue';
import WorkspaceUserMenu from './WorkspaceUserMenu.vue';
const props = defineProps();
const emit = defineEmits();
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
/** @type {__VLS_StyleScopedClasses['hk-workspace-header']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-workspace-content']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-workspace-header']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "hk-workspace-layout" },
});
var __VLS_0 = {};
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-workspace-main" },
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{ class: "hk-workspace-header" },
});
__VLS_asFunctionalElement(__VLS_elements.h1, __VLS_elements.h1)({});
(__VLS_ctx.title);
// @ts-ignore
[title,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "hk-workspace-header__actions" },
});
var __VLS_2 = {};
/** @type {[typeof WorkspaceAppearanceMenu, ]} */ ;
// @ts-ignore
const __VLS_4 = __VLS_asFunctionalComponent(WorkspaceAppearanceMenu, new WorkspaceAppearanceMenu({
    userId: (props.userId),
}));
const __VLS_5 = __VLS_4({
    userId: (props.userId),
}, ...__VLS_functionalComponentArgsRest(__VLS_4));
/** @type {[typeof WorkspaceUserMenu, ]} */ ;
// @ts-ignore
const __VLS_8 = __VLS_asFunctionalComponent(WorkspaceUserMenu, new WorkspaceUserMenu({
    ...{ 'onLogout': {} },
    userAvatar: (props.userAvatar),
    userHref: (props.userHref),
    userLabel: (props.userLabel),
}));
const __VLS_9 = __VLS_8({
    ...{ 'onLogout': {} },
    userAvatar: (props.userAvatar),
    userHref: (props.userHref),
    userLabel: (props.userLabel),
}, ...__VLS_functionalComponentArgsRest(__VLS_8));
let __VLS_11;
let __VLS_12;
const __VLS_13 = ({ logout: {} },
    { onLogout: (...[$event]) => {
            __VLS_ctx.emit('logout');
            // @ts-ignore
            [emit,];
        } });
var __VLS_10;
var __VLS_15 = {};
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{ class: "hk-workspace-content" },
});
var __VLS_17 = {};
/** @type {__VLS_StyleScopedClasses['hk-workspace-layout']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-workspace-main']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-workspace-header']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-workspace-header__actions']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-workspace-content']} */ ;
// @ts-ignore
var __VLS_1 = __VLS_0, __VLS_3 = __VLS_2, __VLS_16 = __VLS_15, __VLS_18 = __VLS_17;
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
const __VLS_export = {};
export default {};

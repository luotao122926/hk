/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import SystemRoleResourceTree from './SystemRoleResourceTree.vue';
import SystemButton from './SystemButton.vue';
import { collectRoleResourceKeys } from '../utils/roleResourceSelection';
const props = defineProps();
const emit = defineEmits();
const selectableKeys = computed(() => collectRoleResourceKeys(props.nodes));
const selectedKeySet = computed(() => new Set(props.selectedKeys));
const allSelected = computed(() => (selectableKeys.value.length > 0
    && selectableKeys.value.every((key) => selectedKeySet.value.has(key))));
function segmentCount(segment) {
    return new Set(props.selectedKeys.flatMap((key) => {
        const match = key.match(new RegExp(`(?:^|/)${segment}:(\\d+)(?:/|$)`));
        return match ? [match[1]] : [];
    })).size;
}
const permissionSummary = computed(() => ({
    systems: segmentCount('system'),
    menus: segmentCount('menu'),
    pages: segmentCount('page'),
    buttons: segmentCount('btn'),
    columns: segmentCount('column')
}));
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
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-all']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-all']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-message']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-message']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-footer']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-footer']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-actions']} */ ;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel role-permission-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{ class: "role-permission-header" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.role?.roleName || '请选择角色');
// @ts-ignore
[role,];
if (__VLS_ctx.role) {
    // @ts-ignore
    [role,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "role-permission-summary" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    (__VLS_ctx.selectedKeys.length);
    // @ts-ignore
    [selectedKeys,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
    (__VLS_ctx.permissionSummary.systems);
    (__VLS_ctx.permissionSummary.menus);
    (__VLS_ctx.permissionSummary.pages);
    (__VLS_ctx.permissionSummary.buttons);
    (__VLS_ctx.permissionSummary.columns);
    // @ts-ignore
    [permissionSummary, permissionSummary, permissionSummary, permissionSummary, permissionSummary,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "role-permission-all" },
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{ onChange: (...[$event]) => {
                if (!(__VLS_ctx.role))
                    return;
                __VLS_ctx.emit('toggleAll', $event.target.checked);
                // @ts-ignore
                [emit,];
            } },
        checked: (__VLS_ctx.allSelected),
        disabled: (__VLS_ctx.loading || !__VLS_ctx.selectableKeys.length),
        type: "checkbox",
    });
    // @ts-ignore
    [allSelected, loading, selectableKeys,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
}
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "role-permission-message is-error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
else if (__VLS_ctx.statusMessage) {
    // @ts-ignore
    [statusMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "role-permission-message is-success" },
    });
    (__VLS_ctx.statusMessage);
    // @ts-ignore
    [statusMessage,];
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "role-permission-empty" },
    });
}
else if (!__VLS_ctx.role) {
    // @ts-ignore
    [role,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "role-permission-empty" },
    });
}
else if (__VLS_ctx.nodes.length) {
    // @ts-ignore
    [nodes,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "role-permission-tree" },
    });
    /** @type {[typeof SystemRoleResourceTree, ]} */ ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemRoleResourceTree, new SystemRoleResourceTree({
        ...{ 'onToggle': {} },
        nodes: (__VLS_ctx.nodes),
        selectedKeys: (__VLS_ctx.selectedKeys),
    }));
    const __VLS_1 = __VLS_0({
        ...{ 'onToggle': {} },
        nodes: (__VLS_ctx.nodes),
        selectedKeys: (__VLS_ctx.selectedKeys),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({ toggle: {} },
        { onToggle: ((node, checked) => __VLS_ctx.emit('toggle', node, checked)) });
    // @ts-ignore
    [selectedKeys, emit, nodes,];
    var __VLS_2;
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "role-permission-empty" },
    });
}
__VLS_asFunctionalElement(__VLS_elements.footer, __VLS_elements.footer)({
    ...{ class: "role-permission-footer" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "role-permission-actions" },
});
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_7 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    disabled: (__VLS_ctx.loading || __VLS_ctx.saving || !__VLS_ctx.role),
    dataButtonName: "重置",
    variant: "ghost",
}));
const __VLS_8 = __VLS_7({
    ...{ 'onClick': {} },
    disabled: (__VLS_ctx.loading || __VLS_ctx.saving || !__VLS_ctx.role),
    dataButtonName: "重置",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_7));
let __VLS_10;
let __VLS_11;
const __VLS_12 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.emit('reset');
            // @ts-ignore
            [role, emit, loading, saving,];
        } });
const { default: __VLS_13 } = __VLS_9.slots;
var __VLS_9;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_14 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    disabled: (__VLS_ctx.loading || __VLS_ctx.saving || !__VLS_ctx.role),
    ...{ class: "role-permission-save" },
    dataButtonName: "保存权限",
    variant: "primary",
}));
const __VLS_15 = __VLS_14({
    ...{ 'onClick': {} },
    disabled: (__VLS_ctx.loading || __VLS_ctx.saving || !__VLS_ctx.role),
    ...{ class: "role-permission-save" },
    dataButtonName: "保存权限",
    variant: "primary",
}, ...__VLS_functionalComponentArgsRest(__VLS_14));
let __VLS_17;
let __VLS_18;
const __VLS_19 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.emit('save');
            // @ts-ignore
            [role, emit, loading, saving,];
        } });
const { default: __VLS_20 } = __VLS_16.slots;
(__VLS_ctx.saving ? '保存中...' : '保存权限');
// @ts-ignore
[saving,];
var __VLS_16;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-header']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-all']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-message']} */ ;
/** @type {__VLS_StyleScopedClasses['is-error']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-message']} */ ;
/** @type {__VLS_StyleScopedClasses['is-success']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-tree']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-footer']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['role-permission-save']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, ref, watch } from 'vue';
import SystemButton from './SystemButton.vue';
import SystemDialog from './SystemDialog.vue';
const props = defineProps();
const emit = defineEmits();
const selectedRoleIds = ref([]);
watch(() => props.open, (open) => {
    if (open) {
        selectedRoleIds.value = props.roles.filter((item) => item.flag).map((item) => item.roleId);
    }
}, { immediate: true });
const availableRoles = computed(() => props.roles.filter((role) => String(role.status ?? '0') === '0'));
function handleToggle(roleId) {
    if (selectedRoleIds.value.includes(roleId)) {
        selectedRoleIds.value = selectedRoleIds.value.filter((item) => item !== roleId);
    }
    else {
        selectedRoleIds.value = [...selectedRoleIds.value, roleId];
    }
}
function handleSubmit() {
    emit('submit', selectedRoleIds.value);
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
/** @type {__VLS_StyleScopedClasses['dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-cancel']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-submit']} */ ;
/** @type {__VLS_StyleScopedClasses['role-card']} */ ;
/** @type {__VLS_StyleScopedClasses['role-card']} */ ;
/** @type {__VLS_StyleScopedClasses['role-card']} */ ;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    eyebrow: "用户管理",
    title: "分配角色",
    width: "min(860px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    eyebrow: "用户管理",
    title: "分配角色",
    width: "min(860px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "dialog-desc" },
});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.user?.nickName || __VLS_ctx.user?.userName || '-');
// @ts-ignore
[user, user,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "role-list" },
});
for (const [role] of __VLS_getVForSourceType((__VLS_ctx.availableRoles))) {
    // @ts-ignore
    [availableRoles,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        key: (role.roleId),
        ...{ class: ({ 'is-selected': __VLS_ctx.selectedRoleIds.includes(role.roleId) }) },
        ...{ class: "role-card" },
    });
    // @ts-ignore
    [selectedRoleIds,];
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{ onChange: (...[$event]) => {
                __VLS_ctx.handleToggle(role.roleId);
                // @ts-ignore
                [handleToggle,];
            } },
        checked: (__VLS_ctx.selectedRoleIds.includes(role.roleId)),
        type: "checkbox",
    });
    // @ts-ignore
    [selectedRoleIds,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    (role.roleName);
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
    (role.roleKey || '无权限标识');
}
{
    const { footer: __VLS_9 } = __VLS_2.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_9);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_11 = __VLS_10({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    let __VLS_13;
    let __VLS_14;
    const __VLS_15 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_16 } = __VLS_12.slots;
    var __VLS_12;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_17 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_18 = __VLS_17({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_17));
    let __VLS_20;
    let __VLS_21;
    const __VLS_22 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_23 } = __VLS_19.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '提交中...' : '保存角色分配');
    // @ts-ignore
    [loading,];
    var __VLS_19;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['dialog-desc']} */ ;
/** @type {__VLS_StyleScopedClasses['role-list']} */ ;
/** @type {__VLS_StyleScopedClasses['is-selected']} */ ;
/** @type {__VLS_StyleScopedClasses['role-card']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

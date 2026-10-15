/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, reactive, shallowRef, watch } from 'vue';
import SystemDialog from './SystemDialog.vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    roleId: undefined,
    roleName: '',
    roleKey: '',
    tenantIds: []
});
const tenantSearch = shallowRef('');
watch(() => props.modelValue, (value) => {
    form.roleId = value.roleId;
    form.roleName = value.roleName || '';
    form.roleKey = value.roleKey || '';
    form.tenantIds = Array.isArray(value.tenantIds) ? [...value.tenantIds] : [];
    tenantSearch.value = '';
}, { immediate: true, deep: true });
const selectedTenantIds = computed(() => new Set((form.tenantIds || []).map(String)));
const selectedTenantCount = computed(() => form.tenantIds?.length || 0);
const enabledTenantIds = computed(() => props.tenantOptions
    .filter((tenant) => tenant.status === '0')
    .map((tenant) => tenant.tenantId));
const allEnabledSelected = computed(() => enabledTenantIds.value.length > 0
    && enabledTenantIds.value.every((tenantId) => selectedTenantIds.value.has(String(tenantId))));
const filteredTenantOptions = computed(() => {
    const keyword = tenantSearch.value.trim().toLowerCase();
    if (!keyword) {
        return props.tenantOptions;
    }
    return props.tenantOptions.filter((tenant) => `${tenant.tenantName || ''} ${tenant.tenantCode || ''}`.toLowerCase().includes(keyword));
});
function toggleTenant(tenantId, checked) {
    const ids = form.tenantIds || [];
    form.tenantIds = checked
        ? [...ids.filter((id) => String(id) !== String(tenantId)), tenantId]
        : ids.filter((id) => String(id) !== String(tenantId));
}
function toggleAll(checked) {
    const disabledSelected = (form.tenantIds || []).filter((tenantId) => {
        const tenant = props.tenantOptions.find((item) => String(item.tenantId) === String(tenantId));
        return tenant?.status !== '0';
    });
    form.tenantIds = checked ? [...disabledSelected, ...enabledTenantIds.value] : disabledSelected;
}
function submit() {
    emit('submit', {
        roleId: form.roleId,
        tenantIds: [...(form.tenantIds || [])]
    });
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
/** @type {__VLS_StyleScopedClasses['tenant-scope-heading']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-heading']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-search']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-all']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-all']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item']} */ ;
/** @type {__VLS_StyleScopedClasses['is-unavailable']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item__content']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item__content']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item__content']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item__content']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-status']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-status']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-list']} */ ;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    confirmText: "保存分配",
    eyebrow: "角色管理",
    title: "分配租户",
    width: "min(680px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    confirmText: "保存分配",
    eyebrow: "角色管理",
    title: "分配租户",
    width: "min(680px, 100%)",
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
    { onSubmit: (__VLS_ctx.submit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[submit,];
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-dialog-error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "system-dialog-section" },
});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "system-dialog-section-label" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.form.roleName),
    ...{ class: "system-input" },
    disabled: true,
    type: "text",
});
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.form.roleKey),
    ...{ class: "system-input" },
    disabled: true,
    type: "text",
});
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "system-dialog-section" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "tenant-scope-heading" },
});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "system-dialog-section-label" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "tenant-scope-count" },
});
(__VLS_ctx.selectedTenantCount);
// @ts-ignore
[selectedTenantCount,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "tenant-scope-all" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{ onChange: (...[$event]) => {
            __VLS_ctx.toggleAll($event.target.checked);
            // @ts-ignore
            [toggleAll,];
        } },
    checked: (__VLS_ctx.allEnabledSelected),
    disabled: (!__VLS_ctx.enabledTenantIds.length),
    type: "checkbox",
});
// @ts-ignore
[allEnabledSelected, enabledTenantIds,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "tenant-scope-search" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "sr-only" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{ class: "system-input" },
    placeholder: "搜索租户名称或编码",
    type: "search",
});
(__VLS_ctx.tenantSearch);
// @ts-ignore
[tenantSearch,];
if (__VLS_ctx.filteredTenantOptions.length) {
    // @ts-ignore
    [filteredTenantOptions,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "tenant-scope-list" },
    });
    for (const [tenant] of __VLS_getVForSourceType((__VLS_ctx.filteredTenantOptions))) {
        // @ts-ignore
        [filteredTenantOptions,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            key: (tenant.tenantId),
            ...{ class: ({ 'is-unavailable': tenant.status !== '0' && !__VLS_ctx.selectedTenantIds.has(String(tenant.tenantId)) }) },
            ...{ class: "tenant-scope-item" },
        });
        // @ts-ignore
        [selectedTenantIds,];
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{ onChange: (...[$event]) => {
                    if (!(__VLS_ctx.filteredTenantOptions.length))
                        return;
                    __VLS_ctx.toggleTenant(tenant.tenantId, $event.target.checked);
                    // @ts-ignore
                    [toggleTenant,];
                } },
            checked: (__VLS_ctx.selectedTenantIds.has(String(tenant.tenantId))),
            disabled: (tenant.status !== '0' && !__VLS_ctx.selectedTenantIds.has(String(tenant.tenantId))),
            type: "checkbox",
        });
        // @ts-ignore
        [selectedTenantIds, selectedTenantIds,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "tenant-scope-item__content" },
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        (tenant.tenantName);
        __VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
        (tenant.tenantCode);
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: (tenant.status === '0' ? 'is-enabled' : 'is-disabled') },
            ...{ class: "tenant-scope-status" },
        });
        (tenant.status === '0' ? '启用' : '停用');
    }
}
else if (__VLS_ctx.tenantOptions.length) {
    // @ts-ignore
    [tenantOptions,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "tenant-scope-empty" },
    });
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "tenant-scope-empty" },
    });
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section-label']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-heading']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section-label']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-count']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-all']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-search']} */ ;
/** @type {__VLS_StyleScopedClasses['sr-only']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-list']} */ ;
/** @type {__VLS_StyleScopedClasses['is-unavailable']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-item__content']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-status']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-scope-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

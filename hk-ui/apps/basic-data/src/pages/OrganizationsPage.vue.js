/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {runtimeEnv} from '@hk/config/runtime';
import {computed, onMounted} from 'vue';
import {formatDisplayTime, showNotice} from '@hk/core';
import {SystemButton, SystemRowActions} from '@hk/ui';
import OrganizationFormDialog from '../components/OrganizationFormDialog.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue';
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue';
import {useOrganizations} from '../composables/useOrganizations';

const {
    loading,
    saving,
    listError,
    dialogError,
    rows,
    options,
    total,
    query,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    fetchOrganizations,
    fetchOrganizationOptions,
    openCreateForm,
    openEditForm,
    submitForm,
    removeOrganization,
    closeForm,
    resetFilters
} = useOrganizations();
const props = withDefaults(defineProps(), {embedded: false});
const organizationNames = computed(() => new Map(options.value.map(option => [option.id, option.orgName])));

function getParentName(parentId) {
    return parentId === 0 ? '根组织' : organizationNames.value.get(parentId) || `组织 ${parentId}`;
}

async function handleSearch() {
    query.pageNum = 1;
    await fetchOrganizations();
}

async function handleReset() {
    resetFilters();
    await fetchOrganizations();
}

async function handleDelete(id, orgName) {
    if (await showNotice(`确认删除组织“${orgName}”吗？`)) {
        await removeOrganization(id);
    }
}

onMounted(() => Promise.all([fetchOrganizations(), fetchOrganizationOptions()]));
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {embedded: false};
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['organization-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['organization-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['organization-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-results']} */
;
/** @type {__VLS_StyleScopedClasses['organization-status']} */
;
/** @type {__VLS_StyleScopedClasses['organization-status']} */
;
/** @type {__VLS_StyleScopedClasses['organization-page']} */
;
/** @type {__VLS_StyleScopedClasses['organization-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band__actions']} */
;
/** @type {__VLS_StyleScopedClasses['organization-results']} */
;
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{class: ({'is-embedded': props.embedded})},
    ...{class: "organization-page basic-data-page system-standard-page"},
});
if (!props.embedded) {
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{class: "organization-page__header"},
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.h1, __VLS_elements.h1)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
    const __VLS_0 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
        ...{'onClick': {}},
        variant: "primary",
    }));
    const __VLS_2 = __VLS_1({
        ...{'onClick': {}},
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    let __VLS_4;
    let __VLS_5;
    const __VLS_6 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!(!props.embedded))
                    return;
                __VLS_ctx.openCreateForm();
                // @ts-ignore
                [openCreateForm,];
            }
        });
    const {default: __VLS_7} = __VLS_3.slots;
    var __VLS_3;
}
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "organization-filter-band hk-panel basic-data-toolbar system-standard-filter-panel"},
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_8 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.basicData),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_9 = __VLS_8({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.basicData),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_8));
let __VLS_11;
let __VLS_12;
const __VLS_13 = ({reset: {}},
    {onReset: (__VLS_ctx.handleReset)});
const __VLS_14 = ({search: {}},
    {onSearch: (__VLS_ctx.handleSearch)});
const {default: __VLS_15} = __VLS_10.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const {actions: __VLS_16} = __VLS_10.slots;
    const __VLS_17 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_18 = __VLS_asFunctionalComponent(__VLS_17, new __VLS_17({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_19 = __VLS_18({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_18));
    let __VLS_21;
    let __VLS_22;
    const __VLS_23 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openCreateForm();
                // @ts-ignore
                [openCreateForm,];
            }
        });
    const {default: __VLS_24} = __VLS_20.slots;
    var __VLS_20;
}
{
    const {moreActions: __VLS_25} = __VLS_10.slots;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_26 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.hasRows),
        query: (__VLS_ctx.query),
        businessType: "organization",
        embedded: true,
        filename: "组织.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }));
    const __VLS_27 = __VLS_26({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.hasRows),
        query: (__VLS_ctx.query),
        businessType: "organization",
        embedded: true,
        filename: "组织.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_26));
    let __VLS_29;
    let __VLS_30;
    const __VLS_31 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchOrganizations)});
    // @ts-ignore
    [query, hasRows, fetchOrganizations,];
    var __VLS_28;
}
var __VLS_10;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "organization-results hk-panel basic-data-results system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "organization-table-wrap basic-data-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "organization-table"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "id",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "orgCode",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "orgName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "parentId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "organization-table__operation system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.id),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.id);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.orgCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.orgName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.getParentName(row.parentId));
    // @ts-ignore
    [getParentName,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-enabled' : 'is-disabled')},
        ...{class: "organization-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.createTime) || '-');
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
        ...{class: "system-table-operation-cell"},
    });
    const __VLS_33 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(__VLS_33, new __VLS_33({}));
    const __VLS_35 = __VLS_34({}, ...__VLS_functionalComponentArgsRest(__VLS_34));
    const {default: __VLS_37} = __VLS_36.slots;
    const __VLS_38 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_39 = __VLS_asFunctionalComponent(__VLS_38, new __VLS_38({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_40 = __VLS_39({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_39));
    let __VLS_42;
    let __VLS_43;
    const __VLS_44 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row.id || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_45} = __VLS_41.slots;
    var __VLS_41;
    const __VLS_46 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_47 = __VLS_asFunctionalComponent(__VLS_46, new __VLS_46({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_48 = __VLS_47({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_47));
    let __VLS_50;
    let __VLS_51;
    const __VLS_52 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(row.id || 0, row.orgName);
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_53} = __VLS_49.slots;
    var __VLS_49;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_54 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_55 = __VLS_54({}, ...__VLS_functionalComponentArgsRest(__VLS_54));
    const {default: __VLS_57} = __VLS_56.slots;
    const __VLS_58 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_59 = __VLS_asFunctionalComponent(__VLS_58, new __VLS_58({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "secondary",
    }));
    const __VLS_60 = __VLS_59({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_59));
    let __VLS_62;
    let __VLS_63;
    const __VLS_64 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openCreateForm(row.id || 0);
                // @ts-ignore
                [openCreateForm,];
            }
        });
    const {default: __VLS_65} = __VLS_61.slots;
    var __VLS_61;
    var __VLS_56;
    var __VLS_36;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "organization-empty"},
    });
} else if (!__VLS_ctx.hasRows) {
    // @ts-ignore
    [hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "organization-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_66 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_67 = __VLS_66({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_66));
let __VLS_69;
let __VLS_70;
const __VLS_71 = ({change: {}},
    {onChange: (__VLS_ctx.fetchOrganizations)});
// @ts-ignore
[query, query, fetchOrganizations, total,];
var __VLS_68;
/** @type {[typeof OrganizationFormDialog, ]} */
;
// @ts-ignore
const __VLS_73 = __VLS_asFunctionalComponent(OrganizationFormDialog, new OrganizationFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    options: (__VLS_ctx.options),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_74 = __VLS_73({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    options: (__VLS_ctx.options),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_73));
let __VLS_76;
let __VLS_77;
const __VLS_78 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_79 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[dialogError, saving, formModel, formOpen, options, formTitle, closeForm, submitForm,];
var __VLS_75;
/** @type {__VLS_StyleScopedClasses['is-embedded']} */
;
/** @type {__VLS_StyleScopedClasses['organization-page']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['organization-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['organization-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['organization-results']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-results']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['organization-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['organization-table']} */
;
/** @type {__VLS_StyleScopedClasses['organization-table__operation']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['organization-status']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */
;
/** @type {__VLS_StyleScopedClasses['organization-empty']} */
;
/** @type {__VLS_StyleScopedClasses['organization-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

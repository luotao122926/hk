/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {runtimeEnv} from '@hk/config/runtime';
import {onMounted, ref} from 'vue';
import {formatDisplayTime, listProductFamilyOptions, showNotice} from '@hk/core';
import {SystemButton, SystemRowActions} from '@hk/ui';
import ProductGroupSpecificationFormDialog from '../components/ProductGroupSpecificationFormDialog.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue';
import {useProductGroupSpecifications} from '../composables/useProductGroupSpecifications';

const productFamilyOptions = ref([]);
const {
    loading,
    saving,
    listError,
    dialogError,
    rows,
    total,
    formOpen,
    formTitle,
    formModel,
    query,
    hasRows,
    fetchRows,
    openCreateForm,
    openEditForm,
    submitForm,
    removeRow,
    closeForm,
    resetFilters
} = useProductGroupSpecifications();
const props = withDefaults(defineProps(), {embedded: false});

async function fetchProductFamilyOptions() {
    try {
        const response = await listProductFamilyOptions();
        productFamilyOptions.value = response.data || [];
    } catch {
        productFamilyOptions.value = [];
    }
}

async function handleSearch() {
    query.pageNum = 1;
    await fetchRows();
}

async function handleReset() {
    resetFilters();
    await fetchRows();
}

async function handleDelete(id, productGroupName, specification) {
    if (await showNotice(`确认删除“${productGroupName} / ${specification}”产品组规格吗？`)) {
        await removeRow(id);
    }
}

onMounted(() => Promise.all([fetchRows(), fetchProductFamilyOptions()]));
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
/** @type {__VLS_StyleScopedClasses['group-specification-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-results']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-status']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-status']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-page']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band__actions']} */
;
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{class: ({'is-embedded': props.embedded})},
    ...{class: "group-specification-page basic-data-page system-standard-page"},
});
if (!props.embedded) {
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{class: "group-specification-page__header"},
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
        {onClick: (__VLS_ctx.openCreateForm)});
    const {default: __VLS_7} = __VLS_3.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_3;
}
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "group-specification-filter-band hk-panel basic-data-toolbar system-standard-filter-panel"},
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
        {onClick: (__VLS_ctx.openCreateForm)});
    const {default: __VLS_24} = __VLS_20.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_20;
}
{
    const {moreActions: __VLS_25} = __VLS_10.slots;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_26 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        serviceName: "basic-data",
        businessType: "productGroupSpecification",
        query: (__VLS_ctx.query),
        filename: "产品组规格.xlsx",
        hasRows: (__VLS_ctx.hasRows),
        embedded: true,
        updateSupport: true,
    }));
    const __VLS_27 = __VLS_26({
        ...{'onImported': {}},
        serviceName: "basic-data",
        businessType: "productGroupSpecification",
        query: (__VLS_ctx.query),
        filename: "产品组规格.xlsx",
        hasRows: (__VLS_ctx.hasRows),
        embedded: true,
        updateSupport: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_26));
    let __VLS_29;
    let __VLS_30;
    const __VLS_31 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchRows)});
    // @ts-ignore
    [query, hasRows, fetchRows,];
    var __VLS_28;
}
var __VLS_10;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "group-specification-results hk-panel basic-data-results system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "group-specification-table-wrap basic-data-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "group-specification-table"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "id",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "productGroupCode",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "productGroupName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "specification",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "specificationData",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "group-specification-table__operation system-table-operation-column"},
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
    (row.productGroupCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.productGroupName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.specification);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.specificationData || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-enabled' : 'is-disabled')},
        ...{class: "group-specification-status"},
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
                __VLS_ctx.handleDelete(row.id || 0, row.productGroupName, row.specification);
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_53} = __VLS_49.slots;
    var __VLS_49;
    var __VLS_36;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "group-specification-empty"},
    });
} else if (!__VLS_ctx.hasRows) {
    // @ts-ignore
    [hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "group-specification-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_54 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_55 = __VLS_54({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_54));
let __VLS_57;
let __VLS_58;
const __VLS_59 = ({change: {}},
    {onChange: (__VLS_ctx.fetchRows)});
// @ts-ignore
[query, query, fetchRows, total,];
var __VLS_56;
/** @type {[typeof ProductGroupSpecificationFormDialog, ]} */
;
// @ts-ignore
const __VLS_61 = __VLS_asFunctionalComponent(ProductGroupSpecificationFormDialog, new ProductGroupSpecificationFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    productFamilies: (__VLS_ctx.productFamilyOptions),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_62 = __VLS_61({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    productFamilies: (__VLS_ctx.productFamilyOptions),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_61));
let __VLS_64;
let __VLS_65;
const __VLS_66 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_67 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[dialogError, saving, formModel, formOpen, productFamilyOptions, formTitle, closeForm, submitForm,];
var __VLS_63;
/** @type {__VLS_StyleScopedClasses['is-embedded']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-page']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-filter-band']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-results']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-results']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-table']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-table__operation']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-status']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-empty']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

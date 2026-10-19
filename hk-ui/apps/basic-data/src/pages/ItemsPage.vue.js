/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {runtimeEnv} from '@hk/config/runtime';
import {onMounted, ref} from 'vue';
import {formatDisplayTime, listProductGroupOptions, showNotice} from '@hk/core';
import {SystemButton, SystemRowActions} from '@hk/ui';
import ItemFormDialog from '../components/ItemFormDialog.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import {useItems} from '../composables/useItems';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue';

const props = withDefaults(defineProps(), {
    embedded: false
});
const categoryLabels = {
    FINISHED: '成品', SEMI_FINISHED: '半成品', RAW_MATERIAL: '原材料'
};
const productGroups = ref([]);
const {
    loading,
    saving,
    listError,
    dialogError,
    rows,
    total,
    query,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    fetchItems,
    openCreateForm,
    openEditForm,
    submitForm,
    removeItem,
    closeForm,
    resetFilters
} = useItems();

async function fetchProductGroups() {
    try {
        const response = await listProductGroupOptions();
        productGroups.value = response.data || [];
    } catch {
        productGroups.value = [];
    }
}

async function handleSearch() {
    query.pageNum = 1;
    await fetchItems();
}

async function handleReset() {
    resetFilters();
    await fetchItems();
}

async function handleDelete(id, materialName) {
    if (await showNotice(`确认删除物料“${materialName}”吗？`)) {
        await removeItem(id);
    }
}

onMounted(() => Promise.all([fetchItems(), fetchProductGroups()]));
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    embedded: false
};
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['material-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['material-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['material-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['material-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['material-field']} */
;
/** @type {__VLS_StyleScopedClasses['material-field']} */
;
/** @type {__VLS_StyleScopedClasses['material-field']} */
;
/** @type {__VLS_StyleScopedClasses['material-results']} */
;
/** @type {__VLS_StyleScopedClasses['material-status']} */
;
/** @type {__VLS_StyleScopedClasses['material-status']} */
;
/** @type {__VLS_StyleScopedClasses['material-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['material-actions']} */
;
/** @type {__VLS_StyleScopedClasses['material-page']} */
;
/** @type {__VLS_StyleScopedClasses['material-page--embedded']} */
;
/** @type {__VLS_StyleScopedClasses['material-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['material-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['material-actions']} */
;
/** @type {__VLS_StyleScopedClasses['material-results']} */
;
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{class: ({'material-page--embedded is-embedded': props.embedded})},
    ...{class: "material-page basic-data-page system-standard-page"},
});
if (!props.embedded) {
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{class: "material-page__header"},
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.h1, __VLS_elements.h1)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
}
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel material-toolbar basic-data-toolbar system-standard-filter-panel"},
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.basicData),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_1 = __VLS_0({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.basicData),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({reset: {}},
    {onReset: (__VLS_ctx.handleReset)});
const __VLS_6 = ({search: {}},
    {onSearch: (__VLS_ctx.handleSearch)});
const {default: __VLS_7} = __VLS_2.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const {actions: __VLS_8} = __VLS_2.slots;
    const __VLS_9 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(__VLS_9, new __VLS_9({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_11 = __VLS_10({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    let __VLS_13;
    let __VLS_14;
    const __VLS_15 = ({click: {}},
        {onClick: (__VLS_ctx.openCreateForm)});
    const {default: __VLS_16} = __VLS_12.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_12;
}
{
    const {moreActions: __VLS_17} = __VLS_2.slots;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_18 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.hasRows),
        query: (__VLS_ctx.query),
        businessType: "item",
        embedded: true,
        filename: "物料主数据.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }));
    const __VLS_19 = __VLS_18({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.hasRows),
        query: (__VLS_ctx.query),
        businessType: "item",
        embedded: true,
        filename: "物料主数据.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_18));
    let __VLS_21;
    let __VLS_22;
    const __VLS_23 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchItems)});
    // @ts-ignore
    [query, hasRows, fetchItems,];
    var __VLS_20;
}
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel material-results basic-data-results system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "material-table-wrap basic-data-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "material-table"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "id",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "materialCode",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "materialName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "productGroupCode",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "productGroupName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "manufacturingEnabled",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "purchasingEnabled",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "materialCategory",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "unit",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "grade",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "packagingType",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "manufacturingCycle",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "purchasingCycle",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "keyMaterial",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "customSpecEnabled",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "material-table__operation system-table-operation-column"},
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
    (row.materialCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.materialName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.productGroupCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.productGroupName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.manufacturingEnabled === '1' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.purchasingEnabled === '1' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.categoryLabels[row.materialCategory] || row.materialCategory);
    // @ts-ignore
    [categoryLabels,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.unit);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.grade);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.packagingType);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.manufacturingCycle);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.purchasingCycle);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.keyMaterial === '1' ? 'is-enabled' : 'is-disabled')},
        ...{class: "material-status"},
    });
    (row.keyMaterial === '1' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.customSpecEnabled === '1' ? '已启用' : '未启用');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-enabled' : 'is-disabled')},
        ...{class: "material-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.createTime) || '-');
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
        ...{class: "system-table-operation-cell"},
    });
    const __VLS_25 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_26 = __VLS_asFunctionalComponent(__VLS_25, new __VLS_25({}));
    const __VLS_27 = __VLS_26({}, ...__VLS_functionalComponentArgsRest(__VLS_26));
    const {default: __VLS_29} = __VLS_28.slots;
    const __VLS_30 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_31 = __VLS_asFunctionalComponent(__VLS_30, new __VLS_30({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_32 = __VLS_31({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_31));
    let __VLS_34;
    let __VLS_35;
    const __VLS_36 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row.id || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_37} = __VLS_33.slots;
    var __VLS_33;
    const __VLS_38 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_39 = __VLS_asFunctionalComponent(__VLS_38, new __VLS_38({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_40 = __VLS_39({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_39));
    let __VLS_42;
    let __VLS_43;
    const __VLS_44 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(row.id || 0, row.materialName);
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_45} = __VLS_41.slots;
    var __VLS_41;
    var __VLS_28;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "material-empty"},
    });
} else if (!__VLS_ctx.hasRows) {
    // @ts-ignore
    [hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "material-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_46 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_47 = __VLS_46({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_46));
let __VLS_49;
let __VLS_50;
const __VLS_51 = ({change: {}},
    {onChange: (__VLS_ctx.fetchItems)});
// @ts-ignore
[query, query, fetchItems, total,];
var __VLS_48;
/** @type {[typeof ItemFormDialog, ]} */
;
// @ts-ignore
const __VLS_53 = __VLS_asFunctionalComponent(ItemFormDialog, new ItemFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    productGroups: (__VLS_ctx.productGroups),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_54 = __VLS_53({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    productGroups: (__VLS_ctx.productGroups),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_53));
let __VLS_56;
let __VLS_57;
const __VLS_58 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_59 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[dialogError, saving, formModel, formOpen, productGroups, formTitle, closeForm, submitForm,];
var __VLS_55;
/** @type {__VLS_StyleScopedClasses['material-page--embedded']} */
;
/** @type {__VLS_StyleScopedClasses['is-embedded']} */
;
/** @type {__VLS_StyleScopedClasses['material-page']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['material-page__header']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['material-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['material-results']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-results']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['material-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['material-table']} */
;
/** @type {__VLS_StyleScopedClasses['material-table__operation']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['material-status']} */
;
/** @type {__VLS_StyleScopedClasses['material-status']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */
;
/** @type {__VLS_StyleScopedClasses['material-empty']} */
;
/** @type {__VLS_StyleScopedClasses['material-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

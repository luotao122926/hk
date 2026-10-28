/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import { runtimeEnv } from '@hk/config/runtime';
import { onMounted } from 'vue';
import { formatDisplayTime, showNotice } from '@hk/core';
import { SystemButton, SystemRowActions } from '@hk/ui';
import ItemFormDialog from '../components/ItemFormDialog.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import { useItems } from '../composables/useItems';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue';
const { defineProps, withDefaults, } = {};
const props = withDefaults(defineProps(), {
    embedded: false
});
const { loading, saving, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel, fetchItems, openCreateForm, openEditForm, submitForm, removeItem, closeForm, resetFilters } = useItems();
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
onMounted(fetchItems);
const __VLS_defaults = {
    embedded: false
};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(runtimeEnv, {});
// @ts-ignore
__VLS_withDotValue(loading, {});
// @ts-ignore
__VLS_withDotValue(hasRows, {});
// @ts-ignore
__VLS_withDotValue(query, {});
void {};
/** @type {__VLS_StyleScopedClasses['material-status']} */ ;
/** @type {__VLS_StyleScopedClasses['material-status']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.main, __VLS_intrinsics.main)({
    ...{ class: ({ 'is-embedded': props.embedded }) },
    ...{ class: "material-page basic-data-page system-standard-page" },
});
/** @type {__VLS_StyleScopedClasses['is-embedded']} */ ;
/** @type {__VLS_StyleScopedClasses['material-page']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{ class: "hk-panel material-toolbar basic-data-toolbar system-standard-filter-panel" },
});
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['material-toolbar']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-toolbar']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
const __VLS_0 = SystemDynamicQueryBar || SystemDynamicQueryBar;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{ 'onReset': {} }, ...{ 'onSearch': {} }, enumServicePrefix: (runtimeEnv.value.prefixes.basicData), loading: (loading.value), query: (query.value),
}));
const __VLS_2 = __VLS_1({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (runtimeEnv.value.prefixes.basicData),
    loading: (loading.value),
    query: (query.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.reset} */
    onReset: (handleReset),
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.search} */
    onSearch: (handleSearch),
};
void __VLS_7;
const { default: __VLS_8 } = __VLS_nonNull(__VLS_3.slots);
{
    const { actions: __VLS_9 } = __VLS_nonNull(__VLS_3.slots);
    let __VLS_10;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_11 = __VLS_asFunctionalComponent1(__VLS_10, new __VLS_10({
        // @ts-ignore
        ...{ 'onClick': {} }, dataButtonName: "新增", variant: "primary",
    }));
    const __VLS_12 = __VLS_11({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_11));
    let __VLS_15;
    const __VLS_16 = {
        /** @type {typeof __VLS_15.click} */
        onClick: (__VLS_unwrap(openCreateForm, {})),
    };
    void __VLS_16;
    const { default: __VLS_17 } = __VLS_nonNull(__VLS_13.slots);
    // @ts-ignore
    [runtimeEnv, loading, query, openCreateForm,];
    var __VLS_13;
    var __VLS_14;
    // @ts-ignore
    [];
}
{
    const { moreActions: __VLS_18 } = __VLS_nonNull(__VLS_3.slots);
    const __VLS_19 = SystemExcelActions;
    // @ts-ignore
    const __VLS_20 = __VLS_asFunctionalComponent1(__VLS_19, new __VLS_19({
        // @ts-ignore
        ...{ 'onImported': {} }, hasRows: (hasRows.value), query: (query.value), businessType: "item", embedded: true, filename: "物料主数据.xlsx", serviceName: "basic-data", updateSupport: true,
    }));
    const __VLS_21 = __VLS_20({
        ...{ 'onImported': {} },
        hasRows: (hasRows.value),
        query: (query.value),
        businessType: "item",
        embedded: true,
        filename: "物料主数据.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_20));
    let __VLS_24;
    const __VLS_25 = {
        /** @type {typeof __VLS_24.imported} */
        onImported: (__VLS_unwrap(fetchItems, {})),
    };
    void __VLS_25;
    var __VLS_22;
    var __VLS_23;
    // @ts-ignore
    [query, hasRows, fetchItems,];
}
// @ts-ignore
[];
var __VLS_3;
var __VLS_4;
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{ class: "hk-panel material-results basic-data-results system-standard-results-panel" },
});
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['material-results']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-results']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{ class: "material-table-wrap basic-data-table-wrap system-table-layout-wrap" },
});
/** @type {__VLS_StyleScopedClasses['material-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.table, __VLS_intrinsics.table)({
    ...{ class: "material-table" },
});
/** @type {__VLS_StyleScopedClasses['material-table']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.thead, __VLS_intrinsics.thead)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.tr, __VLS_intrinsics.tr)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "itemCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "itemName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "productFamilyName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "itemCategory",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "uom",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "makeOrBuy",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "mfgLeadTimeDays",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "purLeadTimeDays",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "maintainValidFrom",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "maintainValidTo",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "substituteFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "shelfLife",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "enabledFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "phantomFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "packagingFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "criticalItemFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "expiryCostRate",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "unitCost",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "remark",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    ...{ class: "material-table__operation system-table-operation-column" },
});
/** @type {__VLS_StyleScopedClasses['material-table__operation']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.tbody, __VLS_intrinsics.tbody)({});
const __VLS_26 = __VLS_tryAsConstant((__VLS_unwrap(rows, {})));
for (const [row] of __VLS_vFor(__VLS_nonNull(__VLS_26))) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.tr, __VLS_intrinsics.tr)({
        key: (row.id),
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.itemCode);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.itemName);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.productFamilyName);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.itemCategory);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.uom);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.makeOrBuy);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.mfgLeadTimeDays);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.purLeadTimeDays);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.maintainValidFrom ? __VLS_unwrap(formatDisplayTime, {})(row.maintainValidFrom).slice(0, 10) : '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.maintainValidTo ? __VLS_unwrap(formatDisplayTime, {})(row.maintainValidTo).slice(0, 10) : '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.substituteFlag);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.shelfLife);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.enabledFlag);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.phantomFlag ? '是' : '否');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.packagingFlag ? '是' : '否');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.criticalItemFlag ? '是' : '否');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.expiryCostRate ?? '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.unitCost ?? '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.status === '0' ? '启用' : '停用');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (__VLS_unwrap(formatDisplayTime, {})(row.createTime) || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.remark || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({
        ...{ class: "system-table-operation-cell" },
    });
    /** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */ ;
    let __VLS_27;
    /** @ts-ignore @type { | typeof __VLS_components.SystemRowActions | typeof __VLS_components.SystemRowActions} */
    SystemRowActions;
    // @ts-ignore
    const __VLS_28 = __VLS_asFunctionalComponent1(__VLS_27, new __VLS_27({
    // @ts-ignore
    }));
    const __VLS_29 = __VLS_28({}, ...__VLS_functionalComponentArgsRest(__VLS_28));
    const { default: __VLS_32 } = __VLS_nonNull(__VLS_30.slots);
    let __VLS_33;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent1(__VLS_33, new __VLS_33({
        // @ts-ignore
        ...{ 'onClick': {} }, dataButtonName: "编辑", variant: "ghost",
    }));
    const __VLS_35 = __VLS_34({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    let __VLS_38;
    const __VLS_39 = {
        /** @type {typeof __VLS_38.click} */
        onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(openEditForm, {})(row.id || ''));
            // @ts-ignore
            [rows, formatDisplayTime, formatDisplayTime, formatDisplayTime, openEditForm,];
        },
    };
    void __VLS_39;
    const { default: __VLS_40 } = __VLS_nonNull(__VLS_36.slots);
    // @ts-ignore
    [];
    var __VLS_36;
    var __VLS_37;
    let __VLS_41;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_42 = __VLS_asFunctionalComponent1(__VLS_41, new __VLS_41({
        // @ts-ignore
        ...{ 'onClick': {} }, dataButtonName: "删除", variant: "danger",
    }));
    const __VLS_43 = __VLS_42({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_42));
    let __VLS_46;
    const __VLS_47 = {
        /** @type {typeof __VLS_46.click} */
        onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (handleDelete(row.id || 0, row.itemName));
            // @ts-ignore
            [];
        },
    };
    void __VLS_47;
    const { default: __VLS_48 } = __VLS_nonNull(__VLS_44.slots);
    // @ts-ignore
    [];
    var __VLS_44;
    var __VLS_45;
    // @ts-ignore
    [];
    var __VLS_30;
    // @ts-ignore
    [];
}
if (loading.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{ class: "material-empty" },
    });
    /** @type {__VLS_StyleScopedClasses['material-empty']} */ ;
}
else if (!hasRows.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{ class: "material-empty" },
    });
    /** @type {__VLS_StyleScopedClasses['material-empty']} */ ;
}
const __VLS_49 = SystemPagination;
// @ts-ignore
const __VLS_50 = __VLS_asFunctionalComponent1(__VLS_49, new __VLS_49({
    // @ts-ignore
    ...{ 'onChange': {} }, pageNum: (query.value.pageNum), pageSize: (query.value.pageSize), total: (__VLS_unwrap(total, {})),
}));
const __VLS_51 = __VLS_50({
    ...{ 'onChange': {} },
    pageNum: (query.value.pageNum),
    pageSize: (query.value.pageSize),
    total: (__VLS_unwrap(total, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_50));
let __VLS_54;
const __VLS_55 = {
    /** @type {typeof __VLS_54.change} */
    onChange: (__VLS_unwrap(fetchItems, {})),
};
void __VLS_55;
var __VLS_52;
var __VLS_53;
const __VLS_56 = ItemFormDialog;
// @ts-ignore
const __VLS_57 = __VLS_asFunctionalComponent1(__VLS_56, new __VLS_56({
    // @ts-ignore
    ...{ 'onClose': {} }, ...{ 'onSubmit': {} }, errorMessage: (__VLS_unwrap(dialogError, {})), loading: (__VLS_unwrap(saving, {})), modelValue: (__VLS_unwrap(formModel, {})), open: (__VLS_unwrap(formOpen, {})), title: (__VLS_unwrap(formTitle, {})),
}));
const __VLS_58 = __VLS_57({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_unwrap(dialogError, {})),
    loading: (__VLS_unwrap(saving, {})),
    modelValue: (__VLS_unwrap(formModel, {})),
    open: (__VLS_unwrap(formOpen, {})),
    title: (__VLS_unwrap(formTitle, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_57));
let __VLS_61;
const __VLS_62 = {
    /** @type {typeof __VLS_61.close} */
    onClose: (__VLS_unwrap(closeForm, {})),
};
void __VLS_62;
const __VLS_63 = {
    /** @type {typeof __VLS_61.submit} */
    onSubmit: (__VLS_unwrap(submitForm, {})),
};
void __VLS_63;
var __VLS_59;
var __VLS_60;
// @ts-ignore
[loading, query, query, hasRows, fetchItems, total, dialogError, saving, formModel, formOpen, formTitle, closeForm, submitForm,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import { runtimeEnv } from '@hk/config/runtime';
import { onMounted, ref } from 'vue';
import { formatDisplayTime, listItemOptions, showNotice } from '@hk/core';
import { SystemButton, SystemRowActions } from '@hk/ui';
import ItemSubstituteFormDialog from '../components/ItemSubstituteFormDialog.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue';
import { useItemSubstitutes } from '../composables/useItemSubstitutes';
const { defineProps, withDefaults, } = {};
const itemOptions = ref([]);
const { loading, saving, listError, dialogError, rows, total, formOpen, formTitle, formModel, query, hasRows, fetchRows, openCreateForm, openEditForm, submitForm, removeRow, closeForm, resetFilters } = useItemSubstitutes();
const props = withDefaults(defineProps(), { embedded: false });
async function fetchItemOptions() {
    try {
        const response = await listItemOptions();
        itemOptions.value = response.data || [];
    }
    catch {
        itemOptions.value = [];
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
async function handleDelete(id, itemName, substituteItemName) {
    if (await showNotice(`确认删除“${itemName} → ${substituteItemName}”替代关系吗？`)) {
        await removeRow(id);
    }
}
onMounted(() => Promise.all([fetchRows(), fetchItemOptions()]));
const __VLS_defaults = { embedded: false };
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
/** @type {__VLS_StyleScopedClasses['substitute-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-results']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-status']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-status']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-page']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-filter-band__actions']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.main, __VLS_intrinsics.main)({
    ...{ class: ({ 'is-embedded': props.embedded }) },
    ...{ class: "substitute-page basic-data-page system-standard-page" },
});
/** @type {__VLS_StyleScopedClasses['is-embedded']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-page']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
if (!props.embedded) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.header, __VLS_intrinsics.header)({
        ...{ class: "substitute-page__header" },
    });
    /** @type {__VLS_StyleScopedClasses['substitute-page__header']} */ ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.h1, __VLS_intrinsics.h1)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({});
    let __VLS_0;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
        // @ts-ignore
        ...{ 'onClick': {} }, variant: "primary",
    }));
    const __VLS_2 = __VLS_1({
        ...{ 'onClick': {} },
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    let __VLS_5;
    const __VLS_6 = {
        /** @type {typeof __VLS_5.click} */
        onClick: (__VLS_unwrap(openCreateForm, {})),
    };
    void __VLS_6;
    const { default: __VLS_7 } = __VLS_nonNull(__VLS_3.slots);
    // @ts-ignore
    [openCreateForm,];
    var __VLS_3;
    var __VLS_4;
}
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{ class: "substitute-filter-band hk-panel basic-data-toolbar system-standard-filter-panel" },
});
/** @type {__VLS_StyleScopedClasses['substitute-filter-band']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-toolbar']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
const __VLS_8 = SystemDynamicQueryBar || SystemDynamicQueryBar;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent1(__VLS_8, new __VLS_8({
    // @ts-ignore
    ...{ 'onReset': {} }, ...{ 'onSearch': {} }, enumServicePrefix: (runtimeEnv.value.prefixes.basicData), loading: (loading.value), query: (query.value),
}));
const __VLS_10 = __VLS_9({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (runtimeEnv.value.prefixes.basicData),
    loading: (loading.value),
    query: (query.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_13;
const __VLS_14 = {
    /** @type {typeof __VLS_13.reset} */
    onReset: (handleReset),
};
void __VLS_14;
const __VLS_15 = {
    /** @type {typeof __VLS_13.search} */
    onSearch: (handleSearch),
};
void __VLS_15;
const { default: __VLS_16 } = __VLS_nonNull(__VLS_11.slots);
{
    const { actions: __VLS_17 } = __VLS_nonNull(__VLS_11.slots);
    let __VLS_18;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_19 = __VLS_asFunctionalComponent1(__VLS_18, new __VLS_18({
        // @ts-ignore
        ...{ 'onClick': {} }, dataButtonName: "新增", variant: "primary",
    }));
    const __VLS_20 = __VLS_19({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_19));
    let __VLS_23;
    const __VLS_24 = {
        /** @type {typeof __VLS_23.click} */
        onClick: (__VLS_unwrap(openCreateForm, {})),
    };
    void __VLS_24;
    const { default: __VLS_25 } = __VLS_nonNull(__VLS_21.slots);
    // @ts-ignore
    [openCreateForm, runtimeEnv, loading, query,];
    var __VLS_21;
    var __VLS_22;
    // @ts-ignore
    [];
}
{
    const { moreActions: __VLS_26 } = __VLS_nonNull(__VLS_11.slots);
    const __VLS_27 = SystemExcelActions;
    // @ts-ignore
    const __VLS_28 = __VLS_asFunctionalComponent1(__VLS_27, new __VLS_27({
        // @ts-ignore
        ...{ 'onImported': {} }, hasRows: (hasRows.value), query: (query.value), businessType: "itemSubstitute", embedded: true, filename: "物料替代料.xlsx", serviceName: "basic-data", updateSupport: true,
    }));
    const __VLS_29 = __VLS_28({
        ...{ 'onImported': {} },
        hasRows: (hasRows.value),
        query: (query.value),
        businessType: "itemSubstitute",
        embedded: true,
        filename: "物料替代料.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_28));
    let __VLS_32;
    const __VLS_33 = {
        /** @type {typeof __VLS_32.imported} */
        onImported: (__VLS_unwrap(fetchRows, {})),
    };
    void __VLS_33;
    var __VLS_30;
    var __VLS_31;
    // @ts-ignore
    [query, hasRows, fetchRows,];
}
// @ts-ignore
[];
var __VLS_11;
var __VLS_12;
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{ class: "substitute-results hk-panel basic-data-results system-standard-results-panel" },
});
/** @type {__VLS_StyleScopedClasses['substitute-results']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-results']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{ class: "substitute-table-wrap basic-data-table-wrap system-table-layout-wrap" },
});
/** @type {__VLS_StyleScopedClasses['substitute-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.table, __VLS_intrinsics.table)({
    ...{ class: "substitute-table" },
});
/** @type {__VLS_StyleScopedClasses['substitute-table']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.thead, __VLS_intrinsics.thead)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.tr, __VLS_intrinsics.tr)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "primaryItemCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "primaryItemName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "substituteItemCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "substituteItemName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "effectiveFrom",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "effectiveTo",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "altPriority",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "drawQty",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "dmdUsageRule",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "enabledFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "subExtraCost",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    ...{ class: "substitute-table__operation system-table-operation-column" },
});
/** @type {__VLS_StyleScopedClasses['substitute-table__operation']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.tbody, __VLS_intrinsics.tbody)({});
const __VLS_34 = __VLS_tryAsConstant((__VLS_unwrap(rows, {})));
for (const [row] of __VLS_vFor(__VLS_nonNull(__VLS_34))) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.tr, __VLS_intrinsics.tr)({
        key: (row.id),
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.primaryItemCode);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.primaryItemName || row.primaryItemCode);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.substituteItemCode);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.substituteItemName);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (__VLS_unwrap(formatDisplayTime, {})(row.effectiveFrom) || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (__VLS_unwrap(formatDisplayTime, {})(row.effectiveTo) || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.altPriority);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.drawQty);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.dmdUsageRule || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.enabledFlag);
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.subExtraCost ?? '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{ class: (row.status === '0' ? 'is-enabled' : 'is-disabled') },
        ...{ class: "substitute-status" },
    });
    /** @type {__VLS_StyleScopedClasses['substitute-status']} */ ;
    (row.status === '0' ? '启用' : '停用');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (__VLS_unwrap(formatDisplayTime, {})(row.createTime) || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({
        ...{ class: "system-table-operation-cell" },
    });
    /** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */ ;
    let __VLS_35;
    /** @ts-ignore @type { | typeof __VLS_components.SystemRowActions | typeof __VLS_components.SystemRowActions} */
    SystemRowActions;
    // @ts-ignore
    const __VLS_36 = __VLS_asFunctionalComponent1(__VLS_35, new __VLS_35({
    // @ts-ignore
    }));
    const __VLS_37 = __VLS_36({}, ...__VLS_functionalComponentArgsRest(__VLS_36));
    const { default: __VLS_40 } = __VLS_nonNull(__VLS_38.slots);
    let __VLS_41;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_42 = __VLS_asFunctionalComponent1(__VLS_41, new __VLS_41({
        // @ts-ignore
        ...{ 'onClick': {} }, dataButtonName: "编辑", variant: "ghost",
    }));
    const __VLS_43 = __VLS_42({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_42));
    let __VLS_46;
    const __VLS_47 = {
        /** @type {typeof __VLS_46.click} */
        onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(openEditForm, {})(row.id || ''));
            // @ts-ignore
            [rows, formatDisplayTime, formatDisplayTime, formatDisplayTime, openEditForm,];
        },
    };
    void __VLS_47;
    const { default: __VLS_48 } = __VLS_nonNull(__VLS_44.slots);
    // @ts-ignore
    [];
    var __VLS_44;
    var __VLS_45;
    let __VLS_49;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_50 = __VLS_asFunctionalComponent1(__VLS_49, new __VLS_49({
        // @ts-ignore
        ...{ 'onClick': {} }, dataButtonName: "删除", variant: "danger",
    }));
    const __VLS_51 = __VLS_50({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_50));
    let __VLS_54;
    const __VLS_55 = {
        /** @type {typeof __VLS_54.click} */
        onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (handleDelete(row.id || 0, row.primaryItemName || row.primaryItemCode, row.substituteItemName || row.substituteItemCode));
            // @ts-ignore
            [];
        },
    };
    void __VLS_55;
    const { default: __VLS_56 } = __VLS_nonNull(__VLS_52.slots);
    // @ts-ignore
    [];
    var __VLS_52;
    var __VLS_53;
    // @ts-ignore
    [];
    var __VLS_38;
    // @ts-ignore
    [];
}
if (loading.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{ class: "substitute-empty" },
    });
    /** @type {__VLS_StyleScopedClasses['substitute-empty']} */ ;
}
else if (!hasRows.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{ class: "substitute-empty" },
    });
    /** @type {__VLS_StyleScopedClasses['substitute-empty']} */ ;
}
const __VLS_57 = SystemPagination;
// @ts-ignore
const __VLS_58 = __VLS_asFunctionalComponent1(__VLS_57, new __VLS_57({
    // @ts-ignore
    ...{ 'onChange': {} }, pageNum: (query.value.pageNum), pageSize: (query.value.pageSize), total: (__VLS_unwrap(total, {})),
}));
const __VLS_59 = __VLS_58({
    ...{ 'onChange': {} },
    pageNum: (query.value.pageNum),
    pageSize: (query.value.pageSize),
    total: (__VLS_unwrap(total, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_58));
let __VLS_62;
const __VLS_63 = {
    /** @type {typeof __VLS_62.change} */
    onChange: (__VLS_unwrap(fetchRows, {})),
};
void __VLS_63;
var __VLS_60;
var __VLS_61;
const __VLS_64 = ItemSubstituteFormDialog;
// @ts-ignore
const __VLS_65 = __VLS_asFunctionalComponent1(__VLS_64, new __VLS_64({
    // @ts-ignore
    ...{ 'onClose': {} }, ...{ 'onSubmit': {} }, errorMessage: (__VLS_unwrap(dialogError, {})), items: (__VLS_unwrap(itemOptions, {})), loading: (__VLS_unwrap(saving, {})), modelValue: (__VLS_unwrap(formModel, {})), open: (__VLS_unwrap(formOpen, {})), title: (__VLS_unwrap(formTitle, {})),
}));
const __VLS_66 = __VLS_65({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_unwrap(dialogError, {})),
    items: (__VLS_unwrap(itemOptions, {})),
    loading: (__VLS_unwrap(saving, {})),
    modelValue: (__VLS_unwrap(formModel, {})),
    open: (__VLS_unwrap(formOpen, {})),
    title: (__VLS_unwrap(formTitle, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_65));
let __VLS_69;
const __VLS_70 = {
    /** @type {typeof __VLS_69.close} */
    onClose: (__VLS_unwrap(closeForm, {})),
};
void __VLS_70;
const __VLS_71 = {
    /** @type {typeof __VLS_69.submit} */
    onSubmit: (__VLS_unwrap(submitForm, {})),
};
void __VLS_71;
var __VLS_67;
var __VLS_68;
// @ts-ignore
[loading, query, query, hasRows, fetchRows, total, dialogError, itemOptions, saving, formModel, formOpen, formTitle, closeForm, submitForm,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

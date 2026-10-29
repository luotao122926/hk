/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {onMounted} from 'vue';
import {runtimeEnv} from '@hk/config/runtime';
import {formatDisplayTime, showNotice} from '@hk/core';
import {SystemButton, SystemRowActions} from '@hk/ui';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue';
import ItemWarehouseFormDialog from '../components/ItemWarehouseFormDialog.vue';
import {useItemWarehouses} from '../composables/useItemWarehouses';

const {defineProps, withDefaults,} = {};
const props = withDefaults(defineProps(), {embedded: false});
const {
    loading,
    saving,
    detailLoading,
    dialogError,
    rows,
    total,
    query,
    formOpen,
    formTitle,
    formModel,
    hasRows,
    fetchRows,
    openCreate,
    openEdit,
    submitForm,
    removeRow,
    resetQuery
} = useItemWarehouses();

async function search() {
    query.pageNum = 1;
    await fetchRows();
}

async function remove(id) {
    if (await showNotice('确认删除所选物料仓库关系吗？')) {
        await removeRow(id);
    }
}

onMounted(fetchRows);
const __VLS_defaults = {embedded: false};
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
// @ts-ignore
__VLS_withDotValue(saving, {});
// @ts-ignore
__VLS_withDotValue(formOpen, {});
__VLS_asFunctionalElement1(__VLS_intrinsics.main, __VLS_intrinsics.main)({
    ...{class: "basic-data-page system-standard-page"},
    ...{class: ({'is-embedded': props.embedded})},
});
/** @type {__VLS_StyleScopedClasses['basic-data-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['is-embedded']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{class: "hk-panel basic-data-toolbar system-standard-filter-panel"},
});
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
const __VLS_0 = SystemDynamicQueryBar || SystemDynamicQueryBar;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{'onSearch': {}}, ...{'onReset': {}},
    query: (query.value),
    loading: (loading.value),
    enumServicePrefix: (runtimeEnv.value.prefixes.basicData),
}));
const __VLS_2 = __VLS_1({
    ...{'onSearch': {}},
    ...{'onReset': {}},
    query: (query.value),
    loading: (loading.value),
    enumServicePrefix: (runtimeEnv.value.prefixes.basicData),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.search} */
    onSearch: (search),
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.reset} */
    onReset: (__VLS_unwrap(resetQuery, {})),
};
void __VLS_7;
const {default: __VLS_8} = __VLS_nonNull(__VLS_3.slots);
{
    const {actions: __VLS_9} = __VLS_nonNull(__VLS_3.slots);
    let __VLS_10;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_11 = __VLS_asFunctionalComponent1(__VLS_10, new __VLS_10({
        // @ts-ignore
        ...{'onClick': {}}, dataButtonName: "新增", variant: "primary",
    }));
    const __VLS_12 = __VLS_11({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_11));
    let __VLS_15;
    const __VLS_16 = {
        /** @type {typeof __VLS_15.click} */
        onClick: (__VLS_unwrap(openCreate, {})),
    };
    void __VLS_16;
    const {default: __VLS_17} = __VLS_nonNull(__VLS_13.slots);
    // @ts-ignore
    [query, loading, runtimeEnv, resetQuery, openCreate,];
    var __VLS_13;
    var __VLS_14;
    // @ts-ignore
    [];
}
{
    const {moreActions: __VLS_18} = __VLS_nonNull(__VLS_3.slots);
    const __VLS_19 = SystemExcelActions;
    // @ts-ignore
    const __VLS_20 = __VLS_asFunctionalComponent1(__VLS_19, new __VLS_19({
        // @ts-ignore
        ...{'onImported': {}},
        hasRows: (hasRows.value),
        query: (query.value),
        businessType: "itemWarehouse",
        embedded: true,
        filename: "物料仓库关系.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }));
    const __VLS_21 = __VLS_20({
        ...{'onImported': {}},
        hasRows: (hasRows.value),
        query: (query.value),
        businessType: "itemWarehouse",
        embedded: true,
        filename: "物料仓库关系.xlsx",
        serviceName: "basic-data",
        updateSupport: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_20));
    let __VLS_24;
    const __VLS_25 = {
        /** @type {typeof __VLS_24.imported} */
        onImported: (__VLS_unwrap(fetchRows, {})),
    };
    void __VLS_25;
    var __VLS_22;
    var __VLS_23;
    // @ts-ignore
    [query, hasRows, fetchRows,];
}
// @ts-ignore
[];
var __VLS_3;
var __VLS_4;
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{class: "hk-panel basic-data-results system-standard-results-panel"},
});
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-results']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "basic-data-table-wrap system-table-layout-wrap"},
});
/** @type {__VLS_StyleScopedClasses['basic-data-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.table, __VLS_intrinsics.table)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.thead, __VLS_intrinsics.thead)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.tr, __VLS_intrinsics.tr)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "itemCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "itemName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "warehouseCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "warehouseName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "orgCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "orgName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "createBy",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "updateBy",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "updateTime",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    'data-column-code': "remark",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.th, __VLS_intrinsics.th)({
    ...{class: "system-table-operation-column"},
});
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.tbody, __VLS_intrinsics.tbody)({});
const __VLS_26 = __VLS_tryAsConstant((__VLS_unwrap(rows, {})));
for (const [row] of __VLS_vFor(__VLS_nonNull(__VLS_26))) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.tr, __VLS_intrinsics.tr)({
        key: (row.id),
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.itemCode || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.itemName || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.warehouseCode || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.warehouseName || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.orgCode || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.orgName || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.status === '0' ? '启用' : '停用');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.createBy || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (__VLS_unwrap(formatDisplayTime, {})(row.createTime) || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.updateBy || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (__VLS_unwrap(formatDisplayTime, {})(row.updateTime) || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({});
    (row.remark || '-');
    __VLS_asFunctionalElement1(__VLS_intrinsics.td, __VLS_intrinsics.td)({
        ...{class: "system-table-operation-cell"},
    });
    /** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */
    ;
    let __VLS_27;
    /** @ts-ignore @type { | typeof __VLS_components.SystemRowActions | typeof __VLS_components.SystemRowActions} */
    SystemRowActions;
    // @ts-ignore
    const __VLS_28 = __VLS_asFunctionalComponent1(__VLS_27, new __VLS_27({
        // @ts-ignore
    }));
    const __VLS_29 = __VLS_28({}, ...__VLS_functionalComponentArgsRest(__VLS_28));
    const {default: __VLS_32} = __VLS_nonNull(__VLS_30.slots);
    let __VLS_33;
    /** @ts-ignore @type { | typeof __VLS_components.SystemButton | typeof __VLS_components.SystemButton} */
    SystemButton;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent1(__VLS_33, new __VLS_33({
        // @ts-ignore
        ...{'onClick': {}}, dataButtonName: "编辑", variant: "ghost",
    }));
    const __VLS_35 = __VLS_34({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    let __VLS_38;
    const __VLS_39 = {
        /** @type {typeof __VLS_38.click} */
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                return (__VLS_unwrap(openEdit, {})(row.id));
                // @ts-ignore
                [rows, formatDisplayTime, formatDisplayTime, openEdit,];
            },
    };
    void __VLS_39;
    const {default: __VLS_40} = __VLS_nonNull(__VLS_36.slots);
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
        ...{'onClick': {}}, dataButtonName: "删除", variant: "danger",
    }));
    const __VLS_43 = __VLS_42({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_42));
    let __VLS_46;
    const __VLS_47 = {
        /** @type {typeof __VLS_46.click} */
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                return (remove(row.id));
                // @ts-ignore
                [];
            },
    };
    void __VLS_47;
    const {default: __VLS_48} = __VLS_nonNull(__VLS_44.slots);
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
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({});
} else if (!hasRows.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({});
}
const __VLS_49 = SystemPagination;
// @ts-ignore
const __VLS_50 = __VLS_asFunctionalComponent1(__VLS_49, new __VLS_49({
    // @ts-ignore
    ...{'onChange': {}},
    pageNum: (query.value.pageNum),
    pageSize: (query.value.pageSize),
    total: (__VLS_unwrap(total, {})),
}));
const __VLS_51 = __VLS_50({
    ...{'onChange': {}},
    pageNum: (query.value.pageNum),
    pageSize: (query.value.pageSize),
    total: (__VLS_unwrap(total, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_50));
let __VLS_54;
const __VLS_55 = {
    /** @type {typeof __VLS_54.change} */
    onChange: (__VLS_unwrap(fetchRows, {})),
};
void __VLS_55;
var __VLS_52;
var __VLS_53;
const __VLS_56 = ItemWarehouseFormDialog;
// @ts-ignore
const __VLS_57 = __VLS_asFunctionalComponent1(__VLS_56, new __VLS_56({
    // @ts-ignore
    ...{'onClose': {}}, ...{'onSubmit': {}},
    open: (formOpen.value),
    loading: (saving.value || __VLS_unwrap(detailLoading, {})),
    title: (__VLS_unwrap(formTitle, {})),
    errorMessage: (__VLS_unwrap(dialogError, {})),
    modelValue: (__VLS_unwrap(formModel, {})),
}));
const __VLS_58 = __VLS_57({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (formOpen.value),
    loading: (saving.value || __VLS_unwrap(detailLoading, {})),
    title: (__VLS_unwrap(formTitle, {})),
    errorMessage: (__VLS_unwrap(dialogError, {})),
    modelValue: (__VLS_unwrap(formModel, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_57));
let __VLS_61;
const __VLS_62 = {
    /** @type {typeof __VLS_61.close} */
    onClose: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (formOpen.value = false);
            // @ts-ignore
            [query, query, loading, hasRows, fetchRows, total, formOpen, formOpen, saving, detailLoading, formTitle, dialogError, formModel,];
        },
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
[submitForm,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

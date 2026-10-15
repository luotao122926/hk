/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { DataType } from '@hk/core';
import { onMounted } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { SystemRowActions } from '@hk/ui';
import { showNotice } from '@hk/core';
import { getService, runtimeEnv } from '@hk/config/runtime';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemCalculationRuleFormDialog from '../components/SystemCalculationRuleFormDialog.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemPagination from '../components/SystemPagination.vue';
import { useSystemCalculationRules } from '../composables/useSystemCalculationRules';
const service = getService('system');
const { loading, saving, validating, testing, listError, dialogError, validationMessage, testError, testResult, rows, total, hasRows, query, formOpen, formTitle, formModel, fetchRules, openCreateForm, openEditForm, submitForm, validateDraft, testDraft, removeRule, closeForm, resetFilters } = useSystemCalculationRules();
async function handleSearch() {
    query.pageNum = 1;
    await fetchRules();
}
async function handleReset() {
    resetFilters();
    await fetchRules();
}
async function handleDelete(ruleId, ruleName) {
    if (await showNotice(`确认删除计算规则“${ruleName}”吗？`)) {
        await removeRule(ruleId);
    }
}
onMounted(fetchRules);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['calculation-rule-status']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-status']} */ ;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 计算规则`),
    description: "配置输入参数和计算公式，并通过在线测试验证计算结果。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 计算规则`),
    description: "配置输入参数和计算公式，并通过在线测试验证计算结果。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "calculation-rule-page system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_7 = __VLS_6({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({ reset: {} },
    { onReset: (__VLS_ctx.handleReset) });
const __VLS_12 = ({ search: {} },
    { onSearch: (__VLS_ctx.handleSearch) });
const { default: __VLS_13 } = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const { actions: __VLS_14 } = __VLS_8.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ click: {} },
        { onClick: (__VLS_ctx.openCreateForm) });
    const { default: __VLS_21 } = __VLS_17.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_17;
}
{
    const { moreActions: __VLS_22 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "calculationRule",
        embedded: true,
        filename: "计算规则.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "calculationRule",
        embedded: true,
        filename: "计算规则.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({ imported: {} },
        { onImported: (__VLS_ctx.fetchRules) });
    const { default: __VLS_29 } = __VLS_25.slots;
    // @ts-ignore
    [query, rows, fetchRules,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "重置",
        variant: "ghost",
    }));
    const __VLS_31 = __VLS_30({
        ...{ 'onClick': {} },
        dataButtonName: "重置",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({ click: {} },
        { onClick: (__VLS_ctx.handleReset) });
    const { default: __VLS_36 } = __VLS_32.slots;
    // @ts-ignore
    [handleReset,];
    var __VLS_32;
    var __VLS_25;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "calculation-rule-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "calculation-rule-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */ ;
// @ts-ignore
const __VLS_37 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_38 = __VLS_37({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_37));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{ class: "system-table-operation-column" },
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.ruleId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.ruleCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.ruleName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
        ...{ class: "calculation-rule-expression" },
    });
    (row.expression);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.resultType);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.resultType === __VLS_ctx.DataType.NUMBER ? (row.decimalScale ?? 2) : '-');
    // @ts-ignore
    [DataType,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.inputDefinitions?.length ?? 0);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (row.status === '0' ? 'is-enabled' : 'is-disabled') },
        ...{ class: "calculation-rule-status" },
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */ ;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (row),
        mode: "cells",
    }));
    const __VLS_42 = __VLS_41({
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
        ...{ class: "system-table-operation-cell" },
    });
    const __VLS_45 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_46 = __VLS_asFunctionalComponent(__VLS_45, new __VLS_45({}));
    const __VLS_47 = __VLS_46({}, ...__VLS_functionalComponentArgsRest(__VLS_46));
    const { default: __VLS_49 } = __VLS_48.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_50 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_51 = __VLS_50({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_50));
    let __VLS_53;
    let __VLS_54;
    const __VLS_55 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row.ruleId || '');
                // @ts-ignore
                [openEditForm,];
            } });
    const { default: __VLS_56 } = __VLS_52.slots;
    var __VLS_52;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_57 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_58 = __VLS_57({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_57));
    let __VLS_60;
    let __VLS_61;
    const __VLS_62 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(row.ruleId || '', row.ruleName);
                // @ts-ignore
                [handleDelete,];
            } });
    const { default: __VLS_63 } = __VLS_59.slots;
    var __VLS_59;
    var __VLS_48;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "calculation-rule-empty" },
    });
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "calculation-rule-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_64 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_65 = __VLS_64({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_64));
let __VLS_67;
let __VLS_68;
const __VLS_69 = ({ change: {} },
    { onChange: (__VLS_ctx.fetchRules) });
// @ts-ignore
[query, query, fetchRules, total,];
var __VLS_66;
/** @type {[typeof SystemCalculationRuleFormDialog, ]} */ ;
// @ts-ignore
const __VLS_71 = __VLS_asFunctionalComponent(SystemCalculationRuleFormDialog, new SystemCalculationRuleFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onTest': {} },
    ...{ 'onValidate': {} },
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    testError: (__VLS_ctx.testError),
    testResult: (__VLS_ctx.testResult),
    testing: (__VLS_ctx.testing),
    title: (__VLS_ctx.formTitle),
    validating: (__VLS_ctx.validating),
    validationMessage: (__VLS_ctx.validationMessage),
}));
const __VLS_72 = __VLS_71({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onTest': {} },
    ...{ 'onValidate': {} },
    errorMessage: (__VLS_ctx.dialogError),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    testError: (__VLS_ctx.testError),
    testResult: (__VLS_ctx.testResult),
    testing: (__VLS_ctx.testing),
    title: (__VLS_ctx.formTitle),
    validating: (__VLS_ctx.validating),
    validationMessage: (__VLS_ctx.validationMessage),
}, ...__VLS_functionalComponentArgsRest(__VLS_71));
let __VLS_74;
let __VLS_75;
const __VLS_76 = ({ close: {} },
    { onClose: (__VLS_ctx.closeForm) });
const __VLS_77 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.submitForm) });
const __VLS_78 = ({ test: {} },
    { onTest: (__VLS_ctx.testDraft) });
const __VLS_79 = ({ validate: {} },
    { onValidate: (__VLS_ctx.validateDraft) });
// @ts-ignore
[dialogError, saving, formModel, formOpen, testError, testResult, testing, formTitle, validating, validationMessage, closeForm, submitForm, testDraft, validateDraft,];
var __VLS_73;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['calculation-rule-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-expression']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-status']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['calculation-rule-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

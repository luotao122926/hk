/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, onMounted, reactive, ref, shallowRef } from 'vue';
import { runtimeEnv } from '@hk/config/runtime';
import { listWorkflowDefinitions, listWorkflowProcesses, formatDisplayTime, showError } from '@hk/core';
import { SystemButton } from '@hk/ui';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import WorkflowDefinitionSelectDialog from '../components/WorkflowDefinitionSelectDialog.vue';
import WorkflowProcessDesignerWorkspace from '../components/process/WorkflowProcessDesignerWorkspace.vue';
import { useWorkflowBusinessTypeOptions } from '../composables/useWorkflowBusinessTypeOptions';
import { useWorkflowTableColumns } from '../composables/useWorkflowTableColumns';
import { useWorkflowEnumOptions } from '../composables/useWorkflowEnumOptions';
const { getLabel: getVersionStatusLabel } = useWorkflowEnumOptions('WorkflowVersionStatus');
const rows = ref([]);
const total = shallowRef(0);
const loading = shallowRef(false);
const selectedBusiness = shallowRef(null);
const definitionCatalog = ref([]);
const createDialogOpen = shallowRef(false);
const startNewDesign = shallowRef(false);
const selectedVersionNo = shallowRef();
const query = reactive({ pageNum: 1, pageSize: 10 });
const { load: loadBusinessTypeOptions, getLabel: getBusinessTypeLabel } = useWorkflowBusinessTypeOptions();
const { visibleColumns, pageAccess } = useWorkflowTableColumns([
    { code: 'businessType', label: '业务类型' },
    { code: 'definitionCode', label: '定义编码' },
    { code: 'definitionName', label: '定义名称' },
    { code: 'versionNo', label: '流程版本' },
    { code: 'versionStatus', label: '版本状态' },
    { code: 'createTime', label: '创建时间' }
]);
const definitionOptions = computed(() => definitionCatalog.value.map(item => ({
    value: item.definitionCode,
    label: `${item.definitionName}（${item.definitionCode}）`
})));
async function load() {
    loading.value = true;
    try {
        const response = await listWorkflowProcesses(query);
        rows.value = response.rows || [];
        total.value = response.total || 0;
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '流程设计加载失败');
    }
    finally {
        loading.value = false;
    }
}
async function handleSearch(values) {
    Object.keys(query).forEach(key => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    Object.assign(query, values, { pageNum: 1 });
    await load();
}
async function handleReset() {
    Object.keys(query).forEach(key => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    query.pageNum = 1;
    await load();
}
function openDesigner(row) {
    createDialogOpen.value = false;
    startNewDesign.value = false;
    selectedVersionNo.value = row.versionNo;
    selectedBusiness.value = {
        id: row.definitionId,
        businessType: row.businessType || '',
        definitionCode: row.definitionCode || '',
        definitionName: row.definitionName || '',
        extensionService: row.extensionService || '',
        status: '0',
        version: 0
    };
}
async function openNewDesigner(definitionCode) {
    const definition = definitionCatalog.value.find(item => item.definitionCode === String(definitionCode));
    if (definition) {
        createDialogOpen.value = false;
        startNewDesign.value = true;
        selectedVersionNo.value = undefined;
        selectedBusiness.value = definition;
    }
}
async function openCreateDialog() {
    try {
        const response = await listWorkflowDefinitions({ status: '0', pageNum: 1, pageSize: 200 });
        definitionCatalog.value = response.rows || [];
        createDialogOpen.value = true;
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '流程定义加载失败');
    }
}
async function closeDesigner() {
    selectedBusiness.value = null;
    selectedVersionNo.value = undefined;
    await load();
}
onMounted(async () => {
    await Promise.all([load(), loadBusinessTypeOptions()]);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['workflow-process-page-root']} */ ;
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{ class: "workflow-process-page-root" },
});
if (__VLS_ctx.selectedBusiness) {
    // @ts-ignore
    [selectedBusiness,];
    /** @type {[typeof WorkflowProcessDesignerWorkspace, ]} */ ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(WorkflowProcessDesignerWorkspace, new WorkflowProcessDesignerWorkspace({
        ...{ 'onBack': {} },
        business: (__VLS_ctx.selectedBusiness),
        initialVersionNo: (__VLS_ctx.selectedVersionNo),
        startNew: (__VLS_ctx.startNewDesign),
    }));
    const __VLS_1 = __VLS_0({
        ...{ 'onBack': {} },
        business: (__VLS_ctx.selectedBusiness),
        initialVersionNo: (__VLS_ctx.selectedVersionNo),
        startNew: (__VLS_ctx.startNewDesign),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({ back: {} },
        { onBack: (__VLS_ctx.closeDesigner) });
    // @ts-ignore
    [selectedBusiness, selectedVersionNo, startNewDesign, closeDesigner,];
    var __VLS_2;
}
else {
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{ class: "workflow-page system-standard-page" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-toolbar workflow-standard-filter system-standard-filter-panel" },
    });
    /** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
    // @ts-ignore
    const __VLS_7 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
        ...{ 'onReset': {} },
        ...{ 'onSearch': {} },
        enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.workflow),
        loading: (__VLS_ctx.loading),
        query: (__VLS_ctx.query),
    }));
    const __VLS_8 = __VLS_7({
        ...{ 'onReset': {} },
        ...{ 'onSearch': {} },
        enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.workflow),
        loading: (__VLS_ctx.loading),
        query: (__VLS_ctx.query),
    }, ...__VLS_functionalComponentArgsRest(__VLS_7));
    let __VLS_10;
    let __VLS_11;
    const __VLS_12 = ({ reset: {} },
        { onReset: (__VLS_ctx.handleReset) });
    const __VLS_13 = ({ search: {} },
        { onSearch: (__VLS_ctx.handleSearch) });
    const { default: __VLS_14 } = __VLS_9.slots;
    // @ts-ignore
    [runtimeEnv, loading, query, handleReset, handleSearch,];
    {
        const { actions: __VLS_15 } = __VLS_9.slots;
        const __VLS_16 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_17 = __VLS_asFunctionalComponent(__VLS_16, new __VLS_16({
            ...{ 'onClick': {} },
            dataButtonName: "新增",
            variant: "primary",
        }));
        const __VLS_18 = __VLS_17({
            ...{ 'onClick': {} },
            dataButtonName: "新增",
            variant: "primary",
        }, ...__VLS_functionalComponentArgsRest(__VLS_17));
        let __VLS_20;
        let __VLS_21;
        const __VLS_22 = ({ click: {} },
            { onClick: (__VLS_ctx.openCreateDialog) });
        const { default: __VLS_23 } = __VLS_19.slots;
        // @ts-ignore
        [openCreateDialog,];
        var __VLS_19;
    }
    var __VLS_9;
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-panel workflow-standard-results system-standard-results-panel" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-table-wrap" },
    });
    if (__VLS_ctx.pageAccess?.loaded) {
        // @ts-ignore
        [pageAccess,];
        __VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
            ...{ class: "workflow-table" },
        });
        __VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
        __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
        for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleColumns))) {
            // @ts-ignore
            [visibleColumns,];
            __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
                key: (column.code),
                'data-column-code': (column.code),
            });
            (column.label);
        }
        __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
            ...{ class: "system-table-operation-column" },
        });
        __VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
        for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
            // @ts-ignore
            [rows,];
            __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
                key: (`${row.definitionCode || row.definitionId}-${row.versionNo}`),
            });
            for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleColumns))) {
                (column.code);
                // @ts-ignore
                [visibleColumns,];
                if (column.code === 'businessType') {
                    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                    (__VLS_ctx.getBusinessTypeLabel(row.businessType));
                    // @ts-ignore
                    [getBusinessTypeLabel,];
                }
                else if (column.code === 'definitionCode') {
                    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                    (row.definitionCode);
                }
                else if (column.code === 'definitionName') {
                    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                    (row.definitionName);
                }
                else if (column.code === 'versionNo') {
                    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                    (row.versionNo);
                }
                else if (column.code === 'versionStatus') {
                    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                        ...{ class: "workflow-badge" },
                        ...{ class: ({ 'workflow-badge--active': row.versionStatus === 'PUBLISHED' }) },
                    });
                    (__VLS_ctx.getVersionStatusLabel(row.versionStatus));
                    // @ts-ignore
                    [getVersionStatusLabel,];
                }
                else if (column.code === 'createTime') {
                    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                    (__VLS_ctx.formatDisplayTime(row.createTime));
                    // @ts-ignore
                    [formatDisplayTime,];
                }
            }
            __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
                ...{ class: "workflow-row-actions system-table-operation-cell" },
            });
            const __VLS_24 = {}.SystemButton;
            /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
            // @ts-ignore
            SystemButton;
            // @ts-ignore
            const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({
                ...{ 'onClick': {} },
                dataButtonName: "编辑",
                variant: "ghost",
            }));
            const __VLS_26 = __VLS_25({
                ...{ 'onClick': {} },
                dataButtonName: "编辑",
                variant: "ghost",
            }, ...__VLS_functionalComponentArgsRest(__VLS_25));
            let __VLS_28;
            let __VLS_29;
            const __VLS_30 = ({ click: {} },
                { onClick: (...[$event]) => {
                        if (!!(__VLS_ctx.selectedBusiness))
                            return;
                        if (!(__VLS_ctx.pageAccess?.loaded))
                            return;
                        __VLS_ctx.openDesigner(row);
                        // @ts-ignore
                        [openDesigner,];
                    } });
            const { default: __VLS_31 } = __VLS_27.slots;
            var __VLS_27;
        }
    }
    if (!__VLS_ctx.loading && __VLS_ctx.rows.length === 0) {
        // @ts-ignore
        [loading, rows,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-empty" },
        });
    }
    /** @type {[typeof SystemPagination, ]} */ ;
    // @ts-ignore
    const __VLS_32 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
        ...{ 'onChange': {} },
        pageNum: (__VLS_ctx.query.pageNum),
        pageSize: (__VLS_ctx.query.pageSize),
        total: (__VLS_ctx.total),
    }));
    const __VLS_33 = __VLS_32({
        ...{ 'onChange': {} },
        pageNum: (__VLS_ctx.query.pageNum),
        pageSize: (__VLS_ctx.query.pageSize),
        total: (__VLS_ctx.total),
    }, ...__VLS_functionalComponentArgsRest(__VLS_32));
    let __VLS_35;
    let __VLS_36;
    const __VLS_37 = ({ change: {} },
        { onChange: (__VLS_ctx.load) });
    // @ts-ignore
    [query, query, total, load,];
    var __VLS_34;
    /** @type {[typeof WorkflowDefinitionSelectDialog, ]} */ ;
    // @ts-ignore
    const __VLS_39 = __VLS_asFunctionalComponent(WorkflowDefinitionSelectDialog, new WorkflowDefinitionSelectDialog({
        ...{ 'onClose': {} },
        ...{ 'onConfirm': {} },
        open: (__VLS_ctx.createDialogOpen),
        options: (__VLS_ctx.definitionOptions),
        title: "选择流程定义",
    }));
    const __VLS_40 = __VLS_39({
        ...{ 'onClose': {} },
        ...{ 'onConfirm': {} },
        open: (__VLS_ctx.createDialogOpen),
        options: (__VLS_ctx.definitionOptions),
        title: "选择流程定义",
    }, ...__VLS_functionalComponentArgsRest(__VLS_39));
    let __VLS_42;
    let __VLS_43;
    const __VLS_44 = ({ close: {} },
        { onClose: (...[$event]) => {
                if (!!(__VLS_ctx.selectedBusiness))
                    return;
                __VLS_ctx.createDialogOpen = false;
                // @ts-ignore
                [createDialogOpen, createDialogOpen, definitionOptions,];
            } });
    const __VLS_45 = ({ confirm: {} },
        { onConfirm: (__VLS_ctx.openNewDesigner) });
    // @ts-ignore
    [openNewDesigner,];
    var __VLS_41;
}
/** @type {__VLS_StyleScopedClasses['workflow-process-page-root']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-toolbar']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-standard-filter']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-standard-results']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-badge']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-badge--active']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-row-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

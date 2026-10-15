import { runtimeEnv } from '@hk/config/runtime';
import { onMounted, reactive, ref } from 'vue';
import { changeWorkflowDefinitionStatus, createWorkflowDefinition, getCommonEnumOptions, listWorkflowDefinitions, updateWorkflowDefinition, showError } from '@hk/core';
import { SystemButton } from '@hk/ui';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemDialog from '../../../system/src/components/SystemDialog.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import WorkflowDefinitionIconField from '../components/WorkflowDefinitionIconField.vue';
import WorkflowDefinitionIcon from '../components/WorkflowDefinitionIcon.vue';
import { useWorkflowBusinessTypeOptions } from '../composables/useWorkflowBusinessTypeOptions';
import { useWorkflowTableColumns } from '../composables/useWorkflowTableColumns';
const rows = ref([]);
const total = ref(0);
const loading = ref(false);
const extensionServiceOptions = ref([]);
const { options: businessTypeOptions, load: loadBusinessTypeOptions, getLabel: getBusinessTypeLabel } = useWorkflowBusinessTypeOptions();
const dialogOpen = ref(false);
const editing = ref(false);
const query = reactive({ pageNum: 1, pageSize: 10 });
const form = reactive({});
const { visibleColumns, pageAccess } = useWorkflowTableColumns([
    { code: 'businessType', label: '业务类型' },
    { code: 'definitionCode', label: '定义编码' },
    { code: 'definitionName', label: '定义名称' },
    { code: 'icon', label: '流程图标' },
    { code: 'extensionService', label: '扩展服务' },
    { code: 'status', label: '状态' }
]);
function resetForm(row) {
    Object.keys(form).forEach(key => delete form[key]);
    Object.assign(form, row || { businessType: '', definitionCode: '', definitionName: '', icon: '', extensionService: '', titleField: '' });
    form.icon = row?.icon || '';
    editing.value = Boolean(row);
    dialogOpen.value = true;
}
async function load() {
    loading.value = true;
    try {
        const response = await listWorkflowDefinitions(query);
        rows.value = response.rows || [];
        total.value = response.total || 0;
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '流程定义加载失败');
    }
    finally {
        loading.value = false;
    }
}
async function loadExtensionServiceOptions() {
    try {
        extensionServiceOptions.value = await getCommonEnumOptions('WorkflowExtensionService', runtimeEnv.prefixes.workflow);
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '扩展服务选项加载失败');
    }
}
function handleBusinessTypeChange(businessType) {
    if (editing.value || typeof businessType !== 'string') {
        return;
    }
    if (!form.definitionName) {
        form.definitionName = getBusinessTypeLabel(businessType);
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
async function save() {
    try {
        if (editing.value) {
            await updateWorkflowDefinition(form);
        }
        else {
            await createWorkflowDefinition(form);
        }
        dialogOpen.value = false;
        await load();
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '流程定义保存失败');
    }
}
async function toggle(row) {
    await changeWorkflowDefinitionStatus(row, row.status === '0' ? '1' : '0');
    await load();
}
onMounted(async () => {
    await Promise.all([load(), loadExtensionServiceOptions(), loadBusinessTypeOptions()]);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-page system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-toolbar workflow-standard-filter system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.workflow),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_1 = __VLS_0({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.workflow),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ reset: {} },
    { onReset: (__VLS_ctx.handleReset) });
const __VLS_6 = ({ search: {} },
    { onSearch: (__VLS_ctx.handleSearch) });
const { default: __VLS_7 } = __VLS_2.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const { actions: __VLS_8 } = __VLS_2.slots;
    const __VLS_9 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(__VLS_9, new __VLS_9({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_11 = __VLS_10({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    let __VLS_13;
    let __VLS_14;
    const __VLS_15 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.resetForm();
                // @ts-ignore
                [resetForm,];
            } });
    const { default: __VLS_16 } = __VLS_12.slots;
    var __VLS_12;
}
var __VLS_2;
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
            key: (row.id),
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
            else if (column.code === 'icon') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                /** @type {[typeof WorkflowDefinitionIcon, ]} */ ;
                // @ts-ignore
                const __VLS_17 = __VLS_asFunctionalComponent(WorkflowDefinitionIcon, new WorkflowDefinitionIcon({
                    value: (row.icon),
                }));
                const __VLS_18 = __VLS_17({
                    value: (row.icon),
                }, ...__VLS_functionalComponentArgsRest(__VLS_17));
            }
            else if (column.code === 'extensionService') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.extensionService);
            }
            else if (column.code === 'status') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                    ...{ class: "workflow-badge" },
                    ...{ class: ({ 'workflow-badge--active': row.status === '0' }) },
                });
                (row.status === '0' ? '启用' : '停用');
            }
        }
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
            ...{ class: "workflow-table-actions" },
        });
        const __VLS_21 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_22 = __VLS_asFunctionalComponent(__VLS_21, new __VLS_21({
            ...{ 'onClick': {} },
            dataButtonName: "编辑",
            variant: "ghost",
        }));
        const __VLS_23 = __VLS_22({
            ...{ 'onClick': {} },
            dataButtonName: "编辑",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_22));
        let __VLS_25;
        let __VLS_26;
        const __VLS_27 = ({ click: {} },
            { onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.resetForm(row);
                    // @ts-ignore
                    [resetForm,];
                } });
        const { default: __VLS_28 } = __VLS_24.slots;
        var __VLS_24;
        const __VLS_29 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_30 = __VLS_asFunctionalComponent(__VLS_29, new __VLS_29({
            ...{ 'onClick': {} },
            dataButtonName: "启用|停用",
            variant: "secondary",
        }));
        const __VLS_31 = __VLS_30({
            ...{ 'onClick': {} },
            dataButtonName: "启用|停用",
            variant: "secondary",
        }, ...__VLS_functionalComponentArgsRest(__VLS_30));
        let __VLS_33;
        let __VLS_34;
        const __VLS_35 = ({ click: {} },
            { onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.toggle(row);
                    // @ts-ignore
                    [toggle,];
                } });
        const { default: __VLS_36 } = __VLS_32.slots;
        (row.status === '0' ? '停用' : '启用');
        var __VLS_32;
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
const __VLS_37 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_38 = __VLS_37({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_37));
let __VLS_40;
let __VLS_41;
const __VLS_42 = ({ change: {} },
    { onChange: (__VLS_ctx.load) });
// @ts-ignore
[query, query, total, load,];
var __VLS_39;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_44 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    open: (__VLS_ctx.dialogOpen),
    title: (__VLS_ctx.editing ? '编辑流程定义' : '新增流程定义'),
}));
const __VLS_45 = __VLS_44({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    open: (__VLS_ctx.dialogOpen),
    title: (__VLS_ctx.editing ? '编辑流程定义' : '新增流程定义'),
}, ...__VLS_functionalComponentArgsRest(__VLS_44));
let __VLS_47;
let __VLS_48;
const __VLS_49 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.dialogOpen = false;
            // @ts-ignore
            [dialogOpen, dialogOpen, editing,];
        } });
const __VLS_50 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.save) });
const { default: __VLS_51 } = __VLS_46.slots;
// @ts-ignore
[save,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_52 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.form.businessType),
    options: (__VLS_ctx.businessTypeOptions),
    disabled: (__VLS_ctx.editing),
    placeholder: "请选择业务类型",
}));
const __VLS_53 = __VLS_52({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.form.businessType),
    options: (__VLS_ctx.businessTypeOptions),
    disabled: (__VLS_ctx.editing),
    placeholder: "请选择业务类型",
}, ...__VLS_functionalComponentArgsRest(__VLS_52));
let __VLS_55;
let __VLS_56;
const __VLS_57 = ({ change: {} },
    { onChange: (__VLS_ctx.handleBusinessTypeChange) });
// @ts-ignore
[editing, form, businessTypeOptions, handleBusinessTypeChange,];
var __VLS_54;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
    disabled: (__VLS_ctx.editing),
    ...{ class: "workflow-input" },
});
(__VLS_ctx.form.definitionCode);
// @ts-ignore
[editing, form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
    ...{ class: "workflow-input" },
});
(__VLS_ctx.form.definitionName);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_59 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.extensionService),
    options: (__VLS_ctx.extensionServiceOptions),
    placeholder: "请选择扩展服务",
}));
const __VLS_60 = __VLS_59({
    modelValue: (__VLS_ctx.form.extensionService),
    options: (__VLS_ctx.extensionServiceOptions),
    placeholder: "请选择扩展服务",
}, ...__VLS_functionalComponentArgsRest(__VLS_59));
// @ts-ignore
[form, extensionServiceOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
    ...{ class: "workflow-input" },
});
(__VLS_ctx.form.titleField);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "icon",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof WorkflowDefinitionIconField, ]} */ ;
// @ts-ignore
const __VLS_63 = __VLS_asFunctionalComponent(WorkflowDefinitionIconField, new WorkflowDefinitionIconField({
    modelValue: (__VLS_ctx.form.icon),
}));
const __VLS_64 = __VLS_63({
    modelValue: (__VLS_ctx.form.icon),
}, ...__VLS_functionalComponentArgsRest(__VLS_63));
// @ts-ignore
[form,];
{
    const { footer: __VLS_67 } = __VLS_46.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_67);
    const __VLS_68 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_69 = __VLS_asFunctionalComponent(__VLS_68, new __VLS_68({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_70 = __VLS_69({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_69));
    let __VLS_72;
    let __VLS_73;
    const __VLS_74 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_75 } = __VLS_71.slots;
    var __VLS_71;
    const __VLS_76 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_77 = __VLS_asFunctionalComponent(__VLS_76, new __VLS_76({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_78 = __VLS_77({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_77));
    let __VLS_80;
    let __VLS_81;
    const __VLS_82 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_83 } = __VLS_79.slots;
    var __VLS_79;
}
var __VLS_46;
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
/** @type {__VLS_StyleScopedClasses['workflow-table-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

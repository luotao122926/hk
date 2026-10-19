/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {runtimeEnv} from '@hk/config/runtime';
import {computed, onMounted, reactive, ref, shallowRef} from 'vue';
import {formatDisplayTime, listJobs, operateJob, saveJob, showNotice, triggerJob} from '@hk/core';
import {SystemButton, SystemRowActions} from '@hk/ui';
import SystemDialog from '../../../system/src/components/SystemDialog.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue';
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import {useSystemColumnOptions} from '../../../system/src/composables/useSystemColumnOptions';
import JobScheduleConfigField from '../components/JobScheduleConfigField.vue';

const rows = ref([]);
const total = shallowRef(0);
const loading = shallowRef(false);
const saving = shallowRef(false);
const formOpen = shallowRef(false);
const listError = shallowRef('');
const formError = shallowRef('');
const formTitle = shallowRef('新增任务');
const query = reactive({pageNum: 1, pageSize: 10});
const form = reactive(createEmptyForm());
const hasRows = computed(() => rows.value.length > 0);
const executorId = computed(() => Number(form.jobGroup) > 0 ? Number(form.jobGroup) : null);
const columnOptionConfig = {enumServicePrefix: runtimeEnv.prefixes.job, scopes: {form}};
const executorOptions = useSystemColumnOptions('jobGroup', columnOptionConfig);
const scheduleTypeOptions = useSystemColumnOptions('scheduleType', columnOptionConfig);
const routeStrategyOptions = useSystemColumnOptions('executorRouteStrategy', columnOptionConfig);
const blockStrategyOptions = useSystemColumnOptions('executorBlockStrategy', columnOptionConfig);

function createEmptyForm() {
    return {
        jobGroup: 0,
        name: '',
        author: '',
        scheduleType: 'CRON',
        scheduleConf: '0 * * * * ?',
        misfireStrategy: 'DO_NOTHING',
        executorRouteStrategy: 'FIRST',
        executorHandler: '',
        executorParam: '',
        executorBlockStrategy: 'SERIAL_EXECUTION',
        executorTimeout: 0,
        executorFailRetryCount: 0,
        glueType: 'BEAN',
        childJobId: '',
        triggerStatus: 0
    };
}

function errorMessage(error, fallback) {
    return error instanceof Error ? error.message : fallback;
}

function groupName(groupId) {
    return executorOptions.options.value.find(option => Number(option.value) === groupId)?.label || groupId;
}

async function load() {
    loading.value = true;
    listError.value = '';
    try {
        const response = await listJobs(query);
        rows.value = response.rows || [];
        total.value = response.total || 0;
    } catch (error) {
        listError.value = errorMessage(error, '获取定时任务失败');
    } finally {
        loading.value = false;
    }
}

async function handleSearch(body) {
    Object.keys(query).forEach((key) => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    Object.assign(query, body);
    query.pageNum = 1;
    await load();
}

async function handleReset() {
    Object.keys(query).forEach((key) => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    query.pageNum = 1;
    await load();
}

function openCreateForm() {
    Object.assign(form, createEmptyForm());
    formTitle.value = '新增任务';
    formError.value = '';
    formOpen.value = true;
}

function openEditForm(row) {
    Object.assign(form, createEmptyForm(), row);
    formTitle.value = '编辑任务';
    formError.value = '';
    formOpen.value = true;
}

function closeForm() {
    if (saving.value) {
        return;
    }
    formOpen.value = false;
    formError.value = '';
}

function handleExecutorChange(value) {
    const normalized = Number(value);
    form.jobGroup = Number.isInteger(normalized) && normalized > 0 ? normalized : 0;
}

function handleScheduleTypeChange(value) {
    const scheduleType = String(value || '');
    if (!scheduleType || scheduleType === form.scheduleType) {
        return;
    }
    form.scheduleType = scheduleType;
    form.scheduleConf = scheduleType === 'CRON' ? '0 * * * * ?' : scheduleType === 'FIX_RATE' ? '60' : '';
}

async function submitForm() {
    formError.value = '';
    const jobGroup = Number(form.jobGroup);
    if (!Number.isInteger(jobGroup) || jobGroup <= 0) {
        formError.value = '请选择执行器';
        return;
    }
    if (!form.name.trim() || !form.author.trim() || !form.executorHandler.trim()) {
        formError.value = '请填写任务名称、负责人和 JobHandler';
        return;
    }
    if (form.scheduleType === 'CRON' && !form.scheduleConf.trim()) {
        formError.value = '请输入 Cron 表达式';
        return;
    }
    if (form.scheduleType === 'FIX_RATE'
        && (!Number.isInteger(Number(form.scheduleConf)) || Number(form.scheduleConf) < 1)) {
        formError.value = '固定频率必须为大于 0 的整数秒数';
        return;
    }
    if (form.scheduleType === 'NONE') {
        form.scheduleConf = '';
    }
    form.jobGroup = jobGroup;
    saving.value = true;
    try {
        await saveJob({...form});
        formOpen.value = false;
        await load();
    } catch (error) {
        formError.value = errorMessage(error, '保存定时任务失败');
    } finally {
        saving.value = false;
    }
}

async function changeStatus(action, row) {
    const label = action === 'delete' ? '删除' : action === 'start' ? '启动' : '停止';
    if (!await showNotice(`确认${label}任务“${row.name}”吗？`)) {
        return;
    }
    try {
        await operateJob(action, row.id || 0);
        await load();
    } catch (error) {
        listError.value = errorMessage(error, `${label}任务失败`);
    }
}

async function executeTask(row) {
    try {
        await triggerJob(row.id || 0);
        await showNotice('任务已提交执行');
        await load();
    } catch (error) {
        listError.value = errorMessage(error, '执行任务失败');
    }
}

onMounted(load);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['task-status']} */
;
/** @type {__VLS_StyleScopedClasses['task-status']} */
;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "task-page system-standard-page"},
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-filter-panel"},
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.job),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_1 = __VLS_0({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.job),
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
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "task-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "task-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "id",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "name",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "jobGroup",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "executorHandler",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "scheduleConf",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "triggerStatus",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "triggerNextTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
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
    (row.name);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.groupName(row.jobGroup));
    // @ts-ignore
    [groupName,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.executorHandler);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.scheduleType);
    (row.scheduleConf);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.triggerStatus === 1 ? 'is-active' : 'is-inactive')},
        ...{class: "task-status"},
    });
    (row.triggerStatus === 1 ? '运行中' : '已停止');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.triggerNextTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_17 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_18 = __VLS_asFunctionalComponent(__VLS_17, new __VLS_17({}));
    const __VLS_19 = __VLS_18({}, ...__VLS_functionalComponentArgsRest(__VLS_18));
    const {default: __VLS_21} = __VLS_20.slots;
    const __VLS_22 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(__VLS_22, new __VLS_22({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row);
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_29} = __VLS_25.slots;
    var __VLS_25;
    const __VLS_30 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_31 = __VLS_asFunctionalComponent(__VLS_30, new __VLS_30({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_32 = __VLS_31({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_31));
    let __VLS_34;
    let __VLS_35;
    const __VLS_36 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.changeStatus('delete', row);
                // @ts-ignore
                [changeStatus,];
            }
        });
    const {default: __VLS_37} = __VLS_33.slots;
    var __VLS_33;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_39 = __VLS_38({}, ...__VLS_functionalComponentArgsRest(__VLS_38));
    const {default: __VLS_41} = __VLS_40.slots;
    const __VLS_42 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_43 = __VLS_asFunctionalComponent(__VLS_42, new __VLS_42({
        ...{'onClick': {}},
        dataButtonName: "执行",
        variant: "ghost",
    }));
    const __VLS_44 = __VLS_43({
        ...{'onClick': {}},
        dataButtonName: "执行",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_43));
    let __VLS_46;
    let __VLS_47;
    const __VLS_48 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.executeTask(row);
                // @ts-ignore
                [executeTask,];
            }
        });
    const {default: __VLS_49} = __VLS_45.slots;
    var __VLS_45;
    if (row.triggerStatus === 1) {
        const __VLS_50 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
        ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_51 = __VLS_asFunctionalComponent(__VLS_50, new __VLS_50({
            ...{'onClick': {}},
            dataButtonName: "停止",
            variant: "ghost",
        }));
        const __VLS_52 = __VLS_51({
            ...{'onClick': {}},
            dataButtonName: "停止",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_51));
        let __VLS_54;
        let __VLS_55;
        const __VLS_56 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(row.triggerStatus === 1))
                        return;
                    __VLS_ctx.changeStatus('stop', row);
                    // @ts-ignore
                    [changeStatus,];
                }
            });
        const {default: __VLS_57} = __VLS_53.slots;
        var __VLS_53;
    } else {
        const __VLS_58 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
        ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_59 = __VLS_asFunctionalComponent(__VLS_58, new __VLS_58({
            ...{'onClick': {}},
            dataButtonName: "启动",
            variant: "ghost",
        }));
        const __VLS_60 = __VLS_59({
            ...{'onClick': {}},
            dataButtonName: "启动",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_59));
        let __VLS_62;
        let __VLS_63;
        const __VLS_64 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!!(row.triggerStatus === 1))
                        return;
                    __VLS_ctx.changeStatus('start', row);
                    // @ts-ignore
                    [changeStatus,];
                }
            });
        const {default: __VLS_65} = __VLS_61.slots;
        var __VLS_61;
    }
    var __VLS_40;
    var __VLS_20;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "task-empty"},
    });
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "task-empty"},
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
    {onChange: (__VLS_ctx.load)});
// @ts-ignore
[query, query, total, load,];
var __VLS_68;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */
;
// @ts-ignore
const __VLS_73 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
    eyebrow: "JOB TASK",
    width: "min(860px, 100%)",
}));
const __VLS_74 = __VLS_73({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
    eyebrow: "JOB TASK",
    width: "min(860px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_73));
let __VLS_76;
let __VLS_77;
const __VLS_78 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_79 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
const {default: __VLS_80} = __VLS_75.slots;
// @ts-ignore
[saving, formOpen, formTitle, closeForm, submitForm,];
if (__VLS_ctx.formError) {
    // @ts-ignore
    [formError,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "system-dialog-error"},
    });
    (__VLS_ctx.formError);
    // @ts-ignore
    [formError,];
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-grid"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "jobGroup",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemPagedSelectField, ]} */
;
// @ts-ignore
const __VLS_81 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
    ...{'onChange': {}},
    ...{'onLoadMore': {}},
    modelValue: (__VLS_ctx.executorId),
    clearable: (false),
    disabled: (__VLS_ctx.executorOptions.loading.value),
    hasMore: (__VLS_ctx.executorOptions.hasMore.value),
    loadingMore: (__VLS_ctx.executorOptions.loadingMore.value),
    options: (__VLS_ctx.executorOptions.options.value),
    placeholder: "请选择执行器",
}));
const __VLS_82 = __VLS_81({
    ...{'onChange': {}},
    ...{'onLoadMore': {}},
    modelValue: (__VLS_ctx.executorId),
    clearable: (false),
    disabled: (__VLS_ctx.executorOptions.loading.value),
    hasMore: (__VLS_ctx.executorOptions.hasMore.value),
    loadingMore: (__VLS_ctx.executorOptions.loadingMore.value),
    options: (__VLS_ctx.executorOptions.options.value),
    placeholder: "请选择执行器",
}, ...__VLS_functionalComponentArgsRest(__VLS_81));
let __VLS_84;
let __VLS_85;
const __VLS_86 = ({change: {}},
    {onChange: (__VLS_ctx.handleExecutorChange)});
const __VLS_87 = ({loadMore: {}},
    {onLoadMore: (__VLS_ctx.executorOptions.loadMore)});
// @ts-ignore
[executorId, executorOptions, executorOptions, executorOptions, executorOptions, executorOptions, handleExecutorChange,];
var __VLS_83;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "name",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "50",
});
(__VLS_ctx.form.name);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "author",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "50",
});
(__VLS_ctx.form.author);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "executorHandler",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "100",
});
(__VLS_ctx.form.executorHandler);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "scheduleType",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_89 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onChange': {}},
    modelValue: (__VLS_ctx.form.scheduleType),
    clearable: (false),
    disabled: (__VLS_ctx.scheduleTypeOptions.loading.value),
    options: (__VLS_ctx.scheduleTypeOptions.options.value),
}));
const __VLS_90 = __VLS_89({
    ...{'onChange': {}},
    modelValue: (__VLS_ctx.form.scheduleType),
    clearable: (false),
    disabled: (__VLS_ctx.scheduleTypeOptions.loading.value),
    options: (__VLS_ctx.scheduleTypeOptions.options.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_89));
let __VLS_92;
let __VLS_93;
const __VLS_94 = ({change: {}},
    {onChange: (__VLS_ctx.handleScheduleTypeChange)});
// @ts-ignore
[form, scheduleTypeOptions, scheduleTypeOptions, handleScheduleTypeChange,];
var __VLS_91;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "scheduleConf",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof JobScheduleConfigField, ]} */
;
// @ts-ignore
const __VLS_96 = __VLS_asFunctionalComponent(JobScheduleConfigField, new JobScheduleConfigField({
    modelValue: (__VLS_ctx.form.scheduleConf),
    scheduleType: (__VLS_ctx.form.scheduleType),
}));
const __VLS_97 = __VLS_96({
    modelValue: (__VLS_ctx.form.scheduleConf),
    scheduleType: (__VLS_ctx.form.scheduleType),
}, ...__VLS_functionalComponentArgsRest(__VLS_96));
// @ts-ignore
[form, form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "executorRouteStrategy",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_100 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.executorRouteStrategy),
    clearable: (false),
    disabled: (__VLS_ctx.routeStrategyOptions.loading.value),
    options: (__VLS_ctx.routeStrategyOptions.options.value),
}));
const __VLS_101 = __VLS_100({
    modelValue: (__VLS_ctx.form.executorRouteStrategy),
    clearable: (false),
    disabled: (__VLS_ctx.routeStrategyOptions.loading.value),
    options: (__VLS_ctx.routeStrategyOptions.options.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_100));
// @ts-ignore
[form, routeStrategyOptions, routeStrategyOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "executorBlockStrategy",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_104 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.executorBlockStrategy),
    clearable: (false),
    disabled: (__VLS_ctx.blockStrategyOptions.loading.value),
    options: (__VLS_ctx.blockStrategyOptions.options.value),
}));
const __VLS_105 = __VLS_104({
    modelValue: (__VLS_ctx.form.executorBlockStrategy),
    clearable: (false),
    disabled: (__VLS_ctx.blockStrategyOptions.loading.value),
    options: (__VLS_ctx.blockStrategyOptions.options.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_104));
// @ts-ignore
[form, blockStrategyOptions, blockStrategyOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field system-dialog-field--full"},
    'data-column-code': "executorParam",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.form.executorParam),
    maxlength: "2048",
    rows: "3",
});
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "executorTimeout",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.form.executorTimeout);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "executorFailRetryCount",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.form.executorFailRetryCount);
// @ts-ignore
[form,];
var __VLS_75;
/** @type {__VLS_StyleScopedClasses['task-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['task-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['task-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['task-status']} */
;
/** @type {__VLS_StyleScopedClasses['task-empty']} */
;
/** @type {__VLS_StyleScopedClasses['task-empty']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

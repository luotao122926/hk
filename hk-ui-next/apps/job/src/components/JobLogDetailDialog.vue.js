/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, onBeforeUnmount, shallowRef, watch } from 'vue';
import { getJobLogContent } from '@hk/core';
import { SystemButton } from '@hk/ui';
import SystemDialog from '../../../system/src/components/SystemDialog.vue';
const props = defineProps();
const emit = defineEmits();
const POLL_INTERVAL_MS = 2000;
const content = shallowRef('');
const errorMessage = shallowRef('');
const loading = shallowRef(false);
const completed = shallowRef(false);
const nextLine = shallowRef(1);
let pollTimer;
let requestVersion = 0;
const statusText = computed(() => {
    if (loading.value && !content.value) {
        return '正在读取';
    }
    if (errorMessage.value) {
        return '读取失败';
    }
    return completed.value ? '读取完成' : '实时更新';
});
const executionStatus = computed(() => {
    const code = props.log?.handleCode;
    if (code === 200) {
        return '成功';
    }
    if (code != null && code > 0) {
        return '失败';
    }
    return '处理中';
});
function clearPollTimer() {
    if (pollTimer !== undefined) {
        clearTimeout(pollTimer);
        pollTimer = undefined;
    }
}
function normalizeLogContent(value) {
    return (value || '').replace(/<br\s*\/?>/gi, '\n');
}
function resolveErrorMessage(value) {
    return value instanceof Error && value.message ? value.message : '读取日志详情失败';
}
function scheduleNextRead(version) {
    clearPollTimer();
    if (!props.open || completed.value || errorMessage.value || version !== requestVersion) {
        return;
    }
    pollTimer = setTimeout(() => void readNextChunk(version), POLL_INTERVAL_MS);
}
async function readNextChunk(version) {
    const logId = props.log?.id;
    if (!props.open || !logId || loading.value || version !== requestVersion) {
        return;
    }
    loading.value = true;
    errorMessage.value = '';
    try {
        const response = await getJobLogContent(logId, nextLine.value);
        if (version !== requestVersion || !props.open || props.log?.id !== logId) {
            return;
        }
        const data = response.data;
        content.value += normalizeLogContent(data?.logContent);
        if (data?.toLineNum >= nextLine.value) {
            nextLine.value = data.toLineNum + 1;
        }
        completed.value = data?.end === true;
    }
    catch (error) {
        if (version === requestVersion && props.open) {
            errorMessage.value = resolveErrorMessage(error);
        }
    }
    finally {
        if (version === requestVersion) {
            loading.value = false;
            scheduleNextRead(version);
        }
    }
}
function resetAndRead() {
    clearPollTimer();
    requestVersion += 1;
    loading.value = false;
    content.value = '';
    errorMessage.value = '';
    completed.value = false;
    nextLine.value = 1;
    if (props.open && props.log) {
        void readNextChunk(requestVersion);
    }
}
function close() {
    clearPollTimer();
    requestVersion += 1;
    emit('close');
}
watch([() => props.open, () => props.log?.id], ([open, logId]) => {
    if (open && logId) {
        resetAndRead();
        return;
    }
    clearPollTimer();
    requestVersion += 1;
}, { immediate: true });
onBeforeUnmount(() => {
    clearPollTimer();
    requestVersion += 1;
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['job-log-detail__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__console']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__console']} */ ;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    open: (__VLS_ctx.open),
    statusText: (__VLS_ctx.statusText),
    eyebrow: "运行日志",
    title: "日志详情",
    width: "min(1040px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    open: (__VLS_ctx.open),
    statusText: (__VLS_ctx.statusText),
    eyebrow: "运行日志",
    title: "日志详情",
    width: "min(1040px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (__VLS_ctx.close) });
var __VLS_6 = {};
const { default: __VLS_7 } = __VLS_2.slots;
// @ts-ignore
[open, statusText, close,];
if (__VLS_ctx.log) {
    // @ts-ignore
    [log,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "job-log-detail" },
    });
    __VLS_asFunctionalElement(__VLS_elements.dl, __VLS_elements.dl)({
        ...{ class: "job-log-detail__meta" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
    (__VLS_ctx.log.id);
    // @ts-ignore
    [log,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
    (__VLS_ctx.log.jobId);
    // @ts-ignore
    [log,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
    (__VLS_ctx.log.executorHandler || '-');
    // @ts-ignore
    [log,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
    (__VLS_ctx.log.executorAddress || '-');
    // @ts-ignore
    [log,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
    (__VLS_ctx.executionStatus);
    // @ts-ignore
    [executionStatus,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
    __VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
    (__VLS_ctx.statusText);
    // @ts-ignore
    [statusText,];
    if (__VLS_ctx.errorMessage) {
        // @ts-ignore
        [errorMessage,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "system-dialog-error" },
        });
        (__VLS_ctx.errorMessage);
        // @ts-ignore
        [errorMessage,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "job-log-detail__console" },
        'aria-live': "polite",
    });
    if (__VLS_ctx.content) {
        // @ts-ignore
        [content,];
        __VLS_asFunctionalElement(__VLS_elements.pre, __VLS_elements.pre)({});
        (__VLS_ctx.content);
        // @ts-ignore
        [content,];
    }
    else if (__VLS_ctx.loading) {
        // @ts-ignore
        [loading,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "job-log-detail__empty" },
        });
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "job-log-detail__empty" },
        });
    }
}
{
    const { footer: __VLS_8 } = __VLS_2.slots;
    const __VLS_9 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(__VLS_9, new __VLS_9({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading || !__VLS_ctx.log),
        size: "dialog",
        variant: "secondary",
    }));
    const __VLS_11 = __VLS_10({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading || !__VLS_ctx.log),
        size: "dialog",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    let __VLS_13;
    let __VLS_14;
    const __VLS_15 = ({ click: {} },
        { onClick: (__VLS_ctx.resetAndRead) });
    const { default: __VLS_16 } = __VLS_12.slots;
    // @ts-ignore
    [log, loading, resetAndRead,];
    var __VLS_12;
    const __VLS_17 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_18 = __VLS_asFunctionalComponent(__VLS_17, new __VLS_17({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_19 = __VLS_18({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_18));
    let __VLS_21;
    let __VLS_22;
    const __VLS_23 = ({ click: {} },
        { onClick: (__VLS_ctx.close) });
    const { default: __VLS_24 } = __VLS_20.slots;
    // @ts-ignore
    [close,];
    var __VLS_20;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['job-log-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__console']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-detail__empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

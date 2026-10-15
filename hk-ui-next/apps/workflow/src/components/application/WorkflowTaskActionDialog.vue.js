/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { ref, shallowRef, watch } from 'vue';
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';
import SystemDialog from '../../../../system/src/components/SystemDialog.vue';
import WorkflowUserSelect from '../process/WorkflowUserSelect.vue';
const props = defineProps();
const emit = defineEmits();
const action = ref(props.actions[0] || 'APPROVE');
const comment = ref('');
const targetUserId = shallowRef(null);
watch(action, () => { targetUserId.value = null; });
watch(() => props.actions, actions => {
    action.value = actions[0] || 'APPROVE';
}, { immediate: true });
function actionLabel(value) {
    return value === 'APPROVE' ? '同意' : value === 'REJECT_END' ? '拒绝并结束' : value === 'TRANSFER' ? '转审' : value;
}
function submit() {
    const target = targetUserId.value;
    emit('submit', { action: action.value, comment: comment.value,
        targetUserIds: action.value === 'TRANSFER' && target != null && !Array.isArray(target) ? [String(target)] : [] });
}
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
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    open: (true),
    loading: (__VLS_ctx.submitting),
    title: (`办理 ${__VLS_ctx.task.title}`),
    confirmText: "确认提交",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    open: (true),
    loading: (__VLS_ctx.submitting),
    title: (`办理 ${__VLS_ctx.task.title}`),
    confirmText: "确认提交",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [submitting, task, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.submit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[submit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid system-dialog-grid--single" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.action),
    disabled: (__VLS_ctx.submitting),
    options: (__VLS_ctx.actions.map(item => ({ value: item, label: __VLS_ctx.actionLabel(item) }))),
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.action),
    disabled: (__VLS_ctx.submitting),
    options: (__VLS_ctx.actions.map(item => ({ value: item, label: __VLS_ctx.actionLabel(item) }))),
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[submitting, action, actions, actionLabel,];
if (__VLS_ctx.action === 'TRANSFER') {
    // @ts-ignore
    [action,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof WorkflowUserSelect, ]} */ ;
    // @ts-ignore
    const __VLS_13 = __VLS_asFunctionalComponent(WorkflowUserSelect, new WorkflowUserSelect({
        modelValue: (__VLS_ctx.targetUserId),
        disabled: (__VLS_ctx.submitting),
    }));
    const __VLS_14 = __VLS_13({
        modelValue: (__VLS_ctx.targetUserId),
        disabled: (__VLS_ctx.submitting),
    }, ...__VLS_functionalComponentArgsRest(__VLS_13));
    // @ts-ignore
    [submitting, targetUserId,];
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea, __VLS_elements.textarea)({
    value: (__VLS_ctx.comment),
    ...{ class: "workflow-textarea" },
    disabled: (__VLS_ctx.submitting),
});
// @ts-ignore
[submitting, comment,];
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid--single']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-textarea']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

import SystemPagedSelectField from './SystemPagedSelectField.vue';
import SystemSelectField from './SystemSelectField.vue';
import SystemButton from './SystemButton.vue';
import SystemDialog from './SystemDialog.vue';
import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({ pageId: '', btnName: '', orderNum: 0, status: '0', remark: '' });
watch(() => props.modelValue, (value) => Object.assign(form, { pageId: '', btnName: '', orderNum: 0, status: '0', remark: '', ...value }), { immediate: true, deep: true });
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
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "按钮管理",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "按钮管理",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (...[$event]) => {
            __VLS_ctx.emit('submit', { ...__VLS_ctx.form });
            // @ts-ignore
            [emit, form,];
        } });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemPagedSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
    ...{ 'onLoadMore': {} },
    modelValue: (__VLS_ctx.form.pageId),
    hasMore: (__VLS_ctx.pagesHasMore),
    loadingMore: (__VLS_ctx.pagesLoadingMore),
    options: (__VLS_ctx.pages),
    optionLabel: "pageName",
    optionValue: "pageId",
    placeholder: "请选择",
}));
const __VLS_10 = __VLS_9({
    ...{ 'onLoadMore': {} },
    modelValue: (__VLS_ctx.form.pageId),
    hasMore: (__VLS_ctx.pagesHasMore),
    loadingMore: (__VLS_ctx.pagesLoadingMore),
    options: (__VLS_ctx.pages),
    optionLabel: "pageName",
    optionValue: "pageId",
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({ loadMore: {} },
    { onLoadMore: (...[$event]) => {
            __VLS_ctx.emit('load-more-pages');
            // @ts-ignore
            [emit, form, pagesHasMore, pagesLoadingMore, pages,];
        } });
var __VLS_11;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({});
(__VLS_ctx.form.btnName);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.form.orderNum);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}));
const __VLS_17 = __VLS_16({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.form.remark),
    rows: "3",
});
// @ts-ignore
[form,];
{
    const { footer: __VLS_20 } = __VLS_2.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_20);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_22 = __VLS_21({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    let __VLS_24;
    let __VLS_25;
    const __VLS_26 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_27 } = __VLS_23.slots;
    var __VLS_23;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_28 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_29 = __VLS_28({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_28));
    let __VLS_31;
    let __VLS_32;
    const __VLS_33 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_34 } = __VLS_30.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '保存中...' : '保存');
    // @ts-ignore
    [loading,];
    var __VLS_30;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

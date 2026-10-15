/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from './SystemSelectField.vue';
import SystemButton from './SystemButton.vue';
import { computed } from 'vue';
const pageNum = defineModel('pageNum', { required: true });
const pageSize = defineModel('pageSize', { required: true });
const props = withDefaults(defineProps(), {
    pageSizes: () => [10, 20, 50, 100]
});
const emit = defineEmits();
const pageCount = computed(() => Math.max(1, Math.ceil(props.total / pageSize.value)));
const pageStart = computed(() => (props.total === 0 ? 0 : (pageNum.value - 1) * pageSize.value + 1));
const pageEnd = computed(() => Math.min(props.total, pageNum.value * pageSize.value));
const canPrev = computed(() => pageNum.value > 1);
const canNext = computed(() => pageNum.value < pageCount.value);
function updatePage(nextPage) {
    const normalizedPage = Math.min(Math.max(1, nextPage), pageCount.value);
    if (normalizedPage === pageNum.value) {
        return;
    }
    pageNum.value = normalizedPage;
    emit('change');
}
function updatePageSize(nextSize) {
    const normalizedSize = Number(nextSize);
    if (!Number.isFinite(normalizedSize) || normalizedSize === pageSize.value) {
        return;
    }
    pageSize.value = normalizedSize;
    pageNum.value = 1;
    emit('change');
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
const __VLS_defaults = {
    pageSizes: () => [10, 20, 50, 100]
};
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
/** @type {__VLS_StyleScopedClasses['system-pagination']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-pagination" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-pagination__summary" },
});
(__VLS_ctx.pageStart);
(__VLS_ctx.pageEnd);
(__VLS_ctx.total);
// @ts-ignore
[pageStart, pageEnd, total,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-pagination__controls" },
});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onChange': {} },
    clearable: (false),
    modelValue: (__VLS_ctx.pageSize),
    options: (__VLS_ctx.pageSizes),
    placeholder: "每页条数",
    size: "small",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onChange': {} },
    clearable: (false),
    modelValue: (__VLS_ctx.pageSize),
    options: (__VLS_ctx.pageSizes),
    placeholder: "每页条数",
    size: "small",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ change: {} },
    { onChange: (__VLS_ctx.updatePageSize) });
// @ts-ignore
[pageSize, pageSizes, updatePageSize,];
var __VLS_2;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_7 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    disabled: (!__VLS_ctx.canPrev),
    size: "compact",
    variant: "ghost",
}));
const __VLS_8 = __VLS_7({
    ...{ 'onClick': {} },
    disabled: (!__VLS_ctx.canPrev),
    size: "compact",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_7));
let __VLS_10;
let __VLS_11;
const __VLS_12 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.updatePage(__VLS_ctx.pageNum - 1);
            // @ts-ignore
            [canPrev, updatePage, pageNum,];
        } });
const { default: __VLS_13 } = __VLS_9.slots;
var __VLS_9;
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "system-pagination__page" },
});
(__VLS_ctx.pageNum);
(__VLS_ctx.pageCount);
// @ts-ignore
[pageNum, pageCount,];
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_14 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    disabled: (!__VLS_ctx.canNext),
    size: "compact",
    variant: "ghost",
}));
const __VLS_15 = __VLS_14({
    ...{ 'onClick': {} },
    disabled: (!__VLS_ctx.canNext),
    size: "compact",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_14));
let __VLS_17;
let __VLS_18;
const __VLS_19 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.updatePage(__VLS_ctx.pageNum + 1);
            // @ts-ignore
            [updatePage, pageNum, canNext,];
        } });
const { default: __VLS_20 } = __VLS_16.slots;
var __VLS_16;
/** @type {__VLS_StyleScopedClasses['system-pagination']} */ ;
/** @type {__VLS_StyleScopedClasses['system-pagination__summary']} */ ;
/** @type {__VLS_StyleScopedClasses['system-pagination__controls']} */ ;
/** @type {__VLS_StyleScopedClasses['system-pagination__page']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

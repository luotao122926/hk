/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import SystemSelectField from './SystemSelectField.vue';
import SystemButton from './SystemButton.vue';
import {computed} from 'vue';

const {defineProps, defineEmits, withDefaults, defineModel,} = {};
const pageNum = defineModel('pageNum', {required: true});
const pageSize = defineModel('pageSize', {required: true});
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

let __VLS_modelEmit;
const __VLS_defaults = {
    pageSizes: () => [10, 20, 50, 100]
};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(canPrev, {});
// @ts-ignore
__VLS_withDotValue(canNext, {});
void {};
/** @type {__VLS_StyleScopedClasses['system-pagination']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-pagination"},
});
/** @type {__VLS_StyleScopedClasses['system-pagination']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-pagination__summary"},
});
/** @type {__VLS_StyleScopedClasses['system-pagination__summary']} */
;
(__VLS_unwrap(pageStart, {}));
(__VLS_unwrap(pageEnd, {}));
(__VLS_ctx.total);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-pagination__controls"},
});
/** @type {__VLS_StyleScopedClasses['system-pagination__controls']} */
;
const __VLS_0 = SystemSelectField;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{'onChange': {}},
    clearable: (false),
    modelValue: (__VLS_unwrap(pageSize, {})),
    options: (__VLS_ctx.pageSizes),
    placeholder: "每页条数",
    size: "small",
}));
const __VLS_2 = __VLS_1({
    ...{'onChange': {}},
    clearable: (false),
    modelValue: (__VLS_unwrap(pageSize, {})),
    options: (__VLS_ctx.pageSizes),
    placeholder: "每页条数",
    size: "small",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.change} */
    onChange: (updatePageSize),
};
void __VLS_6;
var __VLS_3;
var __VLS_4;
const __VLS_7 = SystemButton || SystemButton;
// @ts-ignore
const __VLS_8 = __VLS_asFunctionalComponent1(__VLS_7, new __VLS_7({
    // @ts-ignore
    ...{'onClick': {}}, disabled: (!canPrev.value), size: "compact", variant: "ghost",
}));
const __VLS_9 = __VLS_8({
    ...{'onClick': {}},
    disabled: (!canPrev.value),
    size: "compact",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_8));
let __VLS_12;
const __VLS_13 = {
    /** @type {typeof __VLS_12.click} */
    onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (updatePage(__VLS_unwrap(pageNum, {}) - 1));
            // @ts-ignore
            [pageStart, pageEnd, total, pageSize, pageSizes, canPrev, pageNum,];
        },
};
void __VLS_13;
const {default: __VLS_14} = __VLS_nonNull(__VLS_10.slots);
// @ts-ignore
[];
var __VLS_10;
var __VLS_11;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    ...{class: "system-pagination__page"},
});
/** @type {__VLS_StyleScopedClasses['system-pagination__page']} */
;
(__VLS_unwrap(pageNum, {}));
(__VLS_unwrap(pageCount, {}));
const __VLS_15 = SystemButton || SystemButton;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent1(__VLS_15, new __VLS_15({
    // @ts-ignore
    ...{'onClick': {}}, disabled: (!canNext.value), size: "compact", variant: "ghost",
}));
const __VLS_17 = __VLS_16({
    ...{'onClick': {}},
    disabled: (!canNext.value),
    size: "compact",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
let __VLS_20;
const __VLS_21 = {
    /** @type {typeof __VLS_20.click} */
    onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (updatePage(__VLS_unwrap(pageNum, {}) + 1));
            // @ts-ignore
            [pageNum, pageNum, pageCount, canNext,];
        },
};
void __VLS_21;
const {default: __VLS_22} = __VLS_nonNull(__VLS_18.slots);
// @ts-ignore
[];
var __VLS_18;
var __VLS_19;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

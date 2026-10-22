/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted, ref, shallowRef} from 'vue';
import {runtimeEnv} from '@hk/config/runtime';
import {getCommonApiOptions, showError} from '@hk/core';
import SystemPagedSelectField from '../../../../system/src/components/SystemPagedSelectField.vue';

const __VLS_props = withDefaults(defineProps(), {modelValue: null, multiple: false, disabled: false});
const __VLS_emit = defineEmits();
const options = ref([]);
const loading = shallowRef(false);
const hasMore = shallowRef(false);
const pageNum = shallowRef(0);

async function loadMore() {
    if (loading.value || (pageNum.value > 0 && !hasMore.value)) {
        return;
    }
    loading.value = true;
    try {
        const response = await getCommonApiOptions(`${runtimeEnv.prefixes.system}/user/options`, pageNum.value + 1);
        options.value = [...new Map([...options.value, ...response.rows].map(option => [String(option.value), {
            ...option,
            value: String(option.value)
        }])).values()];
        pageNum.value = response.pageNum;
        hasMore.value = response.hasMore;
    } catch (cause) {
        await showError(cause instanceof Error ? cause.message : '人员选项加载失败');
    } finally {
        loading.value = false;
    }
}

onMounted(() => void loadMore());
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {modelValue: null, multiple: false, disabled: false};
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
/** @type {[typeof SystemPagedSelectField, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
    ...{'onLoadMore': {}},
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue),
    options: (__VLS_ctx.options),
    multiple: (__VLS_ctx.multiple),
    disabled: (__VLS_ctx.disabled),
    loadingMore: (__VLS_ctx.loading),
    hasMore: (__VLS_ctx.hasMore),
    placeholder: "请选择人员",
}));
const __VLS_1 = __VLS_0({
    ...{'onLoadMore': {}},
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue),
    options: (__VLS_ctx.options),
    multiple: (__VLS_ctx.multiple),
    disabled: (__VLS_ctx.disabled),
    loadingMore: (__VLS_ctx.loading),
    hasMore: (__VLS_ctx.hasMore),
    placeholder: "请选择人员",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({loadMore: {}},
    {onLoadMore: (__VLS_ctx.loadMore)});
const __VLS_6 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.$emit('update:modelValue', $event);
            // @ts-ignore
            [modelValue, options, multiple, disabled, loading, hasMore, loadMore, $emit,];
        }
    });
var __VLS_7 = {};
var __VLS_2;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

import SystemSelectField from './SystemSelectField.vue';

const __VLS_props = withDefaults(defineProps(), {
    options: () => [],
    clearable: true,
    loadingMore: false,
    hasMore: false,
    size: 'default'
});
const emit = defineEmits();
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {options: () => [], clearable: true, loadingMore: false, hasMore: false, size: 'default'};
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
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onChange': {}},
    ...{'onUpdate:modelValue': {}},
    ...{'onLoadMore': {}},
    ...(__VLS_ctx.$props),
}));
const __VLS_1 = __VLS_0({
    ...{'onChange': {}},
    ...{'onUpdate:modelValue': {}},
    ...{'onLoadMore': {}},
    ...(__VLS_ctx.$props),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({change: {}},
    {
        onChange: (...[$event]) => {
            __VLS_ctx.emit('change', $event);
            // @ts-ignore
            [$props, emit,];
        }
    });
const __VLS_6 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.emit('update:modelValue', $event);
            // @ts-ignore
            [emit,];
        }
    });
const __VLS_7 = ({loadMore: {}},
    {
        onLoadMore: (...[$event]) => {
            __VLS_ctx.emit('load-more');
            // @ts-ignore
            [emit,];
        }
    });
var __VLS_8 = {};
var __VLS_2;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import SystemSelectField from './SystemSelectField.vue';

const {defineProps, defineEmits, withDefaults,} = {};
const __VLS_props = withDefaults(defineProps(), {
    options: () => [],
    clearable: true,
    loadingMore: false,
    hasMore: false,
    size: 'default'
});
const emit = defineEmits();
const __VLS_defaults = {options: () => [], clearable: true, loadingMore: false, hasMore: false, size: 'default'};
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
const __VLS_0 = SystemSelectField;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{'onChange': {}}, ...{'onUpdate:modelValue': {}}, ...{'onLoadMore': {}}, ...(__VLS_ctx.$props),
}));
const __VLS_2 = __VLS_1({
    ...{'onChange': {}},
    ...{'onUpdate:modelValue': {}},
    ...{'onLoadMore': {}},
    ...(__VLS_ctx.$props),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.change} */
    onChange: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('change', $event));
            // @ts-ignore
            [$props, emit,];
        },
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.'update:modelValue'} */
    'onUpdate:modelValue': // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('update:modelValue', $event));
            // @ts-ignore
            [emit,];
        },
};
void __VLS_7;
const __VLS_8 = {
    /** @type {typeof __VLS_5.loadMore} */
    onLoadMore: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('load-more'));
            // @ts-ignore
            [emit,];
        },
};
void __VLS_8;
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

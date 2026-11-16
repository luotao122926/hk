/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {computed} from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';

const {defineProps, withDefaults, defineModel,} = {};
const model = defineModel({required: true});
const props = withDefaults(defineProps(), {
    allLabel: '全部',
    enabledLabel: '启用',
    disabledLabel: '停用',
    includeAll: true
});
const options = computed(() => [
    ...(props.includeAll ? [{value: '', label: props.allLabel}] : []),
    {value: '0', label: props.enabledLabel},
    {value: '1', label: props.disabledLabel}
]);
let __VLS_modelEmit;
const __VLS_defaults = {
    allLabel: '全部',
    enabledLabel: '启用',
    disabledLabel: '停用',
    includeAll: true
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
const __VLS_0 = SystemSelectField;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    modelValue: (__VLS_unwrap(model, {})),
    clearable: (__VLS_ctx.includeAll),
    options: (__VLS_unwrap(options, {})),
    placeholder: (__VLS_ctx.includeAll ? __VLS_ctx.allLabel : '请选择状态'),
}));
const __VLS_2 = __VLS_1({
    modelValue: (__VLS_unwrap(model, {})),
    clearable: (__VLS_ctx.includeAll),
    options: (__VLS_unwrap(options, {})),
    placeholder: (__VLS_ctx.includeAll ? __VLS_ctx.allLabel : '请选择状态'),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
// @ts-ignore
[model, includeAll, includeAll, options, allLabel,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

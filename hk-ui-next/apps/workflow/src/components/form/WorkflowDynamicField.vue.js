import { DataType, ApiDataSourceParamSource } from '@hk/core';
import { computed, ref, watch } from 'vue';
import { getCommonApiOptions, getCommonEnumOptions, parseArrayOptions } from '@hk/core';
import WorkflowFieldRenderer from './WorkflowFieldRenderer.vue';
const props = withDefaults(defineProps(), { modelValue: undefined, formData: () => ({}), disabled: false, enumServicePrefix: '/system' });
const emit = defineEmits();
const options = ref([]);
const loading = ref(false);
const sourceSignature = computed(() => JSON.stringify({
    type: props.field.dataType,
    source: props.field.dataSource,
    params: props.field.dataSourceParams,
    form: props.formData
}));
function resolveParams(definitions = []) {
    const params = {};
    let ready = true;
    definitions.forEach(definition => {
        let value;
        if (definition.source === ApiDataSourceParamSource.FIXED) {
            value = definition.value;
        }
        else if (definition.source === ApiDataSourceParamSource.FORM_FIELD) {
            value = props.formData[definition.sourceField || ''];
        }
        if (value === undefined || value === null || value === '') {
            if (definition.required) {
                ready = false;
            }
            return;
        }
        params[definition.name] = Array.isArray(value) ? value[0] : value;
    });
    return { params, ready };
}
async function loadOptions() {
    if (!props.field.dataSource) {
        return;
    }
    loading.value = true;
    try {
        if (props.field.dataType === DataType.ARRAY) {
            options.value = parseArrayOptions(props.field.dataSource);
        }
        else if (props.field.dataType === DataType.ENUM) {
            options.value = await getCommonEnumOptions(props.field.dataSource, props.enumServicePrefix);
        }
        else if (props.field.dataType === DataType.API) {
            const resolved = resolveParams(props.field.dataSourceParams);
            options.value = resolved.ready
                ? (await getCommonApiOptions(props.field.dataSource, 1, resolved.params)).rows
                : [];
        }
    }
    finally {
        loading.value = false;
    }
}
function updateValue(value) {
    emit('update:modelValue', value);
    if (!new Set([DataType.ARRAY, DataType.ENUM, DataType.API]).has(props.field.dataType)) {
        return;
    }
    const selected = Array.isArray(value) ? value : [value];
    const labels = selected.map(item => options.value.find(option => String(option.value) === String(item))?.label ?? String(item));
    emit('update:displayValue', Array.isArray(value) ? labels : labels[0]);
}
watch(sourceSignature, () => void loadOptions(), { immediate: true });
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = { modelValue: undefined, formData: () => ({}), disabled: false, enumServicePrefix: '/system' };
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
/** @type {[typeof WorkflowFieldRenderer, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(WorkflowFieldRenderer, new WorkflowFieldRenderer({
    ...{ 'onUpdate:modelValue': {} },
    disabled: (__VLS_ctx.disabled || __VLS_ctx.loading),
    field: (__VLS_ctx.field),
    modelValue: (__VLS_ctx.modelValue),
    options: (__VLS_ctx.options),
}));
const __VLS_1 = __VLS_0({
    ...{ 'onUpdate:modelValue': {} },
    disabled: (__VLS_ctx.disabled || __VLS_ctx.loading),
    field: (__VLS_ctx.field),
    modelValue: (__VLS_ctx.modelValue),
    options: (__VLS_ctx.options),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ 'update:modelValue': {} },
    { 'onUpdate:modelValue': (__VLS_ctx.updateValue) });
var __VLS_6 = {};
// @ts-ignore
[disabled, loading, field, modelValue, options, updateValue,];
var __VLS_2;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

import { DataType } from '@hk/core';
import { computed, reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    ruleCode: '',
    ruleName: '',
    expression: '',
    inputDefinitions: [],
    resultType: DataType.NUMBER,
    decimalScale: 2,
    status: '0',
    remark: ''
});
const definitions = reactive({ value: [] });
const variableNames = computed(() => definitions.value.map((definition) => definition.inputName).filter(Boolean));
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        id: undefined,
        ruleCode: '',
        ruleName: '',
        expression: '',
        inputDefinitions: [],
        resultType: DataType.NUMBER,
        decimalScale: 2,
        status: '0',
        remark: '',
        ...value
    });
    localModel.decimalScale = localModel.resultType === DataType.NUMBER ? (localModel.decimalScale ?? 2) : null;
    definitions.value = value.inputDefinitions?.map((definition) => ({ ...definition })) ?? [];
}, { immediate: true, deep: true });
watch(() => definitions.value, (value) => {
    localModel.inputDefinitions = value.map((definition) => ({ ...definition }));
}, { deep: true });
watch(() => localModel.resultType, (resultType) => {
    localModel.decimalScale = resultType === DataType.NUMBER ? (localModel.decimalScale ?? 2) : null;
});
function payload() {
    return { ...localModel, inputDefinitions: definitions.value.map((definition) => ({ ...definition })) };
}

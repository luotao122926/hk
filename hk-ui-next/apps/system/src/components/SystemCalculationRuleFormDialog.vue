<script lang="ts" setup>
import {DataType} from '@hk/core'
import {computed, reactive, watch} from 'vue'
import type {CalculationResult, CalculationRuleInputDefinition, CalculationRuleRow} from '@hk/core'
import CalculationRuleExpressionEditor from './CalculationRuleExpressionEditor.vue'
import CalculationRuleInputTable from './CalculationRuleInputTable.vue'
import CalculationRuleTestPanel from './CalculationRuleTestPanel.vue'
import SystemDialog from './SystemDialog.vue'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  validating: boolean
  testing: boolean
  title: string
  errorMessage: string
  validationMessage: string
  testError: string
  testResult: CalculationResult | null
  modelValue: CalculationRuleRow
}>()
const emit = defineEmits<{
  close: []
  submit: [payload: CalculationRuleRow]
  validate: [payload: CalculationRuleRow]
  test: [payload: { rule: CalculationRuleRow; input: Record<string, unknown> }]
}>()

const localModel = reactive<CalculationRuleRow>({
  ruleCode: '',
  ruleName: '',
  expression: '',
  inputDefinitions: [],
  resultType: DataType.NUMBER,
  decimalScale: 2,
  status: '0',
  remark: ''
})
const definitions = reactive<{ value: CalculationRuleInputDefinition[] }>({value: []})
const variableNames = computed(() => definitions.value.map((definition) => definition.inputName).filter(Boolean))

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        ruleId: undefined,
        ruleCode: '',
        ruleName: '',
        expression: '',
        inputDefinitions: [],
        resultType: DataType.NUMBER,
        decimalScale: 2,
        status: '0',
        remark: '',
        ...value
      })
      localModel.decimalScale = localModel.resultType === DataType.NUMBER ? (localModel.decimalScale ?? 2) : null
      definitions.value = value.inputDefinitions?.map((definition) => ({...definition})) ?? []
    },
    {immediate: true, deep: true}
)

watch(
    () => definitions.value,
    (value) => {
      localModel.inputDefinitions = value.map((definition) => ({...definition}))
    },
    {deep: true}
)

watch(
    () => localModel.resultType,
    (resultType) => {
      localModel.decimalScale = resultType === DataType.NUMBER ? (localModel.decimalScale ?? 2) : null
    }
)

function payload(): CalculationRuleRow {
  return {...localModel, inputDefinitions: definitions.value.map((definition) => ({...definition}))}
}
</script>

<template>
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="计算规则" width="min(1080px, 100%)"
                @close="emit('close')" @submit="emit('submit', payload())">
    <div class="calculation-rule-dialog__body">
      <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>

      <section class="rule-section">
        <h3>基础信息</h3>
        <div class="system-dialog-grid">
          <label class="system-dialog-field">
            <span>规则编码</span>
            <input v-model.trim="localModel.ruleCode" class="system-input" maxlength="100" placeholder="ORDER_AMOUNT"/>
          </label>
          <label class="system-dialog-field">
            <span>规则名称</span>
            <input v-model.trim="localModel.ruleName" class="system-input" maxlength="100" placeholder="订单金额计算"/>
          </label>
          <label class="system-dialog-field">
            <span>返回类型</span>
            <SystemSelectField v-model="localModel.resultType" :clearable="false"
                               :options="[{value:DataType.NUMBER,label:'数字'},{value:DataType.STRING,label:'字符串'},{value:DataType.BOOLEAN,label:'布尔值'}]"/>
          </label>
          <label v-if="localModel.resultType === DataType.NUMBER" class="system-dialog-field">
            <span>保留小数位数</span>
            <input v-model.number="localModel.decimalScale" class="system-input" max="10" min="0"
                   placeholder="请输入0到10之间的整数" step="1" type="number"/>
          </label>
          <label class="system-dialog-field">
            <span>状态</span>
            <SystemSelectField v-model="localModel.status" :clearable="false"
                               :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"/>
          </label>
        </div>
      </section>

      <CalculationRuleInputTable v-model="definitions.value"/>
      <CalculationRuleExpressionEditor v-model="localModel.expression" :validating="validating"
                                       :validation-message="validationMessage" :variables="variableNames"
                                       @validate="emit('validate', payload())"/>
      <CalculationRuleTestPanel :definitions="definitions.value" :error-message="testError" :loading="testing"
                                :result="testResult" @test="emit('test', {rule: payload(), input: $event})"/>

      <label class="system-dialog-field">
        <span>备注</span>
        <textarea v-model="localModel.remark" class="system-textarea" maxlength="500" placeholder="请输入备注"
                  rows="3"/>
      </label>
    </div>
  </SystemDialog>
</template>

<style scoped>
.calculation-rule-dialog__body {
  display: grid;
  gap: 22px;
}

.rule-section {
  display: grid;
  gap: 12px;
}

.rule-section > h3 {
  margin: 0;
  color: #24455f;
  font-size: 15px;
}
</style>

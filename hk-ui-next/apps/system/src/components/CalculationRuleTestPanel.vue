<script lang="ts" setup>
import {DataType} from '@hk/core'
import {reactive, watch} from 'vue'
import type {CalculationResult, CalculationRuleInputDefinition} from '@hk/core'
import SystemDatePicker from './SystemDatePicker.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'

const props = defineProps<{
  definitions: CalculationRuleInputDefinition[]
  loading: boolean
  result: CalculationResult | null
  errorMessage: string
}>()
const emit = defineEmits<{ test: [input: Record<string, unknown>] }>()
const input = reactive<Record<string, unknown>>({})

watch(
    () => props.definitions,
    (definitions) => {
      const names = new Set(definitions.map((definition) => definition.inputName))
      Object.keys(input).forEach((name) => {
        if (!names.has(name)) {
          delete input[name]
        }
      })
      definitions.forEach((definition) => {
        if (!(definition.inputName in input)) {
          input[definition.inputName] = definition.defaultValue ?? ''
        }
      })
    },
    {immediate: true, deep: true}
)

function updateInput(name: string, value: unknown) {
  input[name] = value
}

function displayResult(value: unknown) {
  if (value === null || value === undefined) {
    return 'null'
  }
  return typeof value === 'object' ? JSON.stringify(value, null, 2) : String(value)
}
</script>

<template>
  <section class="rule-test">
    <header class="rule-test__header">
      <h3>在线测试</h3>
      <button :disabled="loading" type="button" @click="emit('test', {...input})">
        {{ loading ? '计算中...' : '执行测试' }}
      </button>
    </header>
    <div class="rule-test__inputs">
      <label v-for="definition in definitions" :key="definition.inputName">
        <span>{{ definition.inputLabel || definition.inputName }}</span>
        <SystemBooleanSwitch v-if="definition.inputType === DataType.BOOLEAN"
                             :active-value="true"
                             :aria-label="definition.inputLabel || definition.inputName"
                             :inactive-value="false"
                             :model-value="input[definition.inputName] as boolean | string"
                             @change="updateInput(definition.inputName, $event)"/>
        <SystemDatePicker v-else-if="definition.inputType === DataType.DATE || definition.inputType === DataType.DATETIME"
                          :model-value="input[definition.inputName] as string"
                          :type="definition.inputType === DataType.DATETIME ? 'datetime-local' : 'date'"
                          @change="updateInput(definition.inputName, $event)"/>
        <input v-else :type="definition.inputType === DataType.NUMBER ? 'number' : 'text'"
               :value="input[definition.inputName] as string"
               @input="updateInput(definition.inputName, ($event.target as HTMLInputElement).value)"/>
      </label>
    </div>
    <p v-if="errorMessage" class="rule-test__error">{{ errorMessage }}</p>
    <div v-if="result" class="rule-test__result">
      <span>计算结果</span>
      <strong>{{ displayResult(result.result) }}</strong>
      <small>{{ result.elapsedMillis }} ms</small>
    </div>
  </section>
</template>

<style scoped>
.rule-test {
  display: grid;
  gap: 12px;
  padding: 16px;
  border: 1px solid #d4e6f1;
  border-radius: 10px;
  background: #f8fcfe;
}

.rule-test__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.rule-test__header h3 {
  margin: 0;
  color: #24455f;
  font-size: 15px;
}

.rule-test__header button {
  min-height: 36px;
  border: 1px solid #0099cc;
  border-radius: 8px;
  padding: 0 14px;
  background: #0099cc;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}

.rule-test__header button:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.rule-test__inputs {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.rule-test__inputs label {
  display: grid;
  gap: 6px;
  color: #526d81;
  font-size: 12px;
  font-weight: 700;
}

.rule-test__inputs input {
  width: 100%;
  min-height: 40px;
  box-sizing: border-box;
  border: 1px solid #c9dbe9;
  border-radius: 8px;
  padding: 8px 10px;
  color: #16324a;
  outline: none;
}

.rule-test__error {
  margin: 0;
  color: #c0364e;
  font-size: 13px;
  font-weight: 700;
}

.rule-test__result {
  display: flex;
  align-items: baseline;
  gap: 12px;
  padding: 12px 14px;
  border-left: 4px solid #18a66a;
  background: #edf9f4;
  color: #315d4b;
}

.rule-test__result strong {
  color: #0f6844;
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 18px;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.rule-test__result small {
  margin-left: auto;
  color: #6a887b;
}

@media (max-width: 800px) {
  .rule-test__inputs {
    grid-template-columns: 1fr;
  }
}
</style>

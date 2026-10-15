<script lang="ts" setup>
import {DataType} from '@hk/core'
import type {CalculationInputType, CalculationRuleInputDefinition} from '@hk/core'
import SystemDatePicker from './SystemDatePicker.vue'
import SystemSelectField from './SystemSelectField.vue'

const definitions = defineModel<CalculationRuleInputDefinition[]>({required: true})

const typeOptions = [
  {value: DataType.NUMBER, label: '数字'},
  {value: DataType.STRING, label: '字符串'},
  {value: DataType.BOOLEAN, label: '布尔值'},
  {value: DataType.DATE, label: '日期'},
  {value: DataType.DATETIME, label: '日期时间'}
]

function addDefinition() {
  definitions.value = [
    ...definitions.value,
    {inputName: '', inputLabel: '', inputType: DataType.NUMBER, decimalScale: 2, required: true, defaultValue: null}
  ]
}

function removeDefinition(index: number) {
  definitions.value = definitions.value.filter((_, currentIndex) => currentIndex !== index)
}

function updateDefinition(index: number, patch: Partial<CalculationRuleInputDefinition>) {
  definitions.value = definitions.value.map((definition, currentIndex) =>
      currentIndex === index ? {...definition, ...patch} : definition
  )
}

function updateType(index: number, value: string | number | Array<string | number> | null) {
  const inputType = String(value || DataType.STRING) as CalculationInputType
  updateDefinition(index, {
    inputType,
    decimalScale: inputType === DataType.NUMBER ? 2 : null,
    defaultValue: null
  })
}

function updateDecimalScale(index: number, value: string) {
  updateDefinition(index, {decimalScale: value === '' ? null : Number(value)})
}

function updateDefaultValue(index: number, value: unknown) {
  updateDefinition(index, {defaultValue: value === '' ? null : value as string | number | boolean})
}
</script>

<template>
  <section class="rule-section">
    <header class="rule-section__header">
      <h3>输入参数</h3>
      <button class="rule-inline-btn" type="button" @click="addDefinition">新增参数</button>
    </header>

    <div class="rule-input-table-wrap">
      <table class="rule-input-table">
        <thead>
        <tr>
          <th>变量名</th>
          <th>显示名称</th>
          <th>数据类型</th>
          <th>小数位数</th>
          <th>必填</th>
          <th>默认值</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="(definition, index) in definitions" :key="index">
          <td>
            <input :value="definition.inputName" maxlength="100" placeholder="quantity"
                   @input="updateDefinition(index, {inputName: ($event.target as HTMLInputElement).value})"/>
          </td>
          <td>
            <input :value="definition.inputLabel" maxlength="100" placeholder="数量"
                   @input="updateDefinition(index, {inputLabel: ($event.target as HTMLInputElement).value})"/>
          </td>
          <td>
            <SystemSelectField :clearable="false" :model-value="definition.inputType" :options="typeOptions"
                               @change="updateType(index, $event)"/>
          </td>
          <td>
            <input v-if="definition.inputType === DataType.NUMBER" :value="definition.decimalScale ?? 2"
                   max="10" min="0" placeholder="0-10" step="1" type="number"
                   @input="updateDecimalScale(index, ($event.target as HTMLInputElement).value)"/>
            <span v-else class="rule-input-not-applicable">-</span>
          </td>
          <td>
            <label class="rule-checkbox">
              <input :checked="definition.required" type="checkbox"
                     @change="updateDefinition(index, {required: ($event.target as HTMLInputElement).checked})"/>
              <span>{{ definition.required ? '是' : '否' }}</span>
            </label>
          </td>
          <td>
            <SystemSelectField v-if="definition.inputType === DataType.BOOLEAN"
                               :model-value="definition.defaultValue as string"
                               :options="[{value:'',label:'无'},{value:'true',label:'是'},{value:'false',label:'否'}]"
                               @change="updateDefaultValue(index, $event)"/>
            <SystemDatePicker v-else-if="definition.inputType === DataType.DATE || definition.inputType === DataType.DATETIME"
                              :model-value="definition.defaultValue as string"
                              :type="definition.inputType === DataType.DATETIME ? 'datetime-local' : 'date'"
                              @change="updateDefaultValue(index, $event)"/>
            <input v-else :type="definition.inputType === DataType.NUMBER ? 'number' : 'text'"
                   :value="definition.defaultValue ?? ''"
                   placeholder="可选" @input="updateDefaultValue(index, ($event.target as HTMLInputElement).value)"/>
          </td>
          <td>
            <button class="rule-delete-btn" title="删除参数" type="button" @click="removeDefinition(index)">删除
            </button>
          </td>
        </tr>
        </tbody>
      </table>
      <div v-if="definitions.length === 0" class="rule-input-empty">暂无输入参数</div>
    </div>
  </section>
</template>

<style scoped>
.rule-section {
  display: grid;
  gap: 12px;
}

.rule-section__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.rule-section__header h3 {
  margin: 0;
  color: #24455f;
  font-size: 15px;
}

.rule-inline-btn {
  min-height: 34px;
  border: 1px solid #8bcce8;
  border-radius: 8px;
  padding: 0 12px;
  background: #eef9fe;
  color: #027ca8;
  font-weight: 700;
  cursor: pointer;
}

.rule-input-table-wrap {
  overflow-x: auto;
  border: 1px solid #d7e6f0;
  border-radius: 8px;
}

.rule-input-table {
  width: 100%;
  min-width: 980px;
  border-collapse: collapse;
  table-layout: fixed;
}

.rule-input-table th, .rule-input-table td {
  padding: 9px;
  border-bottom: 1px solid #e5eef5;
  text-align: left;
  vertical-align: middle;
}

.rule-input-table th {
  background: #f5fafd;
  color: #526d81;
  font-size: 12px;
}

.rule-input-table td input:not([type="checkbox"]) {
  width: 100%;
  min-height: 38px;
  box-sizing: border-box;
  border: 1px solid #c9dbe9;
  border-radius: 8px;
  padding: 7px 10px;
  color: #16324a;
  outline: none;
}

.rule-input-table td input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 2px rgba(0, 153, 204, .1);
}

.rule-checkbox {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #526d81;
  font-size: 13px;
}

.rule-input-not-applicable {
  color: #94a3b8;
}

.rule-delete-btn {
  border: 0;
  background: transparent;
  color: #d63d54;
  font-weight: 700;
  cursor: pointer;
}

.rule-input-empty {
  padding: 20px;
  color: #8aa0b2;
  text-align: center;
  font-size: 13px;
}
</style>

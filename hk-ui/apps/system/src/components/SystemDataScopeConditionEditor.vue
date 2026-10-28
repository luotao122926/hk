<script lang="ts" setup>
import type {DataScopeCondition, DataScopeMetadata} from '@hk/core'
import {DataPermissionOperator, DataPermissionValueType, DataType} from '@hk/core'
import {computed} from 'vue'
import SystemSelectField from './SystemSelectField.vue'
import SystemPagedSelectField from './SystemPagedSelectField.vue'
import SystemDatePicker from './SystemDatePicker.vue'
import SystemButton from './SystemButton.vue'
import {useDataScopeConditionOptions} from '../composables/useDataScopeConditionOptions'

const props = defineProps<{ modelValue: DataScopeCondition; metadata: DataScopeMetadata; disabled: boolean }>()
const emit = defineEmits<{ 'update:modelValue': [value: DataScopeCondition]; remove: [] }>()
const column = computed(() => props.metadata.columns.find(item => String(item.pageId) === String(props.modelValue.pageId)
    && String(item.columnId) === String(props.modelValue.columnId)))
const unavailable = computed(() => Boolean(props.modelValue.pageId)
    && (!props.metadata.pages.some(page => String(page.pageId) === String(props.modelValue.pageId))
        || Boolean(props.modelValue.columnId) && !column.value))
const pageOptions = computed(() => props.metadata.pages.map(item => ({
  value: String(item.pageId),
  label: item.pageName
})))
const columnOptions = computed(() => props.metadata.columns.filter(item => String(item.pageId) === String(props.modelValue.pageId))
    .map(item => ({value: String(item.columnId), label: item.columnName})))
const selectedPageId = computed(() => pageOptions.value.some(page => page.value === String(props.modelValue.pageId))
    ? String(props.modelValue.pageId) : null)
const selectedColumnId = computed(() => column.value ? String(column.value.columnId) : null)
const {options, loading, hasMore, optionError, loadMore, reload} = useDataScopeConditionOptions(props)
const multi = computed(() => new Set<string>([DataPermissionOperator.IN, DataPermissionOperator.NOT_IN]).has(props.modelValue.operator))
const noValue = computed(() => new Set<string>([DataPermissionOperator.IS_NULL, DataPermissionOperator.IS_NOT_NULL]).has(props.modelValue.operator))
const dataType = computed(() => column.value?.dataType || props.modelValue.dataType || DataType.STRING)
const usesOptions = computed(() => new Set<string>([DataType.ENUM, DataType.API, DataType.BOOLEAN]).has(dataType.value))
const isDate = computed(() => new Set<string>([DataType.DATE, DataType.DATETIME]).has(dataType.value) && !multi.value)
const operators = computed(() => {
  const all = [
    {value: DataPermissionOperator.EQ, label: '等于'}, {
      value: DataPermissionOperator.NE,
      label: '不等于'
    }, {value: DataPermissionOperator.IN, label: '属于'}, {value: DataPermissionOperator.NOT_IN, label: '不属于'},
    {value: DataPermissionOperator.GT, label: '大于'}, {
      value: DataPermissionOperator.GE,
      label: '大于等于'
    }, {value: DataPermissionOperator.LT, label: '小于'}, {value: DataPermissionOperator.LE, label: '小于等于'},
    {value: DataPermissionOperator.BETWEEN, label: '区间'}, {
      value: DataPermissionOperator.LIKE,
      label: '模糊匹配'
    }, {value: DataPermissionOperator.IS_NULL, label: '为空'}, {
      value: DataPermissionOperator.IS_NOT_NULL,
      label: '非空'
    }
  ]
  return all.filter(item => item.value === DataPermissionOperator.LIKE ? dataType.value === DataType.STRING
      : new Set<string>([DataPermissionOperator.GT, DataPermissionOperator.GE, DataPermissionOperator.LT, DataPermissionOperator.LE, DataPermissionOperator.BETWEEN]).has(item.value) ? new Set<string>([DataType.NUMBER, DataType.DATE, DataType.DATETIME]).has(dataType.value) : true)
})
const valueTypes = computed(() => [
  {value: DataPermissionValueType.FIXED, label: '固定值'},
  ...(new Set<string>([DataType.NUMBER, DataType.API]).has(dataType.value) ? [{
    value: DataPermissionValueType.CURRENT_USER,
    label: '当前用户'
  }, {value: DataPermissionValueType.CURRENT_DEPT, label: '当前部门'}] : [])
])
const selectedValues = computed(() => multi.value ? props.modelValue.valueContent : props.modelValue.valueContent[0] || null)
const textValue = computed(() => props.modelValue.valueContent.join(multi.value ? ',' : ''))

function update(patch: Partial<DataScopeCondition>) {
  emit('update:modelValue', {...props.modelValue, ...patch})
}

function selectPage(value: unknown) {
  if (props.modelValue.columnId && !window.confirm('切换页面将清空当前条件，是否继续？')) {
    return
  }
  update({
    pageId: value ? String(value) : undefined,
    columnId: undefined,
    valueContent: [],
    valueLabels: [],
    operator: DataPermissionOperator.EQ,
    valueType: DataPermissionValueType.FIXED
  })
}

function selectColumn(value: unknown) {
  const selected = props.metadata.columns.find(item => String(item.columnId) === String(value))
  update({
    columnId: value ? String(value) : undefined,
    fieldCode: selected?.columnCode,
    dataType: selected?.dataType,
    dataSource: selected?.dataSource,
    columnLabel: selected?.columnName,
    operator: DataPermissionOperator.EQ,
    valueType: DataPermissionValueType.FIXED,
    valueContent: [],
    valueLabels: []
  })
}

function setValues(value: unknown) {
  const values = (Array.isArray(value) ? value : value == null || value === '' ? [] : [value]).map(String)
  update({
    valueContent: values,
    valueLabels: values.map(item => options.value.find(option => String(option.value) === item)?.label || item)
  })
}

function setValueAt(index: number, value: unknown) {
  const values = [...props.modelValue.valueContent]
  values[index] = value == null ? '' : String(value)
  update({valueContent: values})
}
</script>

<template>
  <section class="scope-condition system-dialog-grid">
    <p v-if="unavailable" class="scope-value" role="alert">
      原条件“{{ modelValue.pageName || '页面' }} / {{ modelValue.columnLabel || '字段' }}”已无角色授权或不支持过滤，请重新选择或移除。
    </p>
    <label class="system-dialog-field">
      <span>页面</span>
      <SystemSelectField :disabled="disabled" :model-value="selectedPageId"
                         :options="pageOptions" @update:model-value="selectPage"/>
    </label>
    <label class="system-dialog-field">
      <span>字段</span>
      <SystemSelectField :disabled="disabled || !modelValue.pageId" :model-value="selectedColumnId"
                         :options="columnOptions" @update:model-value="selectColumn"/>
    </label>
    <label class="system-dialog-field">
      <span>运算符</span>
      <SystemSelectField :clearable="false" :disabled="disabled" :model-value="modelValue.operator" :options="operators"
                         @update:model-value="update({operator: String($event), valueContent: [], valueLabels: []})"/>
    </label>
    <label v-if="!noValue" class="system-dialog-field">
      <span>值来源</span>
      <SystemSelectField :clearable="false" :disabled="disabled" :model-value="modelValue.valueType"
                         :options="valueTypes"
                         @update:model-value="update({valueType: String($event), valueContent: [], valueLabels: []})"/>
    </label>
    <div v-if="!noValue && modelValue.valueType === DataPermissionValueType.FIXED"
         class="system-dialog-field scope-value">
      <span>过滤值{{
          multi ? '（多个值）' : modelValue.operator === DataPermissionOperator.BETWEEN ? '（开始、结束）' : ''
        }}</span>
      <SystemPagedSelectField v-if="usesOptions" :disabled="disabled || !modelValue.columnId" :has-more="hasMore"
                              :loading-more="loading"
                              :model-value="selectedValues" :multiple="multi" :options="options"
                              @load-more="loadMore" @update:model-value="setValues"/>
      <div v-else-if="isDate" class="scope-value-pair">
        <SystemDatePicker :disabled="disabled" :model-value="modelValue.valueContent[0]"
                          :type="dataType === DataType.DATE ? 'date' : 'datetime-local'"
                          @update:model-value="setValueAt(0, $event)"/>
        <SystemDatePicker v-if="modelValue.operator === DataPermissionOperator.BETWEEN"
                          :disabled="disabled" :model-value="modelValue.valueContent[1]"
                          :type="dataType === DataType.DATE ? 'date' : 'datetime-local'"
                          @update:model-value="setValueAt(1, $event)"/>
      </div>
      <div v-else-if="modelValue.operator === DataPermissionOperator.BETWEEN" class="scope-value-pair">
        <input :disabled="disabled" :value="modelValue.valueContent[0]" aria-label="开始值" type="number"
               @input="setValueAt(0, ($event.target as HTMLInputElement).value)"/>
        <input :disabled="disabled" :value="modelValue.valueContent[1]" aria-label="结束值" type="number"
               @input="setValueAt(1, ($event.target as HTMLInputElement).value)"/>
      </div>
      <input v-else :disabled="disabled"
             :placeholder="multi ? '多个值以逗号分隔' : modelValue.operator === DataPermissionOperator.LIKE ? '使用 % 作为通配符' : '请输入过滤值'"
             :type="dataType === DataType.NUMBER && !multi ? 'number' : 'text'"
             :value="textValue"
             @input="setValues(multi ? ($event.target as HTMLInputElement).value.split(',').map(value => value.trim()) : ($event.target as HTMLInputElement).value)"/>
      <p v-if="optionError" role="alert">{{ optionError }}
        <SystemButton :disabled="loading || disabled" variant="ghost" @click="reload">重试加载</SystemButton>
      </p>
    </div>
    <SystemButton :disabled="disabled" variant="danger" @click="emit('remove')">移除条件</SystemButton>
  </section>
</template>

<style scoped>
.scope-condition {
  border: 1px solid var(--system-border-color, #dbe5ef);
  border-radius: 10px;
  padding: 16px;
}

.scope-value {
  grid-column: 1 / -1;
}

.scope-value-pair {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

p[role="alert"] {
  color: #b42318;
}
</style>


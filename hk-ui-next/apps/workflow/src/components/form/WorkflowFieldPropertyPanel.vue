<script setup lang="ts">
import {computed, watch} from 'vue'
import {
  API_DATA_SOURCE_PARAM_OPTIONS,
  COLUMN_DATA_TYPE_OPTIONS,
  type ApiDataSourceParam,
  type ColumnDataType,
  type LabelValue,
  type WorkflowFieldComponent,
  type WorkflowFormField
} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'

const field = defineModel<WorkflowFormField | undefined>('field', {required: true})
const props = withDefaults(defineProps<{
  readOnly?: boolean
  layoutColumns?: number
  layoutSpan?: number
}>(), {readOnly: false, layoutColumns: 2, layoutSpan: 1})
const emit = defineEmits<{'update:layoutSpan': [value: number]}>()

const componentOptions: Record<ColumnDataType, Array<{value: WorkflowFieldComponent; label: string}>> = {
  STRING: [{value: 'input', label: '单行文本'}, {value: 'textarea', label: '多行文本'}, {value: 'description', label: '说明'}],
  NUMBER: [{value: 'number', label: '数字'}, {value: 'currency', label: '金额'}],
  ENUM: [{value: 'select', label: '下拉'}, {value: 'radio', label: '单选'}],
  ARRAY: [{value: 'select', label: '下拉'}, {value: 'radio', label: '单选'}, {value: 'checkbox', label: '多选'}],
  API: [{value: 'select', label: '通用选择'}, {value: 'user', label: '人员'}, {value: 'users', label: '多人员'}, {value: 'department', label: '部门'}, {value: 'departments', label: '多部门'}],
  BOOLEAN: [{value: 'switch', label: '开关'}, {value: 'radio', label: '单选'}],
  DATE: [{value: 'date', label: '日期'}],
  DATA_INTERVAL: [{value: 'date-range', label: '日期区间'}, {value: 'datetime-range', label: '日期时间区间'}],
  DATETIME: [{value: 'datetime', label: '日期时间'}]
}

const components = computed(() => field.value ? componentOptions[field.value.dataType] : [])
const layoutSpanOptions = computed(() => Array.from({length: props.layoutColumns}, (_, index) => ({
  value: index + 1,
  label: index + 1 === props.layoutColumns ? '整行' : `占 ${index + 1} 列`
})))
const arrayOptions = computed<LabelValue[]>({
  get: () => {
    // 编辑期间保留空名称和空值，运行时解析器只适用于已配置完成的选项。
    try {
      const options: unknown = JSON.parse(field.value?.dataSource || '[]')
      if (!Array.isArray(options)) return []
      return options.filter((option): option is LabelValue => Boolean(option)
        && typeof option.label === 'string'
        && (typeof option.value === 'string' || typeof option.value === 'number'))
    } catch {
      return []
    }
  },
  set: value => { if (field.value) field.value = {...field.value, dataSource: JSON.stringify(value)} }
})
const apiParams = computed<ApiDataSourceParam[]>({
  get: () => field.value?.dataSourceParams || [],
  set: value => { if (field.value) field.value.dataSourceParams = value }
})

watch(() => field.value?.dataType, value => {
  if (!field.value || !value) return
  if (!componentOptions[value].some(option => option.value === field.value?.component)) {
    field.value.component = componentOptions[value][0].value
  }
  if (!['ENUM', 'ARRAY', 'API'].includes(value)) {
    field.value.dataSource = undefined
    field.value.dataSourceParams = undefined
  }
})

function addOption() {
  arrayOptions.value = [...arrayOptions.value, {label: '', value: `OPTION_${arrayOptions.value.length + 1}`}]
}

function updateOption(index: number, key: 'label' | 'value', value: string) {
  arrayOptions.value = arrayOptions.value.map((option, current) => current === index ? {...option, [key]: value} : option)
}

function removeOption(index: number) {
  arrayOptions.value = arrayOptions.value.filter((_, current) => current !== index)
}

function addParam() {
  apiParams.value = [...apiParams.value, {name: '', source: 'FIXED', value: '', required: false}]
}

function changeParamSource(param: ApiDataSourceParam) {
  if (param.source === 'FIXED') {
    delete param.sourceField
    param.value = ''
  } else {
    delete param.value
    param.sourceField = ''
  }
}

function changeLayoutSpan(value: string | number | Array<string | number> | null) {
  if (value == null || Array.isArray(value)) return
  emit('update:layoutSpan', Number(value))
}
</script>

<template>
  <aside class="workflow-designer-pane workflow-property-panel">
    <div class="workflow-designer-pane__header"><h2>字段属性</h2></div>
    <div v-if="field" class="workflow-property-panel__body">
      <fieldset :disabled="readOnly">
        <label class="workflow-field"><span>稳定编码</span><input v-model.trim="field.key" class="workflow-input" maxlength="128"></label>
        <label class="workflow-field"><span>字段名称</span><input v-model.trim="field.label" class="workflow-input" maxlength="100"></label>
        <label class="workflow-field"><span>数据类型</span><SystemSelectField v-model="field.dataType" :disabled="readOnly" :options="COLUMN_DATA_TYPE_OPTIONS" option-value="value" option-label="label"/></label>
        <label class="workflow-field"><span>控件</span><SystemSelectField v-model="field.component" :disabled="readOnly" :options="components" option-value="value" option-label="label"/></label>
        <label class="workflow-field"><span>填写宽度</span><SystemSelectField :model-value="layoutSpan" :clearable="false" :disabled="readOnly" :options="layoutSpanOptions" option-value="value" option-label="label" @change="changeLayoutSpan"/></label>
        <label class="workflow-field"><span>占位内容</span><input v-model.trim="field.placeholder" class="workflow-input" maxlength="100"></label>
        <label class="workflow-check"><input v-model="field.required" type="checkbox"> 必填</label>
        <label v-if="field.dataType === 'ENUM'" class="workflow-field"><span>枚举缓存 Key</span><input v-model.trim="field.dataSource" class="workflow-input"></label>
        <label v-if="field.dataType === 'API'" class="workflow-field"><span>网关相对路径</span><input v-model.trim="field.dataSource" class="workflow-input" placeholder="/system/dept/options"></label>
        <section v-if="field.dataType === 'ARRAY'" class="workflow-property-group">
          <header><strong>静态选项</strong><SystemButton data-button-access-ignore="true" variant="secondary" @click="addOption">添加</SystemButton></header>
          <div v-for="(option, index) in arrayOptions" :key="index" class="workflow-property-row">
            <input class="workflow-input" placeholder="显示文本" :value="option.label" @input="updateOption(index, 'label', ($event.target as HTMLInputElement).value)">
            <input class="workflow-input" placeholder="提交值" :value="option.value" @input="updateOption(index, 'value', ($event.target as HTMLInputElement).value)">
            <button data-button-access-ignore="true" title="删除选项" type="button" @click="removeOption(index)">×</button>
          </div>
        </section>
        <section v-if="field.dataType === 'API'" class="workflow-property-group">
          <header><strong>请求参数</strong><SystemButton data-button-access-ignore="true" variant="secondary" @click="addParam">添加</SystemButton></header>
          <div v-for="(param, index) in apiParams" :key="index" class="workflow-property-param">
            <input v-model.trim="param.name" class="workflow-input" placeholder="参数名">
            <SystemSelectField v-model="param.source" :disabled="readOnly" :options="API_DATA_SOURCE_PARAM_OPTIONS" option-value="value" option-label="label" @change="changeParamSource(param)"/>
            <input v-if="param.source === 'FIXED'" v-model="param.value" class="workflow-input" placeholder="固定值">
            <input v-else v-model.trim="param.sourceField" class="workflow-input" placeholder="来源字段">
            <label class="workflow-check"><input v-model="param.required" type="checkbox"> 必填</label>
            <button data-button-access-ignore="true" title="删除参数" type="button" @click="apiParams = apiParams.filter((_, current) => current !== index)">×</button>
          </div>
        </section>
        <div v-if="field.dataType === 'STRING'" class="workflow-property-row workflow-property-row--two">
          <label class="workflow-field"><span>最小长度</span><input v-model.number="field.props!.minLength" class="workflow-input" min="0" type="number"></label>
          <label class="workflow-field"><span>最大长度</span><input v-model.number="field.props!.maxLength" class="workflow-input" min="1" type="number"></label>
        </div>
        <div v-if="field.dataType === 'NUMBER'" class="workflow-property-row workflow-property-row--two">
          <label class="workflow-field"><span>最小值</span><input v-model.number="field.props!.min" class="workflow-input" type="number"></label>
          <label class="workflow-field"><span>最大值</span><input v-model.number="field.props!.max" class="workflow-input" type="number"></label>
          <label class="workflow-field"><span>小数位</span><input v-model.number="field.props!.scale" class="workflow-input" max="10" min="0" type="number"></label>
        </div>
      </fieldset>
    </div>
    <div v-else class="workflow-empty">选择一个字段后编辑属性</div>
  </aside>
</template>

<style scoped>
.workflow-property-panel__body { min-width: 0; height: 100%; padding: 14px; overflow: auto; }
.workflow-property-panel fieldset { min-width: 0; margin: 0; padding: 0; display: grid; gap: 13px; border: 0; }
.workflow-property-panel .workflow-field,
.workflow-property-panel .workflow-property-group,
.workflow-property-panel .workflow-property-row,
.workflow-property-panel .workflow-property-param { min-width: 0; }
.workflow-property-panel .workflow-input,
.workflow-property-panel .workflow-select,
.workflow-property-panel :deep(.system-select) { width: 100%; max-width: 100%; min-width: 0; }
.workflow-check { display: flex; align-items: center; gap: 7px; color: #47606e; font-size: 13px; }
.workflow-property-group { display: grid; gap: 8px; padding-top: 12px; border-top: 1px solid #e0e8eb; }
.workflow-property-group header { display: flex; align-items: center; justify-content: space-between; }
.workflow-property-row { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) 30px; gap: 6px; align-items: end; }
.workflow-property-row--two { grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); }
.workflow-property-param { display: grid; gap: 6px; padding: 10px; border: 1px solid #dce6e9; border-radius: 6px; background: #f8fbfc; }
.workflow-property-row > button, .workflow-property-param > button { min-height: 34px; border: 1px solid #e0b9b7; border-radius: 5px; background: #fff5f4; color: #ad322d; }
</style>

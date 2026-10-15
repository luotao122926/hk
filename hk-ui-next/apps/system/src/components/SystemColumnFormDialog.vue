<script lang="ts" setup>
import {DataType, ApiDataSourceParamSource} from '@hk/core'
import SystemSelectField from './SystemSelectField.vue'
import SystemPagedSelectField from './SystemPagedSelectField.vue'
import SystemButton from './SystemButton.vue'
import SystemDialog from './SystemDialog.vue'

import {computed, reactive, ref, watch} from 'vue'
import {
  API_DATA_SOURCE_PARAM_OPTIONS,
  type ApiDataSourceParam,
  COLUMN_DATA_TYPE_OPTIONS,
  type ColumnDataType,
  type ColumnRow,
  parseArrayOptions,
  type PageRow
} from '@hk/core'

interface ArrayOption {
  label: string
  value: string | number
}

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: ColumnRow
  pages: PageRow[]
  columns: ColumnRow[]
  enumDataSources: string[]
  pagesHasMore?: boolean
  pagesLoadingMore?: boolean
  columnsHasMore?: boolean
  columnsLoadingMore?: boolean
}>()
const emit = defineEmits<{ close: []; submit: [payload: ColumnRow]; 'load-more-pages': []; 'load-more-columns': [] }>()
const form = reactive<ColumnRow>({
  pageId: '',
  parentId: 0,
  columnCode: '',
  columnName: '',
  dataType: DataType.STRING,
  dataSource: '',
  dataSourceParams: '',
  orderNum: 0,
  status: '0',
  remark: ''
})
const apiParams = ref<ApiDataSourceParam[]>([])
const arrayOptions = ref<ArrayOption[]>([])
const previousDataType = ref<ColumnDataType>(DataType.STRING)

function parseApiParams(value?: string) {
  if (!value?.trim()) {
    return []
  }
  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(form, {
        pageId: '',
        parentId: 0,
        columnCode: '',
        columnName: '',
        dataType: DataType.STRING,
        dataSource: '',
        dataSourceParams: '',
        orderNum: 0,
        status: '0',
        remark: '', ...value
      })
      apiParams.value = parseApiParams(value.dataSourceParams)
      arrayOptions.value = value.dataType === DataType.ARRAY
          ? parseArrayOptions(value.dataSource).map(option => ({...option}))
          : []
      previousDataType.value = value.dataType || DataType.STRING
    },
    {immediate: true, deep: true}
)

function changeDataType(value: string | number | Array<string | number> | null) {
  const nextDataType = String(value || DataType.STRING) as ColumnDataType
  if (nextDataType === previousDataType.value) {
    return
  }
  form.dataSource = ''
  form.dataSourceParams = ''
  apiParams.value = []
  arrayOptions.value = []
  previousDataType.value = nextDataType
}

function addArrayOption() {
  arrayOptions.value = [...arrayOptions.value, {label: '', value: ''}]
}

function removeArrayOption(index: number) {
  arrayOptions.value = arrayOptions.value.filter((_, currentIndex) => currentIndex !== index)
}

function addApiParam() {
  apiParams.value = [...apiParams.value, {
    name: '',
    source: ApiDataSourceParamSource.QUERY_FIELD,
    sourceField: '',
    required: false
  }]
}

function removeApiParam(index: number) {
  apiParams.value = apiParams.value.filter((_, currentIndex) => currentIndex !== index)
}

function changeApiParamSource(param: ApiDataSourceParam) {
  if (param.source === ApiDataSourceParamSource.FIXED) {
    delete param.sourceField
    param.value = ''
  } else {
    delete param.value
    param.sourceField = ''
  }
}

function submit() {
  if (form.dataType === DataType.ARRAY) {
    form.dataSource = JSON.stringify(arrayOptions.value)
  }
  form.dataSourceParams = form.dataType === DataType.API && apiParams.value.length > 0
      ? JSON.stringify(apiParams.value)
      : ''
  emit('submit', {...form})
}

const parentOptions = computed(() => {
  const excludedIds = new Set<string>()
  if (form.columnId !== undefined && form.columnId !== null && form.columnId !== '') {
    excludedIds.add(String(form.columnId))
    let changed = true
    while (changed) {
      changed = false
      for (const column of props.columns) {
        if (column.columnId === undefined || column.columnId === null) {
          continue
        }
        if (excludedIds.has(String(column.parentId || 0)) && !excludedIds.has(String(column.columnId))) {
          excludedIds.add(String(column.columnId))
          changed = true
        }
      }
    }
  }
  return [
    {value: 0, label: '顶层节点'},
    ...props.columns
        .filter((column) => String(column.pageId || '') === String(form.pageId || ''))
        .filter((column) => !excludedIds.has(String(column.columnId)))
        .map((column) => ({
          value: column.columnId,
          label: `${column.columnName}（${column.columnCode}）`
        }))
  ]
})

watch(
    () => form.pageId,
    (pageId) => {
      if (!form.parentId) {
        return
      }
      const parent = props.columns.find((column) => String(column.columnId) === String(form.parentId))
      if (!parent || String(parent.pageId || '') !== String(pageId || '')) {
        form.parentId = 0
      }
    }
)
</script>

<template>
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="列管理" width="min(880px, 100%)"
                @close="emit('close')" @submit="submit">
      <div class="system-dialog-grid">
        <label class="system-dialog-field system-dialog-field--full">
          <span>绑定页面</span>
          <SystemPagedSelectField v-model="form.pageId" :has-more="pagesHasMore" :loading-more="pagesLoadingMore" :options="pages"
                                  option-label="pageName" option-value="pageId" placeholder="请选择"
                                  @load-more="emit('load-more-pages')"/>
        </label>
        <label class="system-dialog-field system-dialog-field--full">
          <span>父节点</span>
          <SystemPagedSelectField v-model="form.parentId" :clearable="false" :has-more="columnsHasMore"
                                  :loading-more="columnsLoadingMore" :options="parentOptions"
                                  placeholder="请选择父节点" @load-more="emit('load-more-columns')"/>
        </label>
        <label class="system-dialog-field">
          <span>列编码</span>
          <input v-model="form.columnCode"/>
        </label>
        <label class="system-dialog-field">
          <span>列名称</span>
          <input v-model="form.columnName"/>
        </label>
        <label class="system-dialog-field">
          <span>数据类型</span>
          <SystemSelectField v-model="form.dataType" :clearable="false" :options="COLUMN_DATA_TYPE_OPTIONS"
                             placeholder="请选择数据类型" @change="changeDataType"/>
        </label>
        <label v-if="form.dataType === DataType.ENUM" class="system-dialog-field system-dialog-field--full">
          <span>数据来源</span>
          <SystemSelectField v-model="form.dataSource" :clearable="false" :options="enumDataSources"
                             placeholder="请选择枚举缓存 Key"/>
        </label>
        <label v-if="form.dataType === DataType.API" class="system-dialog-field system-dialog-field--full">
          <span>数据来源</span>
          <input v-model.trim="form.dataSource" maxlength="255"
                 placeholder="请输入网关相对路径，例如 /system/user/options"/>
        </label>
        <div v-if="form.dataType === DataType.ARRAY" class="array-options system-dialog-field--full">
          <div class="array-options__header">
            <span>静态选项</span>
            <SystemButton size="compact" variant="secondary" @click="addArrayOption">添加选项</SystemButton>
          </div>
          <div v-if="arrayOptions.length === 0" class="array-options__empty">未配置静态选项</div>
          <div v-for="(option, index) in arrayOptions" :key="index" class="array-options__row">
            <label class="system-dialog-field">
              <span>显示文本</span>
              <input v-model.trim="option.label" maxlength="100" placeholder="例如 启用"/>
            </label>
            <label class="system-dialog-field">
              <span>提交值</span>
              <input v-model="option.value" maxlength="255" placeholder="例如 0"/>
            </label>
            <SystemButton class="array-options__remove" size="compact" variant="ghost"
                          @click="removeArrayOption(index)">删除</SystemButton>
          </div>
        </div>
        <div v-if="form.dataType === DataType.API" class="api-params system-dialog-field--full">
          <div class="api-params__header">
            <span>请求参数</span>
            <SystemButton size="compact" variant="secondary" @click="addApiParam">添加参数</SystemButton>
          </div>
          <div v-if="apiParams.length === 0" class="api-params__empty">未配置请求参数</div>
          <div v-for="(param, index) in apiParams" :key="index" class="api-params__row">
            <label class="system-dialog-field">
              <span>参数名</span>
              <input v-model.trim="param.name" maxlength="64" placeholder="例如 systemId"/>
            </label>
            <label class="system-dialog-field">
              <span>取值来源</span>
              <SystemSelectField v-model="param.source" :clearable="false"
                                 :options="API_DATA_SOURCE_PARAM_OPTIONS"
                                 @change="changeApiParamSource(param)"/>
            </label>
            <label class="system-dialog-field">
              <span>{{ param.source === ApiDataSourceParamSource.FIXED ? '固定值' : '来源字段' }}</span>
              <input v-if="param.source === ApiDataSourceParamSource.FIXED" v-model="param.value" placeholder="请输入固定值"/>
              <input v-else v-model.trim="param.sourceField" maxlength="64" placeholder="请输入字段名"/>
            </label>
            <div class="api-params__required">
              <input v-model="param.required" type="checkbox"/>
              <span>必填</span>
            </div>
            <SystemButton class="api-params__remove" size="compact" variant="ghost" @click="removeApiParam(index)">
              删除
            </SystemButton>
          </div>
        </div>
        <label class="system-dialog-field">
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label class="system-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>
        <label class="system-dialog-field system-dialog-field--full">
          <span>备注</span>
          <textarea v-model="form.remark" rows="3"/>
        </label>
      </div>
      <template #footer="{close, submit: submitDialog}">
        <SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton>
        <SystemButton :disabled="loading" size="dialog" variant="primary" @click="submitDialog">
          {{ loading ? '保存中...' : '保存' }}
        </SystemButton>
      </template>
  </SystemDialog>
</template>

<style scoped>
.api-params {
  display: grid;
  gap: 10px;
}

.array-options {
  display: grid;
  gap: 10px;
}

.array-options__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.array-options__empty {
  padding: 12px;
  border: 1px dashed #c9dbe9;
  border-radius: 6px;
  color: #64748b;
  text-align: center;
}

.array-options__row {
  --array-option-label-height: 18px;
  --array-option-field-gap: 7px;
  display: grid;
  grid-template-columns: 1fr 1fr auto;
  align-items: start;
  gap: 10px;
  padding: 12px;
  border: 1px solid #dce8f0;
  border-radius: 6px;
  background: #f8fbfd;
}

.array-options__remove {
  align-self: start;
  margin-top: calc(var(--array-option-label-height) + var(--array-option-field-gap) + 4px);
}

.api-params__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.api-params__empty {
  padding: 12px;
  border: 1px dashed #c9dbe9;
  border-radius: 6px;
  color: #64748b;
  text-align: center;
}

.api-params__row {
  --api-param-label-height: 18px;
  --api-param-field-gap: 7px;
  display: grid;
  grid-template-columns: 1fr 1.1fr 1.2fr auto auto;
  align-items: start;
  gap: 10px;
  padding: 12px;
  border: 1px solid #dce8f0;
  border-radius: 6px;
  background: #f8fbfd;
}

.api-params__required {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 42px;
  margin-top: calc(var(--api-param-label-height) + var(--api-param-field-gap));
  white-space: nowrap;
}

.api-params__required input {
  width: 16px;
  height: 16px;
  margin: 0;
  accent-color: var(--system-primary, #0099cc);
}

.api-params__required span,
.api-params__row > .system-dialog-field > span {
  line-height: var(--api-param-label-height);
}

.api-params__remove {
  align-self: start;
  margin-top: calc(var(--api-param-label-height) + var(--api-param-field-gap) + 4px);
  min-height: 34px !important;
  padding-inline: 12px !important;
  border-color: #efc7cf !important;
  border-radius: 8px !important;
  background: #fff7f8 !important;
  color: #c0364e !important;
  box-shadow: none !important;
}

.api-params__remove:hover:not(:disabled) {
  border-color: #dc7f90 !important;
  background: #ffedf0 !important;
  color: #a52c40 !important;
}

@media (max-width: 640px) {
  .api-params__row {
    grid-template-columns: 1fr;
  }

  .array-options__row {
    grid-template-columns: 1fr;
  }
}
</style>

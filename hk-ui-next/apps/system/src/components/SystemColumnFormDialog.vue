<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemPagedSelectField from './SystemPagedSelectField.vue'

import {computed, reactive, ref, watch} from 'vue'
import {
  API_DATA_SOURCE_PARAM_OPTIONS,
  type ApiDataSourceParam,
  COLUMN_DATA_TYPE_OPTIONS,
  type ColumnRow,
  type PageRow
} from '@hk/core'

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
  dataType: 'STRING',
  dataSource: '',
  dataSourceParams: '',
  orderNum: 0,
  status: '0',
  remark: ''
})
const apiParams = ref<ApiDataSourceParam[]>([])

function parseApiParams(value?: string) {
  if (!value?.trim()) return []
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
        dataType: 'STRING',
        dataSource: '',
        dataSourceParams: '',
        orderNum: 0,
        status: '0',
        remark: '', ...value
      })
      apiParams.value = parseApiParams(value.dataSourceParams)
    },
    {immediate: true, deep: true}
)

function changeDataType() {
  form.dataSource = ''
  form.dataSourceParams = ''
  apiParams.value = []
}

function addApiParam() {
  apiParams.value = [...apiParams.value, {
    name: '',
    source: 'QUERY_FIELD',
    sourceField: '',
    required: false
  }]
}

function removeApiParam(index: number) {
  apiParams.value = apiParams.value.filter((_, currentIndex) => currentIndex !== index)
}

function changeApiParamSource(param: ApiDataSourceParam) {
  if (param.source === 'FIXED') {
    delete param.sourceField
    param.value = ''
  } else {
    delete param.value
    param.sourceField = ''
  }
}

function submit() {
  form.dataSourceParams = form.dataType === 'API' && apiParams.value.length > 0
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
        if (column.columnId === undefined || column.columnId === null) continue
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
      if (!form.parentId) return
      const parent = props.columns.find((column) => String(column.columnId) === String(form.parentId))
      if (!parent || String(parent.pageId || '') !== String(pageId || '')) form.parentId = 0
    }
)
</script>

<template>
  <div v-if="open" class="catalog-mask">
    <section class="catalog-dialog">
      <header>
        <h2>{{ title }}</h2>
        <button type="button" @click="emit('close')">关闭</button>
      </header>
      <div class="catalog-grid">
        <label class="full">
          <span>绑定页面</span>
          <SystemPagedSelectField v-model="form.pageId" :options="pages" option-label="pageName" option-value="pageId"
                                  :has-more="pagesHasMore" :loading-more="pagesLoadingMore" placeholder="请选择"
                                  @load-more="emit('load-more-pages')"/>
        </label>
        <label class="full">
          <span>父节点</span>
          <SystemPagedSelectField v-model="form.parentId" :clearable="false" :options="parentOptions"
                                  :has-more="columnsHasMore" :loading-more="columnsLoadingMore"
                                  placeholder="请选择父节点" @load-more="emit('load-more-columns')"/>
        </label>
        <label>
          <span>列编码</span>
          <input v-model="form.columnCode"/>
        </label>
        <label>
          <span>列名称</span>
          <input v-model="form.columnName"/>
        </label>
        <label>
          <span>数据类型</span>
          <SystemSelectField v-model="form.dataType" :clearable="false" :options="COLUMN_DATA_TYPE_OPTIONS"
                             placeholder="请选择数据类型" @change="changeDataType"/>
        </label>
        <label v-if="form.dataType === 'ENUM'" class="full">
          <span>数据来源</span>
          <SystemSelectField v-model="form.dataSource" :clearable="false" :options="enumDataSources"
                             placeholder="请选择枚举缓存 Key"/>
        </label>
        <label v-if="form.dataType === 'API'" class="full">
          <span>数据来源</span>
          <input v-model.trim="form.dataSource" maxlength="255"
                 placeholder="请输入网关相对路径，例如 /system/user/options"/>
        </label>
        <div v-if="form.dataType === 'API'" class="api-params full">
          <div class="api-params__header">
            <span>请求参数</span>
            <button type="button" @click="addApiParam">添加参数</button>
          </div>
          <div v-if="apiParams.length === 0" class="api-params__empty">未配置请求参数</div>
          <div v-for="(param, index) in apiParams" :key="index" class="api-params__row">
            <label>
              <span>参数名</span>
              <input v-model.trim="param.name" maxlength="64" placeholder="例如 systemId"/>
            </label>
            <label>
              <span>取值来源</span>
              <SystemSelectField v-model="param.source" :clearable="false"
                                 :options="API_DATA_SOURCE_PARAM_OPTIONS"
                                 @change="changeApiParamSource(param)"/>
            </label>
            <label>
              <span>{{ param.source === 'FIXED' ? '固定值' : '来源字段' }}</span>
              <input v-if="param.source === 'FIXED'" v-model="param.value" placeholder="请输入固定值"/>
              <input v-else v-model.trim="param.sourceField" maxlength="64" placeholder="请输入字段名"/>
            </label>
            <label class="api-params__required">
              <input v-model="param.required" type="checkbox"/>
              <span>必填</span>
            </label>
            <button class="api-params__remove" type="button" @click="removeApiParam(index)">删除</button>
          </div>
        </div>
        <label>
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label>
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>
        <label class="full">
          <span>备注</span>
          <textarea v-model="form.remark" rows="3"/>
        </label>
      </div>
      <footer>
        <button type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="primary" @click="submit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.catalog-mask {
  position: fixed;
  inset: 0;
  z-index: 60;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .42)
}

.catalog-dialog {
  width: min(880px, 100%);
  padding: 24px;
  border-radius: 8px;
  background: #fff
}

.catalog-dialog header, .catalog-dialog footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px
}

.catalog-dialog h2 {
  margin: 0;
  font-size: 20px
}

.catalog-dialog button {
  border: 0;
  background: #e2e8f0;
  cursor: pointer
}

.catalog-grid {
  margin-top: 20px;
  display: grid;
  grid-template-columns:1fr 1fr;
  gap: 14px
}

.catalog-grid label {
  display: grid;
  gap: 7px
}

.catalog-grid .full {
  grid-column: 1/-1
}

.catalog-grid span {
  font-size: 12px;
  font-weight: 700;
  color: #334155
}

.catalog-grid input, .catalog-grid select, .catalog-grid textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, .38);
  border-radius: 6px;
  padding: 8px 10px;
  font: inherit
}

.catalog-dialog footer {
  margin-top: 20px;
  justify-content: flex-end
}

.catalog-dialog .primary {
  background: #2563eb;
  color: white
}

.catalog-dialog .primary:disabled {
  opacity: .6;
  cursor: not-allowed
}

.api-params {
  display: grid;
  gap: 10px;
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
  display: grid;
  grid-template-columns: 1fr 1.1fr 1.2fr auto auto;
  align-items: end;
  gap: 10px;
  padding: 12px;
  border: 1px solid #dce8f0;
  border-radius: 6px;
  background: #f8fbfd;
}

.api-params__required {
  display: flex !important;
  grid-auto-flow: column;
  align-items: center;
  gap: 6px !important;
  min-height: 38px;
  white-space: nowrap;
}

.api-params__required input {
  width: auto;
}

.api-params__remove {
  min-height: 38px;
  color: #b91c1c;
}

@media (max-width: 640px) {
  .catalog-grid {
    grid-template-columns:1fr
  }

  .catalog-grid .full {
    grid-column: auto
  }

  .api-params__row {
    grid-template-columns: 1fr;
  }
}
</style>

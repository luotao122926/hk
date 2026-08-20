<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {computed, reactive, watch} from 'vue'
import {COLUMN_DATA_TYPE_OPTIONS, type ColumnRow, type PageRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: ColumnRow
  pages: PageRow[]
  columns: ColumnRow[]
  enumDataSources: string[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: ColumnRow] }>()
const form = reactive<ColumnRow>({
  pageId: '',
  parentId: 0,
  columnCode: '',
  columnName: '',
  dataType: 'STRING',
  dataSource: '',
  orderNum: 0,
  status: '0',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => Object.assign(form, {
      pageId: '',
      parentId: 0,
      columnCode: '',
      columnName: '',
      dataType: 'STRING',
      dataSource: '',
      orderNum: 0,
      status: '0',
      remark: '', ...value
    }),
    {immediate: true, deep: true}
)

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
          <SystemSelectField v-model="form.pageId" :options="pages" option-value="pageId" option-label="pageName" placeholder="请选择" />
        </label>
        <label class="full">
          <span>父节点</span>
          <SystemSelectField v-model="form.parentId" :clearable="false" :options="parentOptions"
                             placeholder="请选择父节点"/>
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
                             placeholder="请选择数据类型" @change="form.dataSource = ''"/>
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
        <label>
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label>
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]" placeholder="请选择" />
        </label>
        <label class="full">
          <span>备注</span>
          <textarea v-model="form.remark" rows="3"/>
        </label>
      </div>
      <footer>
        <button type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="primary" @click="emit('submit', { ...form })">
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
  width: min(640px, 100%);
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

@media (max-width: 640px) {
  .catalog-grid {
    grid-template-columns:1fr
  }

  .catalog-grid .full {
    grid-column: auto
  }
}
</style>

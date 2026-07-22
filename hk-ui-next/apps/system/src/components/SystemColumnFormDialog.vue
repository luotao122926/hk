<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {ColumnRow, PageRow} from '@hk/core'

const props = defineProps<{ open: boolean; loading: boolean; title: string; modelValue: ColumnRow; pages: PageRow[] }>()
const emit = defineEmits<{ close: []; submit: [payload: ColumnRow] }>()
const form = reactive<ColumnRow>({pageId: '', columnCode: '', columnName: '', orderNum: 0, status: '0', remark: ''})

watch(
    () => props.modelValue,
    (value) => Object.assign(form, {
      pageId: '',
      columnCode: '',
      columnName: '',
      orderNum: 0,
      status: '0',
      remark: '', ...value
    }),
    {immediate: true, deep: true}
)
</script>

<template>
  <div v-if="open" class="catalog-mask" @click.self="emit('close')">
    <section class="catalog-dialog">
      <header>
        <h2>{{ title }}</h2>
        <button type="button" @click="emit('close')">关闭</button>
      </header>
      <div class="catalog-grid">
        <label class="full">
          <span>绑定页面</span>
          <select v-model="form.pageId">
            <option value="">请选择页面</option>
            <option v-for="page in pages" :key="page.pageId" :value="page.pageId">
              {{ page.pageName }}{{ page.path ? `（${page.path}）` : '' }}
            </option>
          </select>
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
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label>
          <span>状态</span>
          <select v-model="form.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select>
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

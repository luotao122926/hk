<script lang="ts" setup>
import SystemPagedSelectField from './SystemPagedSelectField.vue'
import SystemSelectField from './SystemSelectField.vue'

import {reactive, watch} from 'vue'
import type {BtnRow, PageRow} from '@hk/core'

const props = defineProps<{
  open: boolean;
  loading: boolean;
  title: string;
  modelValue: BtnRow;
  pages: PageRow[];
  pagesHasMore?: boolean;
  pagesLoadingMore?: boolean
}>()
const emit = defineEmits<{ close: []; submit: [payload: BtnRow]; 'load-more-pages': [] }>()
const form = reactive<BtnRow>({pageId: '', btnName: '', orderNum: 0, status: '0', remark: ''})

watch(
    () => props.modelValue,
    (value) => Object.assign(form, {pageId: '', btnName: '', orderNum: 0, status: '0', remark: '', ...value}),
    {immediate: true, deep: true}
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
          <SystemPagedSelectField v-model="form.pageId" :has-more="pagesHasMore" :loading-more="pagesLoadingMore" :options="pages"
                                  option-label="pageName" option-value="pageId" placeholder="请选择"
                                  @load-more="emit('load-more-pages')"/>
        </label>
        <label>
          <span>按钮名称</span>
          <input v-model="form.btnName"/>
        </label>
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

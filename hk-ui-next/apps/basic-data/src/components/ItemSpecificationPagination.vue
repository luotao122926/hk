<script lang="ts" setup>
import {computed} from 'vue'

const pageNum = defineModel<number>('pageNum', {required: true})
const pageSize = defineModel<number>('pageSize', {required: true})
const props = defineProps<{ total: number }>()
const emit = defineEmits<{ change: [] }>()
const pageCount = computed(() => Math.max(1, Math.ceil(props.total / pageSize.value)))
const pageStart = computed(() => props.total === 0 ? 0 : (pageNum.value - 1) * pageSize.value + 1)
const pageEnd = computed(() => Math.min(props.total, pageNum.value * pageSize.value))

function changePage(nextPage: number) {
  const normalized = Math.min(Math.max(1, nextPage), pageCount.value)
  if (normalized === pageNum.value) return
  pageNum.value = normalized
  emit('change')
}

function changePageSize(event: Event) {
  pageSize.value = Number((event.target as HTMLSelectElement).value)
  pageNum.value = 1
  emit('change')
}
</script>

<template>
  <div class="specification-pagination">
    <span>第 {{ pageStart }}-{{ pageEnd }} 条 / 共 {{ total }} 条</span>
    <div class="specification-pagination__actions">
      <select :value="pageSize" aria-label="每页条数" @change="changePageSize">
        <option :value="10">10 条/页</option>
        <option :value="20">20 条/页</option>
        <option :value="50">50 条/页</option>
      </select>
      <button :disabled="pageNum <= 1" type="button" @click="changePage(pageNum - 1)">上一页</button>
      <strong>{{ pageNum }} / {{ pageCount }}</strong>
      <button :disabled="pageNum >= pageCount" type="button" @click="changePage(pageNum + 1)">下一页</button>
    </div>
  </div>
</template>

<style scoped>
.specification-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-top: 16px;
  border-top: 1px solid #e2e8f0;
  color: #64748b;
  font-size: 13px;
}

.specification-pagination__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.specification-pagination select, .specification-pagination button {
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 10px;
  background: #fff;
  color: #334155;
}

.specification-pagination button {
  cursor: pointer;
}

.specification-pagination button:disabled {
  cursor: not-allowed;
  opacity: .5;
}

.specification-pagination strong {
  min-width: 54px;
  text-align: center;
  color: #0f172a;
}

@media (max-width: 640px) {
  .specification-pagination {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>

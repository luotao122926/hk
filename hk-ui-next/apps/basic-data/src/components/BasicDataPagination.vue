<script lang="ts" setup>
import {computed} from 'vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'

const pageNum = defineModel<number>('pageNum', {required: true})
const pageSize = defineModel<number>('pageSize', {required: true})
const props = withDefaults(defineProps<{
  total: number
  pageSizes?: number[]
}>(), {
  pageSizes: () => [10, 20, 50, 100]
})
const emit = defineEmits<{ change: [] }>()

const pageCount = computed(() => Math.max(1, Math.ceil(props.total / pageSize.value)))
const pageStart = computed(() => props.total === 0 ? 0 : (pageNum.value - 1) * pageSize.value + 1)
const pageEnd = computed(() => Math.min(props.total, pageNum.value * pageSize.value))

function changePage(nextPage: number) {
  const normalizedPage = Math.min(Math.max(1, nextPage), pageCount.value)
  if (normalizedPage === pageNum.value) return
  pageNum.value = normalizedPage
  emit('change')
}

function changePageSize(value: string | number | Array<string | number> | null) {
  const normalizedSize = Number(value)
  if (!Number.isFinite(normalizedSize) || normalizedSize === pageSize.value) return
  pageSize.value = normalizedSize
  pageNum.value = 1
  emit('change')
}
</script>

<template>
  <div class="basic-data-pagination system-pagination">
    <span>第 {{ pageStart }}-{{ pageEnd }} 条 / 共 {{ total }} 条</span>
    <div class="basic-data-pagination__actions">
      <SystemSelectField :clearable="false" :model-value="pageSize" :options="pageSizes"
                         placeholder="每页条数" size="small" @change="changePageSize"/>
      <button :disabled="pageNum <= 1" type="button" @click="changePage(pageNum - 1)">上一页</button>
      <strong>{{ pageNum }} / {{ pageCount }}</strong>
      <button :disabled="pageNum >= pageCount" type="button" @click="changePage(pageNum + 1)">下一页</button>
    </div>
  </div>
</template>

<style scoped>
.basic-data-pagination {
  margin-top: auto;
  padding-top: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  border-top: 1px solid rgba(148, 163, 184, .18);
  color: #64748b;
  font-size: 13px;
}

.basic-data-pagination__actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.basic-data-pagination button {
  height: 32px;
  min-width: 66px;
  padding: 0 10px;
  border: 1px solid rgba(148, 163, 184, .32);
  border-radius: 10px;
  background: #fff;
  color: #0f172a;
  font-family: inherit;
  font-size: 13px;
  cursor: pointer;
}

.basic-data-pagination button:disabled {
  color: #94a3b8;
  cursor: not-allowed;
}

.basic-data-pagination strong {
  min-width: 58px;
  color: #334155;
  text-align: center;
}

@media (max-width: 640px) {
  .basic-data-pagination {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>

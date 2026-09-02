<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {computed} from 'vue'

const pageNum = defineModel<number>('pageNum', {required: true})
const pageSize = defineModel<number>('pageSize', {required: true})

const props = withDefaults(
    defineProps<{
      total: number
      pageSizes?: number[]
    }>(),
    {
      pageSizes: () => [10, 20, 50, 100]
    }
)

const emit = defineEmits<{
  change: []
}>()

const pageCount = computed(() => Math.max(1, Math.ceil(props.total / pageSize.value)))
const pageStart = computed(() => (props.total === 0 ? 0 : (pageNum.value - 1) * pageSize.value + 1))
const pageEnd = computed(() => Math.min(props.total, pageNum.value * pageSize.value))
const canPrev = computed(() => pageNum.value > 1)
const canNext = computed(() => pageNum.value < pageCount.value)

function updatePage(nextPage: number) {
  const normalizedPage = Math.min(Math.max(1, nextPage), pageCount.value)
  if (normalizedPage === pageNum.value) {
    return
  }
  pageNum.value = normalizedPage
  emit('change')
}

function updatePageSize(nextSize: string | number | Array<string | number> | null) {
  const normalizedSize = Number(nextSize)
  if (!Number.isFinite(normalizedSize) || normalizedSize === pageSize.value) {
    return
  }
  pageSize.value = normalizedSize
  pageNum.value = 1
  emit('change')
}
</script>

<template>
  <div class="system-pagination">
    <div class="system-pagination__summary">
      第 {{ pageStart }}-{{ pageEnd }} 条 / 共 {{ total }} 条
    </div>

    <div class="system-pagination__controls">
      <SystemSelectField :clearable="false" :model-value="pageSize" :options="pageSizes" placeholder="每页条数"
                         size="small" @change="updatePageSize"/>

      <button :disabled="!canPrev" type="button" @click="updatePage(pageNum - 1)">上一页</button>
      <span class="system-pagination__page">{{ pageNum }} / {{ pageCount }}</span>
      <button :disabled="!canNext" type="button" @click="updatePage(pageNum + 1)">下一页</button>
    </div>
  </div>
</template>

<style scoped>
.system-pagination {
  margin-top: auto;
  padding-top: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  border-top: 1px solid rgba(148, 163, 184, 0.18);
  color: #64748b;
  font-size: 13px;
}

.system-pagination__controls {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.system-pagination__size,
.system-pagination button {
  height: 32px;
  border: 1px solid rgba(148, 163, 184, 0.32);
  border-radius: 10px;
  background: #fff;
  color: #0f172a;
  font-size: 13px;
}

.system-pagination__size {
  padding: 0 8px;
}

.system-pagination button {
  min-width: 66px;
  padding: 0 10px;
  cursor: pointer;
}

.system-pagination button:not(:disabled):hover {
  border-color: #16a34a;
  color: #15803d;
}

.system-pagination button:disabled {
  color: #94a3b8;
  cursor: not-allowed;
}

.system-pagination__page {
  min-width: 58px;
  text-align: center;
  font-weight: 800;
  color: #334155;
}

@media (max-width: 720px) {
  .system-pagination {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>


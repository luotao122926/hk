<script setup lang="ts">
import {computed} from 'vue'
import type {TenantOption} from '@hk/core'

const props = defineProps<{
  tenants: TenantOption[]
  modelValue: string | number | null
  loading: boolean
}>()

const emit = defineEmits<{
  change: [tenantId: string | number]
}>()

const value = computed(() => props.modelValue == null ? '' : String(props.modelValue))

function handleChange(event: Event) {
  const tenantId = (event.target as HTMLSelectElement).value
  const tenant = props.tenants.find((item) => String(item.tenantId) === tenantId)
  if (tenant) emit('change', tenant.tenantId)
}
</script>

<template>
  <label class="platform-tenant-select">
    <span>当前租户</span>
    <select :disabled="loading || !tenants.length" :value="value" @change="handleChange">
      <option v-if="!tenants.length" value="">{{ loading ? '租户加载中...' : '暂无可访问租户' }}</option>
      <option v-for="tenant in tenants" :key="tenant.tenantId" :value="String(tenant.tenantId)">
        {{ tenant.tenantName }} ({{ tenant.tenantCode }})
      </option>
    </select>
  </label>
</template>

<style scoped>
.platform-tenant-select {
  min-width: 230px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
}

.platform-tenant-select select {
  min-width: 0;
  flex: 1;
  height: 34px;
  padding: 0 28px 0 10px;
  border: 1px solid #cbd5e1;
  border-radius: 5px;
  background: #fff;
  color: #17212b;
  font: inherit;
  cursor: pointer;
}

.platform-tenant-select select:focus-visible {
  outline: 2px solid #2563eb;
  outline-offset: 2px;
}

.platform-tenant-select select:disabled {
  cursor: not-allowed;
  opacity: .65;
}

@media (max-width: 700px) {
  .platform-tenant-select {
    width: 100%;
  }
}
</style>

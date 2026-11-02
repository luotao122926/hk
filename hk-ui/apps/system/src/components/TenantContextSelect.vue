<script lang="ts" setup>
import {computed} from 'vue'
import type {TenantOption} from '@hk/core'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  tenants: TenantOption[]
  modelValue: string | number | null
  loading: boolean
  errorMessage: string
}>()

const emit = defineEmits<{
  change: [tenantId: string | number]
}>()

const options = computed(() => props.tenants.map((tenant) => ({
  value: tenant.tenantId,
  label: `${tenant.tenantName} (${tenant.tenantCode})`
})))

function handleChange(value: string | number | Array<string | number> | null) {
  if (value == null || Array.isArray(value)) {
    return
  }
  emit('change', value)
}
</script>

<template>
  <div class="tenant-context-select">
    <span class="tenant-context-select__label">当前租户</span>
    <SystemSelectField
        :clearable="false"
        :disabled="loading || !options.length"
        :model-value="modelValue"
        :options="options"
        :placeholder="loading ? '租户加载中...' : '暂无可访问租户'"
        @change="handleChange"
    />
    <span v-if="errorMessage" class="tenant-context-select__error">{{ errorMessage }}</span>
  </div>
</template>

<style scoped>
.tenant-context-select {
  width: min(300px, 38vw);
  display: flex;
  align-items: center;
  gap: 9px;
}

.tenant-context-select__label {
  flex: none;
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.tenant-context-select__error {
  max-width: 150px;
  color: #b91c1c;
  font-size: 12px;
  line-height: 1.35;
}

@media (max-width: 760px) {
  .tenant-context-select {
    width: 100%;
  }
}
</style>

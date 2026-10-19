<script lang="ts" setup>
import {computed} from 'vue'
import {formatDisplayTime, type SystemAuditFields} from '@hk/core'

type AuditColumnCode = keyof SystemAuditFields

interface AuditColumnDefinition {
  code: AuditColumnCode
  label: string
}

const props = withDefaults(defineProps<{
  fields?: AuditColumnCode[]
  mode: 'header' | 'cells'
  row?: SystemAuditFields
}>(), {
  fields: () => ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark'],
  row: () => ({})
})

const definitions: Record<AuditColumnCode, AuditColumnDefinition> = {
  createBy: {code: 'createBy', label: '创建人'},
  createTime: {code: 'createTime', label: '创建时间'},
  updateBy: {code: 'updateBy', label: '更新人'},
  updateTime: {code: 'updateTime', label: '更新时间'},
  remark: {code: 'remark', label: '备注'}
}

const baseFieldOrder: AuditColumnCode[] = ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark']

const columns = computed(() => baseFieldOrder
    .filter(field => props.fields.includes(field))
    .map(field => definitions[field]))

function displayValue(code: AuditColumnCode) {
  const value = props.row[code]
  if (code === 'createTime' || code === 'updateTime') {
    return formatDisplayTime(value)
  }
  return value === undefined || value === null || value === '' ? '-' : value
}
</script>

<template>
  <template v-for="column in columns" :key="column.code">
    <th v-if="mode === 'header'" :data-column-code="column.code" class="system-base-column">{{ column.label }}</th>
    <td v-else class="system-base-column">{{ displayValue(column.code) }}</td>
  </template>
</template>

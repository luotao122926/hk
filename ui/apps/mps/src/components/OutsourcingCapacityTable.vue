<script setup lang="ts">
import {computed} from 'vue'
import {formatDisplayTime, type LabelValue, type OutsourcingCapacityRow} from 'core'
import {SystemButton, SystemRowActions} from 'ui'

const props = defineProps<{rows: OutsourcingCapacityRow[]; types: LabelValue<string>[]; units: LabelValue<string>[]}>()
const emit = defineEmits<{edit: [id?: string | number]; remove: [id?: string | number]}>()
const typeLabels = computed(() => new Map(props.types.map(option => [option.value, option.label])))
const unitLabels = computed(() => new Map(props.units.map(option => [option.value, option.label])))
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="supplierCode">厂家编码</th>
      <th data-column-code="supplierName">厂家名称</th>
      <th data-column-code="supplierOrgCode">厂家组织编码</th>
      <th data-column-code="supplierOrgName">厂家组织名称</th>
      <th data-column-code="capacityType">产能类型</th>
      <th data-column-code="capacityValue">产能值（天）</th>
      <th data-column-code="unit">单位</th>
      <th data-column-code="leadTimeDays">周期（天）</th>
      <th data-column-code="status">状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ row.supplierCode || '-' }}</td>
      <td>{{ row.supplierName || '-' }}</td>
      <td>{{ row.supplierOrgCode || '-' }}</td>
      <td>{{ row.supplierOrgName || '-' }}</td>
      <td>{{ typeLabels.get(row.capacityType) || row.capacityType }}</td>
      <td>{{ row.capacityType === 'INFINITE' ? '/' : row.capacityValue ?? '-' }}</td>
      <td>{{ row.unit ? unitLabels.get(row.unit) || row.unit : '-' }}</td>
      <td>{{ row.leadTimeDays ?? '-' }}</td>
      <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
      <td>{{ row.createBy || '-' }}</td>
      <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
      <td>{{ row.updateBy || '-' }}</td>
      <td>{{ formatDisplayTime(row.updateTime) || '-' }}</td>
      <td>{{ row.remark || '-' }}</td>
      <td class="system-table-operation-cell"><SystemRowActions>
        <SystemButton data-button-name="编辑" variant="ghost" @click="emit('edit', row.id)">编辑</SystemButton>
        <SystemButton data-button-name="删除" variant="danger" @click="emit('remove', row.id)">删除</SystemButton>
      </SystemRowActions></td>
    </tr></tbody>
  </table>
</template>

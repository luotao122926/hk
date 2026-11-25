<script setup lang="ts">
import {computed} from 'vue'
import {formatDisplayTime, type LabelValue, type OutsourcingQuotaRow} from 'core'
import {SystemButton, SystemRowActions} from 'ui'

const props = defineProps<{rows: OutsourcingQuotaRow[]; units: LabelValue<string>[]}>()
const emit = defineEmits<{edit: [id?: string | number]; remove: [id?: string | number]}>()
const unitLabels = computed(() => new Map(props.units.map(option => [option.value, option.label])))
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="companyCode">公司编码</th>
      <th data-column-code="companyName">公司名称</th>
      <th data-column-code="monthlyLimit">单月上限</th>
      <th data-column-code="unit">单位</th>
      <th data-column-code="status">状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ row.companyCode }}</td><td>{{ row.companyName }}</td>
      <td>{{ row.monthlyLimit ?? '-' }}</td>
      <td>{{ unitLabels.get(row.unit) || row.unit }}</td>
      <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
      <td>{{ row.createBy || '-' }}</td><td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
      <td>{{ row.updateBy || '-' }}</td><td>{{ formatDisplayTime(row.updateTime) || '-' }}</td>
      <td>{{ row.remark || '-' }}</td>
      <td class="system-table-operation-cell"><SystemRowActions>
        <SystemButton data-button-name="编辑" variant="ghost" @click="emit('edit', row.id)">编辑</SystemButton>
        <SystemButton data-button-name="删除" variant="danger" @click="emit('remove', row.id)">删除</SystemButton>
      </SystemRowActions></td>
    </tr></tbody>
  </table>
</template>

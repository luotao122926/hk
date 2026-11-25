<script setup lang="ts">
import {formatDisplayTime, type LabelValue, type ToolRow} from 'core'
import {SystemButton, SystemRowActions} from 'ui'

defineProps<{rows: ToolRow[]; types: LabelValue<string>[]}>()
const emit = defineEmits<{edit: [id?: number]; remove: [id?: number]}>()
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="toolType">类型</th>
      <th data-column-code="availableQty">可用数量</th>
      <th data-column-code="productionRatio">投产比</th>
      <th data-column-code="toolCode">编码</th>
      <th data-column-code="toolName">名称</th>
      <th data-column-code="status">数据状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ types.find(option => option.value === row.toolType)?.label || row.toolType }}</td>
      <td>{{ row.availableQty ?? '-' }}</td>
      <td>{{ row.productionRatio ?? '-' }}</td>
      <td>{{ row.toolCode }}</td><td>{{ row.toolName }}</td>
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

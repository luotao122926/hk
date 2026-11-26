<script setup lang="ts">
import {formatDisplayTime, type ItemRoutingStageRow} from 'core'
import {SystemButton, SystemRowActions} from 'ui'

defineProps<{rows: ItemRoutingStageRow[]}>()
const emit = defineEmits<{edit: [id?: string | number]; remove: [id?: string | number]}>()
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="itemCode">物料编码</th>
      <th data-column-code="itemName">物料名称</th>
      <th data-column-code="routingVersion">工艺路线版本</th>
      <th data-column-code="processSegmentCode">工艺段编码</th>
      <th data-column-code="processSegmentName">工艺段名称</th>
      <th data-column-code="cycleDays">周期（天）</th>
      <th data-column-code="status">状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ row.itemCode || '-' }}</td>
      <td>{{ row.itemName || '-' }}</td>
      <td>{{ row.routingVersion || '-' }}</td>
      <td>{{ row.processSegmentCode || '-' }}</td>
      <td>{{ row.processSegmentName || '-' }}</td>
      <td>{{ row.cycleDays ?? '-' }}</td>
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

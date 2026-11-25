<script setup lang="ts">
import {formatDisplayTime, type StandardRoutingStepRow} from 'core'
import {SystemButton, SystemRowActions} from 'ui'

defineProps<{rows: StandardRoutingStepRow[]}>()
const emit = defineEmits<{edit: [id?: number]; remove: [id?: number]}>()
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="standardRoutingStepCode">标准工艺路径编号</th>
      <th data-column-code="seqNo">顺序号</th>
      <th data-column-code="standardRoutingCode">标准工序编码</th>
      <th data-column-code="standardRoutingName">标准工序名称</th>
      <th data-column-code="status">数据状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ row.standardRoutingStepCode }}</td><td>{{ row.seqNo }}</td><td>{{ row.standardRoutingCode }}</td><td>{{ row.standardRoutingName }}</td>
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

<script setup lang="ts">
import {formatDisplayTime, type RoutingStepRow} from 'core'
import {SystemButton, SystemRowActions} from 'ui'
defineProps<{rows: RoutingStepRow[]}>()
const emit = defineEmits<{edit: [id?: string | number]; remove: [id?: string | number]}>()
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="routingCode">工艺路径编码</th>
      <th data-column-code="routingName">工艺路径名称</th>
      <th data-column-code="operationCode">工序编码</th>
      <th data-column-code="operationName">工序名称</th>
      <th data-column-code="seqNo">顺序号</th>
      <th data-column-code="sandblastingNumber">喷砂层数</th>
      <th data-column-code="sandblastingTime">喷砂时间（分钟）</th>
      <th data-column-code="dryTime">干燥时间（小时）</th>
      <th data-column-code="status">数据状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ row.routingCode ?? '-' }}</td>
      <td>{{ row.routingName ?? '-' }}</td>
      <td>{{ row.operationCode ?? '-' }}</td>
      <td>{{ row.operationName ?? '-' }}</td>
      <td>{{ row.seqNo ?? '-' }}</td>
      <td>{{ row.sandblastingNumber ?? '-' }}</td>
      <td>{{ row.sandblastingTime ?? '-' }}</td>
      <td>{{ row.dryTime ?? '-' }}</td>
      <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
      <td>{{ row.createBy ?? '-' }}</td>
      <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
      <td>{{ row.updateBy ?? '-' }}</td>
      <td>{{ formatDisplayTime(row.updateTime) || '-' }}</td>
      <td>{{ row.remark ?? '-' }}</td>
      <td class="system-table-operation-cell"><SystemRowActions>
        <SystemButton data-button-name="编辑" variant="ghost" @click="emit('edit', row.id)">编辑</SystemButton>
        <SystemButton data-button-name="删除" variant="danger" @click="emit('remove', row.id)">删除</SystemButton>
      </SystemRowActions></td>
    </tr></tbody>
  </table>
</template>

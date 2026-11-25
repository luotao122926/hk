<script setup lang="ts">
import {formatDisplayTime, getCommonEnumOptions, showError, type LabelValue, type StandardRoutingResourcePoolRow} from 'core'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {SystemButton, SystemRowActions} from 'ui'

defineProps<{rows: StandardRoutingResourcePoolRow[]}>()
const emit = defineEmits<{edit: [id?: number]; remove: [id?: number]}>()
const priorities = ref<LabelValue<string>[]>([])
onMounted(async () => {
  try {
    priorities.value = await getCommonEnumOptions('StandardRoutingPoolPriority', runtimeEnv.prefixes.basicData, false)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '加载优先级名称失败')
  }
})
function priorityLabel(code: string) {
  return priorities.value.find(option => option.value === code)?.label || '-'
}
</script>

<template>
  <table>
    <thead><tr>
      <th data-column-code="standardRoutingCode">标准工序编码</th>
      <th data-column-code="standardRoutingName">标准工序名称</th>
      <th data-column-code="poolCode">资源池编码</th>
      <th data-column-code="poolName">资源池名称</th>
      <th data-column-code="priorityFlag">优先级</th>
      <th data-column-code="status">数据状态</th>
      <th data-column-code="createBy">创建人</th>
      <th data-column-code="createTime">创建时间</th>
      <th data-column-code="updateBy">更新人</th>
      <th data-column-code="updateTime">更新时间</th>
      <th data-column-code="remark">备注</th>
      <th class="system-table-operation-column">操作</th>
    </tr></thead>
    <tbody><tr v-for="row in rows" :key="row.id">
      <td>{{ row.standardRoutingCode }}</td><td>{{ row.standardRoutingName }}</td>
      <td>{{ row.poolCode }}</td><td>{{ row.poolName }}</td><td>{{ priorityLabel(row.priorityFlag) }}</td>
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

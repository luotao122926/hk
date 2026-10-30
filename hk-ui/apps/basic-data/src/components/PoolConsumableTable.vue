<script setup lang="ts">
import {formatDisplayTime, type LabelValue, type PoolConsumableRow} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'

const props = defineProps<{rows: PoolConsumableRow[]; loading: boolean; enums: Record<string, LabelValue<string>[]>}>()
const emit = defineEmits<{edit: [id?: number]; remove: [id?: number]}>()

function enumLabel(type: string, code?: string) {
  return props.enums[type]?.find(option => option.value === code)?.label || code || '-'
}
</script>

<template>
  <div class="basic-data-table-wrap system-table-layout-wrap">
    <table>
      <thead><tr>
        <th data-column-code="poolCode">资源池编码</th>
        <th data-column-code="poolName">资源池名称</th>
        <th data-column-code="outputItemCode">产出物料编码</th>
        <th data-column-code="outputItemName">产出物料名称</th>
        <th data-column-code="consumableItemCode">耗材备件编码</th>
        <th data-column-code="consumableItemName">耗材备件名称</th>
        <th data-column-code="consumptionBaseType">消耗基数类型</th>
        <th data-column-code="consumptionRate">消耗系数</th>
        <th data-column-code="effectiveFrom">生效日期起</th>
        <th data-column-code="effectiveTo">生效日期止</th>
        <th data-column-code="status">启停状态</th>
        <th data-column-code="createBy">创建人</th>
        <th data-column-code="createTime">创建时间</th>
        <th data-column-code="updateBy">更新人</th>
        <th data-column-code="updateTime">更新时间</th>
        <th data-column-code="remark">备注</th>
        <th class="system-table-operation-column">操作</th>
      </tr></thead>
      <tbody><tr v-for="row in rows" :key="row.id">
        <td>{{ row.poolCode ?? '-' }}</td>
        <td>{{ row.poolName ?? '-' }}</td>
        <td>{{ row.outputItemCode ?? '-' }}</td>
        <td>{{ row.outputItemName ?? '-' }}</td>
        <td>{{ row.consumableItemCode ?? '-' }}</td>
        <td>{{ row.consumableItemName ?? '-' }}</td>
        <td>{{ enumLabel('ConsumptionBaseType', row.consumptionBaseType) }}</td>
        <td>{{ row.consumptionRate ?? '-' }}</td>
        <td>{{ formatDisplayTime(row.effectiveFrom) || '-' }}</td>
        <td>{{ formatDisplayTime(row.effectiveTo) || '-' }}</td>
        <td>{{ enumLabel('CommonStatus', row.status) }}</td>
        <td>{{ row.createBy ?? '-' }}</td>
        <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
        <td>{{ row.updateBy ?? '-' }}</td>
        <td>{{ formatDisplayTime(row.updateTime) || '-' }}</td>
        <td>{{ row.remark ?? '-' }}</td>
        <td class="system-table-operation-cell">
          <SystemRowActions>
            <SystemButton data-button-name="编辑" variant="ghost" @click="emit('edit', row.id)">编辑</SystemButton>
            <SystemButton data-button-name="删除" variant="danger" @click="emit('remove', row.id)">删除</SystemButton>
          </SystemRowActions>
        </td>
      </tr></tbody>
    </table>
    <p v-if="loading">正在加载资源池耗材消耗...</p>
    <p v-else-if="!rows.length">暂无资源池耗材消耗</p>
  </div>
</template>

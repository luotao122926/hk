<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {vSystemListLoading, SystemButton, SystemRowActions} from 'ui'
import {formatDisplayTime, getCommonEnumOptions, showError, showNotice, type LabelValue} from 'core'
import {runtimeEnv} from 'config/runtime'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import OrderExecutionFormDialog from '../components/OrderExecutionFormDialog.vue'
import {useOrderExecutions} from '../composables/useOrderExecutions'

withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const {loading, saving, detailLoading, formReady, dialogError, rows, total, query, formOpen, formTitle,
    formModel, hasRows, fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery} = useOrderExecutions()
const statuses = ref<LabelValue<string>[]>([])
const sources = ref<LabelValue<string>[]>([])
function label(options: LabelValue<string>[], value: string) {
    return options.find(option => option.value === value)?.label || '-'
}
async function search() {
    query.pageNum = 1
    await fetchRows()
}
async function remove(id?: string) {
    if (await showNotice('确认删除所选订单行执行记录吗？')) await removeRow(id)
}
onMounted(() => {
    void fetchRows()
    void Promise.all([getCommonEnumOptions('OrderExecutionStatus', runtimeEnv.prefixes.mps, false),
        getCommonEnumOptions('OrderExecutionDataSource', runtimeEnv.prefixes.mps, false)])
        .then(([statusOptions, sourceOptions]) => {statuses.value = statusOptions; sources.value = sourceOptions})
        .catch(error => showError(error instanceof Error ? error.message : '加载执行枚举失败'))
})
</script>

<template>
  <main class="basic-data-page system-standard-page" :class="{'is-embedded': embedded}">
    <section class="hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.mps" :loading="loading" :query="query"
                             @reset="resetQuery" @search="search">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreate">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="orderExecution" embedded
                              filename="订单行执行.xlsx" service-name="mps" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead><tr>
            <th data-column-code="orderCode">订单编码</th>
            <th data-column-code="orderLineNo">订单行号</th>
            <th data-column-code="itemCode">物料编码</th>
            <th data-column-code="itemName">物料名称</th>
            <th data-column-code="planLocationCode">计划地点编码</th>
            <th data-column-code="planLocationName">计划地点名称</th>
            <th data-column-code="actualCompletedQty">实际完成数量</th>
            <th data-column-code="actualStartDate">实际开工日期</th>
            <th data-column-code="expectedFinishDate">预计完工日期</th>
            <th data-column-code="actualFinishDate">实际完工日期</th>
            <th data-column-code="status">执行状态</th>
            <th data-column-code="dataSource">数据来源</th>
            <th data-column-code="createBy">创建人</th>
            <th data-column-code="createTime">创建时间</th>
            <th data-column-code="updateBy">更新人</th>
            <th data-column-code="updateTime">更新时间</th>
            <th data-column-code="remark">备注</th>
            <th class="system-table-operation-column">操作</th>
          </tr></thead>
          <tbody><tr v-for="row in rows" :key="row.id">
            <td>{{ row.orderCode ?? '-' }}</td>
            <td>{{ row.orderLineNo ?? '-' }}</td>
            <td>{{ row.itemCode ?? '-' }}</td>
            <td>{{ row.itemName ?? '-' }}</td>
            <td>{{ row.planLocationCode ?? '-' }}</td>
            <td>{{ row.planLocationName ?? '-' }}</td>
            <td>{{ row.actualCompletedQty ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.actualStartDate) || '-' }}</td>
            <td>{{ formatDisplayTime(row.expectedFinishDate) || '-' }}</td>
            <td>{{ formatDisplayTime(row.actualFinishDate) || '-' }}</td>
            <td>{{ label(statuses, row.status) }}</td>
            <td>{{ label(sources, row.dataSource) }}</td>
            <td>{{ row.createBy ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td>{{ row.updateBy ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.updateTime) || '-' }}</td>
            <td>{{ row.remark ?? '-' }}</td>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEdit(row.id)">编辑</SystemButton>
                <SystemButton data-button-name="删除" variant="danger" @click="remove(row.id)">删除</SystemButton>
              </SystemRowActions>
            </td>
          </tr></tbody>
        </table>
        <p v-if="loading">正在加载订单行执行记录...</p>
        <p v-else-if="!hasRows">暂无订单行执行记录</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="fetchRows"/>
    </section>
    <OrderExecutionFormDialog :error-message="dialogError" :loading="saving || detailLoading" :ready="formReady"
                             :model-value="formModel" :open="formOpen" :title="formTitle"
                             @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

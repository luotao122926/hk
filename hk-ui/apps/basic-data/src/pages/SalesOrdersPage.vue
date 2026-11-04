<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import SalesOrderFormDialog from '../components/SalesOrderFormDialog.vue'
import {useSalesOrders} from '../composables/useSalesOrders'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useSalesOrders()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选客户订单行吗？')) {
    await removeRow(id)
  }
}

onMounted(fetchRows)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="basic-data-page system-standard-page">
    <section class="hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="resetQuery" @search="search">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreate">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="salesOrder" embedded
                              filename="客户订单行.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead>
          <tr>
            <th data-column-code="orderCode">订单编码</th>
            <th data-column-code="orderLineNo">订单行号</th>
            <th data-column-code="customerCode">客户编码</th>
            <th data-column-code="customerName">客户名称</th>
            <th data-column-code="orderQty">订单数量</th>
            <th data-column-code="deliveryDate">交付日期</th>
            <th data-column-code="priority">优先级</th>
            <th data-column-code="acceptEarlyFlag">是否接受提前</th>
            <th data-column-code="earlyToleranceDays">提前交付时长</th>
            <th data-column-code="lateToleranceDays">延迟交付时长</th>
            <th data-column-code="delayCostRate">延迟成本率</th>
            <th data-column-code="customerOrderNo">客户订单号</th>
            <th data-column-code="status">数据状态</th>
            <th data-column-code="createBy">创建人</th>
            <th data-column-code="createTime">创建时间</th>
            <th data-column-code="updateBy">更新人</th>
            <th data-column-code="updateTime">更新时间</th>
            <th data-column-code="remark">备注</th>
            <th class="system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.orderCode ?? '-' }}</td>
            <td>{{ row.orderLineNo ?? '-' }}</td>
            <td>{{ row.customerCode ?? '-' }}</td>
            <td>{{ row.customerName ?? '-' }}</td>
            <td>{{ row.orderQty ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.deliveryDate) || '-' }}</td>
            <td>{{ row.priority ?? '-' }}</td>
            <td>{{ row.acceptEarlyFlag == null ? '-' : row.acceptEarlyFlag ? '是' : '否' }}</td>
            <td>{{ row.earlyToleranceDays ?? '-' }}</td>
            <td>{{ row.lateToleranceDays ?? '-' }}</td>
            <td>{{ row.delayCostRate ?? '-' }}</td>
            <td>{{ row.customerOrderNo ?? '-' }}</td>
            <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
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
          </tr>
          </tbody>
        </table>
        <p v-if="loading">正在加载客户订单行...</p>
        <p v-else-if="!hasRows">暂无客户订单行</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <SalesOrderFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                          :open="formOpen" :title="formTitle"
                          @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, getCommonEnumOptions, type LabelValue, showError, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import InventoryBalanceFormDialog from '../components/InventoryBalanceFormDialog.vue'
import {useInventoryBalances} from '../composables/useInventoryBalances'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useInventoryBalances()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选库存余额吗？')) {
    await removeRow(id)
  }
}

const inventoryTypes = ref<LabelValue<string>[]>([])

function inventoryTypeLabel(code: string) {
  return inventoryTypes.value.find(option => option.value === code)?.label || code || '-'
}

onMounted(async () => {
  await Promise.all([
    fetchRows(),
    getCommonEnumOptions('InventoryType', runtimeEnv.prefixes.basicData, false)
      .then(options => { inventoryTypes.value = options })
      .catch(error => { void showError(error instanceof Error ? error.message : '加载库存类型失败') })
  ])
})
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="inventoryBalance" embedded
                              filename="库存余额.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead>
          <tr>
            <th data-column-code="itemCode">物料编码</th>
            <th data-column-code="itemName">物料名称</th>
            <th data-column-code="planLocationCode">计划地点代码</th>
            <th data-column-code="planLocationName">计划地点名称</th>
            <th data-column-code="warehouseCode">仓库代码</th>
            <th data-column-code="warehouseName">仓库名称</th>
            <th data-column-code="orgCode">所属组织编码</th>
            <th data-column-code="orgName">所属组织名称</th>
            <th data-column-code="lotNo">批次号</th>
            <th data-column-code="shelfLifeUntil">保质期至</th>
            <th data-column-code="onHandQty">库存数量</th>
            <th data-column-code="allocatedQty">已分配量</th>
            <th data-column-code="inventoryType">库存类型</th>
            <th data-column-code="inventoryUpperLimit">库存上限</th>
            <th data-column-code="status">启停状态</th>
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
            <td>{{ row.itemCode ?? '-' }}</td>
            <td>{{ row.itemName ?? '-' }}</td>
            <td>{{ row.planLocationCode ?? '-' }}</td>
            <td>{{ row.planLocationName ?? '-' }}</td>
            <td>{{ row.warehouseCode ?? '-' }}</td>
            <td>{{ row.warehouseName ?? '-' }}</td>
            <td>{{ row.orgCode ?? '-' }}</td>
            <td>{{ row.orgName ?? '-' }}</td>
            <td>{{ row.lotNo ?? '-' }}</td>
            <td>{{ row.shelfLifeUntil ?? '-' }}</td>
            <td>{{ row.onHandQty ?? '-' }}</td>
            <td>{{ row.allocatedQty ?? '-' }}</td>
            <td>{{ inventoryTypeLabel(row.inventoryType) }}</td>
            <td>{{ row.inventoryUpperLimit ?? '-' }}</td>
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
        <p v-if="loading">正在加载库存余额...</p>
        <p v-else-if="!hasRows">暂无库存余额</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <InventoryBalanceFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                                :open="formOpen" :title="formTitle"
                                @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>






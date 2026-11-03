<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, getCommonEnumOptions, type LabelValue, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import InTransitInventoryFormDialog from '../components/InTransitInventoryFormDialog.vue'
import {useInTransitInventories} from '../composables/useInTransitInventories'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useInTransitInventories()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选在途库存吗？')) {
    await removeRow(id)
  }
}

const enums = ref<Record<string, LabelValue<string>[]>>({})

function enumLabel(type: string, code: string) {
  return enums.value[type]?.find(option => option.value === code)?.label || code || '-'
}

onMounted(async () => {
  await Promise.all([
    fetchRows(),
    ...["InTransitInventoryDocType", "InTransitInventoryReceiptStatus"].map(async type => {
      try {
        enums.value[type] = await getCommonEnumOptions(type, runtimeEnv.prefixes.basicData, false)
      } catch {
        enums.value[type] = []
      }
    })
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="inTransitInventory" embedded
                              filename="在途库存.xlsx" service-name="basic-data" @imported="fetchRows"/>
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
            <th data-column-code="docType">单据类型</th>
            <th data-column-code="docNo">单据号</th>
            <th data-column-code="receiptQty">供应数量</th>
            <th data-column-code="expectedDate">预计到期日</th>
            <th data-column-code="receiptStatus">供应状态</th>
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
            <td>{{ enumLabel('InTransitInventoryDocType', row.docType) }}</td>
            <td>{{ row.docNo ?? '-' }}</td>
            <td>{{ row.receiptQty ?? '-' }}</td>
            <td>{{ row.expectedDate ?? '-' }}</td>
            <td>{{ enumLabel('InTransitInventoryReceiptStatus', row.receiptStatus) }}</td>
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
        <p v-if="loading">正在加载在途库存...</p>
        <p v-else-if="!hasRows">暂无在途库存</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <InTransitInventoryFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                                  :open="formOpen" :title="formTitle"
                                  @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>






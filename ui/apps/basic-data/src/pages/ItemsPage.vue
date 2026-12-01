<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from 'ui'
import {runtimeEnv} from 'config/runtime'
import {onMounted} from 'vue'
import {formatDisplayTime, showNotice} from 'core'
import {SystemButton, SystemRowActions} from 'ui'
import ItemFormDialog from '../components/ItemFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import {useItems} from '../composables/useItems'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'

const props = withDefaults(defineProps<{
  embedded?: boolean
}>(), {
  embedded: false
})

const {
  loading, saving, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchItems, openCreateForm, openEditForm, submitForm, removeItem, closeForm, resetFilters
} = useItems()

async function handleSearch() {
  query.pageNum = 1;
  await fetchItems()
}

async function handleReset() {
  resetFilters();
  await fetchItems()
}

async function handleDelete(id: number, materialName: string) {
  if (await showNotice(`确认删除物料“${materialName}”吗？`)) {
    await removeItem(id)
  }
}

onMounted(fetchItems)
</script>

<template>
  <main :class="{'is-embedded': props.embedded}"
        class="material-page basic-data-page system-standard-page">
    <section class="hk-panel material-toolbar basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="item" embedded
                              filename="物料主数据.xlsx" service-name="basic-data" update-support
                              @imported="fetchItems"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="hk-panel material-results basic-data-results system-standard-results-panel">
      <div class="material-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="material-table">
          <thead>
          <tr>
            <th data-column-code="itemCode">物料代码</th>
            <th data-column-code="itemName">物料名称</th>
            <th data-column-code="itemFamilyName">产品大类</th>
            <th data-column-code="itemCategory">物料类型</th>
            <th data-column-code="drawingNo">图号</th>
            <th data-column-code="productType">产品类型</th>
            <th data-column-code="processType">工艺类型</th>
            <th data-column-code="specification">规格</th>
            <th data-column-code="model">型号</th>
            <th data-column-code="unitWeight">单件重量</th>
            <th data-column-code="material">材料</th>
            <th data-column-code="groupCount">组数</th>
            <th data-column-code="yieldRate">合格率</th>
            <th data-column-code="orderMergeFlag">订单可串</th>
            <th data-column-code="uom">计量单位编码</th>
            <th data-column-code="makeOrBuy">获取方式</th>
            <th data-column-code="mfgLeadTimeDays">制造周期（天）</th>
            <th data-column-code="purLeadTimeDays">采购周期（天）</th>
            <th data-column-code="maintainValidFrom">维护有效期起</th>
            <th data-column-code="maintainValidTo">维护有效期止</th>
            <th data-column-code="substituteFlag">替代标识</th>
            <th data-column-code="shelfLife">保质期</th>
            <th data-column-code="phantomFlag">虚拟件</th>
            <th data-column-code="packagingFlag">包装类型标识</th>
            <th data-column-code="criticalItemFlag">关键物料</th>
            <th data-column-code="expiryCostRate">过期成本率（元/件·天）</th>
            <th data-column-code="unitCost">单位生产成本（元/件）</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="material-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.itemCode }}</td>
            <td>{{ row.itemName }}</td>
            <td>{{ row.itemFamilyName }}</td>
            <td>{{ row.itemCategory }}</td>
            <td>{{ row.drawingNo ?? '-' }}</td>
            <td>{{ row.productType ?? '-' }}</td>
            <td>{{ row.processType ?? '-' }}</td>
            <td>{{ row.specification ?? '-' }}</td>
            <td>{{ row.model ?? '-' }}</td>
            <td>{{ row.unitWeight ?? '-' }}</td>
            <td>{{ row.material ?? '-' }}</td>
            <td>{{ row.groupCount ?? '-' }}</td>
            <td>{{ row.yieldRate ?? '-' }}</td>
            <td>{{ row.orderMergeFlag === 'YES' ? '是' : row.orderMergeFlag === 'NO' ? '否' : '-' }}</td>
            <td>{{ row.uom }}</td>
            <td>{{ row.makeOrBuy }}</td>
            <td>{{ row.mfgLeadTimeDays }}</td>
            <td>{{ row.purLeadTimeDays }}</td>
            <td>{{ row.maintainValidFrom ? formatDisplayTime(row.maintainValidFrom).slice(0, 10) : '-' }}</td>
            <td>{{ row.maintainValidTo ? formatDisplayTime(row.maintainValidTo).slice(0, 10) : '-' }}</td>
            <td>{{ row.substituteFlag }}</td>
            <td>{{ row.shelfLife }}</td>
            <td>{{ row.phantomFlag ? '是' : '否' }}</td>
            <td>{{ row.packagingFlag ? '是' : '否' }}</td>
            <td>{{ row.criticalItemFlag ? '是' : '否' }}</td>
            <td>{{ row.expiryCostRate ?? '-' }}</td>
            <td>{{ row.unitCost ?? '-' }}</td>
            <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.itemName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="material-empty">正在加载物料主数据...</div>
        <div v-else-if="!hasRows" class="material-empty">暂无物料主数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchItems"/>
    </section>

    <ItemFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                    :open="formOpen" :title="formTitle"
                    @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.material-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.material-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.material-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.material-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}
</style>

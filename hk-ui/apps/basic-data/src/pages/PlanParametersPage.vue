<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, showNotice, getCommonEnumOptions, type LabelValue} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import PlanParameterFormDialog from '../components/PlanParameterFormDialog.vue'
import {usePlanParameters} from '../composables/usePlanParameters'

const props = withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = usePlanParameters()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选计划参数吗？')) {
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
    ...["LotSizeRule","PlanBucketGranularity"].map(async type => {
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
  <main class="basic-data-page system-standard-page" :class="{'is-embedded': props.embedded}">
    <section class="hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :query="query" :loading="loading" :enum-service-prefix="runtimeEnv.prefixes.basicData"
                             @search="search" @reset="resetQuery">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreate">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="planParameter" embedded
                              filename="计划参数.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead>
          <tr>
            <th data-column-code="planUnitId">计划单元编号</th>
            <th data-column-code="lotSizeRule">批量规则</th>
            <th data-column-code="lotSizeBase">批量基数</th>
            <th data-column-code="lotSizeMax">最大批量</th>
            <th data-column-code="safetyStockLevel">安全库存水位</th>
            <th data-column-code="safetyCoverageDays">安全覆盖天数</th>
            <th data-column-code="frozenDays">冻结天数</th>
            <th data-column-code="slushyDays">协商期天数</th>
            <th data-column-code="planBucketGranularity">计划时间粒度</th>
            <th data-column-code="inventoryTarget">目标库存</th>
            <th data-column-code="holdingCostRate">持有成本费率</th>
            <th data-column-code="maxInventory">最大库存</th>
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
            <td>{{ row.planUnitId ?? '-' }}</td>
            <td>{{ enumLabel('LotSizeRule', row.lotSizeRule) }}</td>
            <td>{{ row.lotSizeBase ?? '-' }}</td>
            <td>{{ row.lotSizeMax ?? '-' }}</td>
            <td>{{ row.safetyStockLevel ?? '-' }}</td>
            <td>{{ row.safetyCoverageDays ?? '-' }}</td>
            <td>{{ row.frozenDays ?? '-' }}</td>
            <td>{{ row.slushyDays ?? '-' }}</td>
            <td>{{ enumLabel('PlanBucketGranularity', row.planBucketGranularity) }}</td>
            <td>{{ row.inventoryTarget ?? '-' }}</td>
            <td>{{ row.holdingCostRate ?? '-' }}</td>
            <td>{{ row.maxInventory ?? '-' }}</td>
            <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
            <td>{{ row.createBy || '-' }}</td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td>{{ row.updateBy || '-' }}</td>
            <td>{{ formatDisplayTime(row.updateTime) || '-' }}</td>
            <td>{{ row.remark || '-' }}</td>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEdit(row.id)">编辑</SystemButton>
                <SystemButton data-button-name="删除" variant="danger" @click="remove(row.id)">删除</SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <p v-if="loading">正在加载计划参数...</p>
        <p v-else-if="!hasRows">暂无计划参数</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <PlanParameterFormDialog :open="formOpen" :loading="saving || detailLoading" :title="formTitle"
                             :error-message="dialogError" :model-value="formModel"
                             @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>





<script setup lang="ts">
import {vSystemListLoading} from 'ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {formatDisplayTime, getCommonEnumOptions, type LabelValue, showError, showNotice} from 'core'
import {SystemButton, SystemRowActions} from 'ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import SupplyMethodFormDialog from '../components/SupplyMethodFormDialog.vue'
import {useSupplyMethods} from '../composables/useSupplyMethods'

const props = withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useSupplyMethods()
const enums = ref<Record<string, LabelValue<string>[]>>({})

function enumLabel(type: string, code?: string) {
  return enums.value[type]?.find(option => option.value === code)?.label || code || '-'
}

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选物料供应方法吗？')) {
    await removeRow(id)
  }
}

onMounted(async () => {
  await Promise.all([
    fetchRows(),
    ...["CommonStatus", "SupplyMethodType", "YesNoFlag"].map(async type => {
      try {
        enums.value[type] = await getCommonEnumOptions(type, runtimeEnv.prefixes.basicData, false)
      } catch (error) {
        void showError(error instanceof Error ? error.message : '加载枚举选项失败')
      }
    })
  ])
})
</script>

<template>
  <main class="basic-data-page system-standard-page" :class="{'is-embedded': props.embedded}">
    <section class="hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :loading="loading" :query="query" :enum-service-prefix="runtimeEnv.prefixes.basicData"
                             @search="search" @reset="resetQuery">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreate">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="supplyMethod" embedded
                              filename="物料供应方法.xlsx" service-name="basic-data" @imported="fetchRows"/>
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
            <th data-column-code="bomVersion">BOM版本</th>
            <th data-column-code="standardRoutingId">标准工艺路线编码</th>
            <th data-column-code="planLocationCode">计划地点编码</th>
            <th data-column-code="planLocationName">计划地点名称</th>
            <th data-column-code="methodType">方法类型</th>
            <th data-column-code="sourceCode">来源编码</th>
            <th data-column-code="lotSizeMin">批量下限</th>
            <th data-column-code="lotSizeInc">批量增量</th>
            <th data-column-code="lotSizeMax">批量上限</th>
            <th data-column-code="fixedLeadTimeDays">固定提前期（天）</th>
            <th data-column-code="yieldRate">产出率</th>
            <th data-column-code="effectiveFrom">生效日期起</th>
            <th data-column-code="effectiveTo">生效日期止</th>
            <th data-column-code="methodPriority">优先级</th>
            <th data-column-code="defaultFlag">是否默认</th>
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
            <td>{{ row.bomVersion ?? '-' }}</td>
            <td>{{ row.standardRoutingId ?? '-' }}</td>
            <td>{{ row.planLocationCode ?? '-' }}</td>
            <td>{{ row.planLocationName ?? '-' }}</td>
            <td>{{ enumLabel('SupplyMethodType', row.methodType) }}</td>
            <td>{{ row.sourceCode ?? '-' }}</td>
            <td>{{ row.lotSizeMin ?? '-' }}</td>
            <td>{{ row.lotSizeInc ?? '-' }}</td>
            <td>{{ row.lotSizeMax ?? '-' }}</td>
            <td>{{ row.fixedLeadTimeDays ?? '-' }}</td>
            <td>{{ row.yieldRate ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.effectiveFrom) || '-' }}</td>
            <td>{{ formatDisplayTime(row.effectiveTo) || '-' }}</td>
            <td>{{ row.methodPriority ?? '-' }}</td>
            <td>{{ enumLabel('YesNoFlag', row.defaultFlag) }}</td>
            <td>{{ enumLabel('CommonStatus', row.status) }}</td>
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
        <p v-if="loading">正在加载物料供应方法...</p>
        <p v-else-if="!hasRows">暂无物料供应方法</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="fetchRows"/>
    </section>
    <SupplyMethodFormDialog :open="formOpen" :loading="saving || detailLoading" :title="formTitle"
                         :model-value="formModel" :error-message="dialogError"
                         @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>



<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import DemandFormDialog from '../components/DemandFormDialog.vue'
import {useDemands} from '../composables/useDemands'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useDemands()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选其他需求吗？')) {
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="demand" embedded
                              filename="其他需求.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead>
          <tr>
            <th data-column-code="demandRowId">需求行编号</th>
            <th data-column-code="demandVersion">需求版本</th>
            <th data-column-code="demandStartDate">需求开始时间</th>
            <th data-column-code="demandEndDate">需求完成时间</th>
            <th data-column-code="demandQty">需求数量</th>
            <th data-column-code="customerRef">客户信息</th>
            <th data-column-code="priority">优先级</th>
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
            <td>{{ row.demandRowId ?? '-' }}</td>
            <td>{{ row.demandVersion ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.demandStartDate) || '-' }}</td>
            <td>{{ formatDisplayTime(row.demandEndDate) || '-' }}</td>
            <td>{{ row.demandQty ?? '-' }}</td>
            <td>{{ row.customerRef ?? '-' }}</td>
            <td>{{ row.priority ?? '-' }}</td>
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
        <p v-if="loading">正在加载其他需求...</p>
        <p v-else-if="!hasRows">暂无其他需求</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <DemandFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                      :open="formOpen" :title="formTitle"
                      @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

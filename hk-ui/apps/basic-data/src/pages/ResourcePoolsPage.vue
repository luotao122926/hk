<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, getCommonEnumOptions, type LabelValue, showError, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import ResourcePoolFormDialog from '../components/ResourcePoolFormDialog.vue'
import {useResourcePools} from '../composables/useResourcePools'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useResourcePools()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选资源池吗？')) {
    await removeRow(id)
  }
}

const typeOptions = ref<LabelValue<string>[]>([])
onMounted(async () => {
  await fetchRows()
  try {
    typeOptions.value = await getCommonEnumOptions('ResourcePoolType', runtimeEnv.prefixes.basicData, false)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '加载类型失败')
  }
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="resourcePool" embedded
                              filename="资源池.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead>
          <tr>
            <th data-column-code="poolCode">资源池编码</th>
            <th data-column-code="poolName">资源池名称</th>
            <th data-column-code="poolType">资源池类型</th>
            <th data-column-code="planLocationCode">计划地点编码</th>
            <th data-column-code="planLocationName">计划地点名称</th>
            <th data-column-code="criticalResourceFlag">是否关键资源</th>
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
            <td>{{ row.poolCode || '-' }}</td>
            <td>{{ row.poolName || '-' }}</td>
            <td>{{ typeOptions.find(option => option.value === row.poolType)?.label || row.poolType || '-' }}</td>
            <td>{{ row.planLocationCode || '-' }}</td>
            <td>{{ row.planLocationName || '-' }}</td>
            <td>{{ row.criticalResourceFlag || '-' }}</td>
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
        <p v-if="loading">正在加载资源池...</p>
        <p v-else-if="!hasRows">暂无资源池</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <ResourcePoolFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                            :open="formOpen" :title="formTitle"
                            @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

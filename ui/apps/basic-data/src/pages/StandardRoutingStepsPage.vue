<script lang="ts" setup>
import {vSystemListLoading} from 'ui'
import {onMounted} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {showNotice, showError} from 'core'
import {SystemButton} from 'ui'
import StandardRoutingStepTable from '../components/StandardRoutingStepTable.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import StandardRoutingStepFormDialog from '../components/StandardRoutingStepFormDialog.vue'
import {useStandardRoutingSteps} from '../composables/useStandardRoutingSteps'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useStandardRoutingSteps()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  try {
    if (await showNotice('确认删除所选标准工艺路径吗？')) await removeRow(id)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '删除标准工艺路径失败')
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="standardRoutingStep" embedded
                              filename="标准工艺路径.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <StandardRoutingStepTable :rows="rows" @edit="openEdit" @remove="remove"/>
        <p v-if="loading">正在加载标准工艺路径...</p>
        <p v-else-if="!hasRows">暂无标准工艺路径</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <StandardRoutingStepFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                        :open="formOpen" :title="formTitle"
                        @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

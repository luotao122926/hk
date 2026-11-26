<script lang="ts" setup>
import {vSystemListLoading} from 'ui'
import {onMounted} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {showNotice, showError} from 'core'
import {SystemButton} from 'ui'
import ItemRoutingStageTable from '../components/ItemRoutingStageTable.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import ItemRoutingStageFormDialog from '../components/ItemRoutingStageFormDialog.vue'
import {useItemRoutingStages} from '../composables/useItemRoutingStages'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useItemRoutingStages()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: string | number) {
  try {
    if (await showNotice('确认删除所选物料工艺路线吗？')) await removeRow(id)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '删除物料工艺路线失败')
  }
}

onMounted(() => { void fetchRows() })
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="basic-data-page system-standard-page">
    <section class="hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.mps" :loading="loading" :query="query"
                             @reset="resetQuery" @search="search">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreate">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="itemRoutingStage" embedded
                              filename="物料工艺路线.xlsx" service-name="mps" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <ItemRoutingStageTable :rows="rows" @edit="openEdit" @remove="remove"/>
        <p v-if="loading">正在加载物料工艺路线...</p>
        <p v-else-if="!hasRows">暂无物料工艺路线</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <ItemRoutingStageFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                        :open="formOpen" :title="formTitle"
                        @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

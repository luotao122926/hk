<script setup lang="ts">
import {onMounted} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {showNotice} from 'core'
import {SystemButton, vSystemListLoading} from 'ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import RoutingStepTable from '../components/RoutingStepTable.vue'
import RoutingStepFormDialog from '../components/RoutingStepFormDialog.vue'
import {useRoutingSteps} from '../composables/useRoutingSteps'

const props = withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const {loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery} = useRoutingSteps()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: string | number) {
  if (await showNotice('确认删除所选工艺路径步骤吗？')) {
    await removeRow(id)
  }
}

onMounted(fetchRows)
</script>

<template>
  <main class="basic-data-page system-standard-page" :class="{'is-embedded': props.embedded}">
    <section class="hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="resetQuery" @search="search">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreate">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="routingStep" embedded
                              filename="工艺路径步骤.xlsx" service-name="basic-data" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <RoutingStepTable :rows="rows" @edit="openEdit" @remove="remove"/>
        <p v-if="!loading && !hasRows">暂无工艺路径步骤</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="fetchRows"/>
    </section>
    <RoutingStepFormDialog :error-message="dialogError" :loading="saving || detailLoading" :model-value="formModel"
                           :open="formOpen" :title="formTitle" @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

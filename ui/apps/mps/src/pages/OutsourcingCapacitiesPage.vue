<script lang="ts" setup>
import {vSystemListLoading} from 'ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {getCommonEnumOptions, type LabelValue, showNotice, showError} from 'core'
import {SystemButton} from 'ui'
import OutsourcingCapacityTable from '../components/OutsourcingCapacityTable.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import OutsourcingCapacityFormDialog from '../components/OutsourcingCapacityFormDialog.vue'
import {useOutsourcingCapacities} from '../composables/useOutsourcingCapacities'

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useOutsourcingCapacities()

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: string | number) {
  try {
    if (await showNotice('确认删除所选外协产能吗？')) await removeRow(id)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '删除外协产能失败')
  }
}

const units = ref<LabelValue<string>[]>([])
const types = ref<LabelValue<string>[]>([])
onMounted(() => {
  void fetchRows()
  void getCommonEnumOptions('OutsourcingQuotaUnit', runtimeEnv.prefixes.mps, false)
    .then(options => { units.value = options })
    .catch(error => showError(error instanceof Error ? error.message : '加载单位失败'))
  void getCommonEnumOptions('OutsourcingCapacityType', runtimeEnv.prefixes.mps, false)
    .then(options => { types.value = options })
    .catch(error => showError(error instanceof Error ? error.message : '加载产能类型失败'))
})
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="outsourcingCapacity" embedded
                              filename="外协产能.xlsx" service-name="mps" update-support @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <OutsourcingCapacityTable :rows="rows" :units="units" :types="types" @edit="openEdit" @remove="remove"/>
        <p v-if="loading">正在加载外协产能...</p>
        <p v-else-if="!hasRows">暂无外协产能</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchRows"/>
    </section>
    <OutsourcingCapacityFormDialog :error-message="dialogError" :loading="saving || detailLoading" :units="units" :types="types" :model-value="formModel"
                        :open="formOpen" :title="formTitle"
                        @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

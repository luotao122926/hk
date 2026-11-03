<script setup lang="ts">
import {vSystemListLoading} from '@hk/ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from '@hk/config/runtime'
import {getCommonEnumOptions, type LabelValue, showError, showNotice} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import PoolConsumableTable from '../components/PoolConsumableTable.vue'
import PoolConsumableFormDialog from '../components/PoolConsumableFormDialog.vue'
import {usePoolConsumables} from '../composables/usePoolConsumables'

const props = withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = usePoolConsumables()
const enums = ref<Record<string, LabelValue<string>[]>>({})

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选资源池耗材消耗吗？')) {
    await removeRow(id)
  }
}

onMounted(async () => {
  await Promise.all([
    fetchRows(),
    ...["CommonStatus", "ConsumptionBaseType"].map(async type => {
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="poolConsumable" embedded
                              filename="资源池耗材消耗.xlsx" service-name="basic-data" @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <PoolConsumableTable :rows="rows" :loading="loading" :enums="enums" @edit="openEdit" @remove="remove"/>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="fetchRows"/>
    </section>
    <PoolConsumableFormDialog :open="formOpen" :loading="saving || detailLoading" :title="formTitle"
                         :model-value="formModel" :error-message="dialogError"
                         @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>


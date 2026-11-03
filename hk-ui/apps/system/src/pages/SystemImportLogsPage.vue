<script setup lang="ts">
import {vSystemListLoading} from '@hk/ui'
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemPagination from '../components/SystemPagination.vue'
import ImportLogTable from '../components/import-log/ImportLogTable.vue'
import ImportLogDetailDialog from '../components/import-log/ImportLogDetailDialog.vue'
import {useSystemImportLogs} from '../composables/useSystemImportLogs'

const service = getService('system')
const {loading, rows, total, query, selectedLog, fetchLogs, search, reset, showDetail, closeDetail} = useSystemImportLogs()
onMounted(fetchLogs)
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 导入日志`"
            description="查询数据导入记录、处理数量与错误明细。">
    <div class="system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :query="query" :loading="loading" :enum-service-prefix="runtimeEnv.prefixes.system"
                               @search="search" @reset="reset"/>
      </section>
      <section v-system-list-loading="loading" class="hk-panel system-standard-results-panel">
        <ImportLogTable :rows="rows" :loading="loading" @detail="showDetail"/>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchLogs"/>
      </section>
    </div>
    <ImportLogDetailDialog :log="selectedLog" @close="closeDetail"/>
  </AppShell>
</template>

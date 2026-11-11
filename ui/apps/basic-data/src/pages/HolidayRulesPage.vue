<script setup lang="ts">
import {vSystemListLoading} from 'ui'
import {onMounted, ref} from 'vue'
import {runtimeEnv} from 'config/runtime'
import {formatDisplayTime, getCommonEnumOptions, type LabelValue, showError, showNotice} from 'core'
import {SystemButton, SystemRowActions} from 'ui'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import HolidayRuleFormDialog from '../components/HolidayRuleFormDialog.vue'
import {useHolidayRules} from '../composables/useHolidayRules'

const props = withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const {
  loading, saving, detailLoading, dialogError, rows, total, query, formOpen, formTitle, formModel, hasRows,
  fetchRows, openCreate, openEdit, submitForm, removeRow, resetQuery
} = useHolidayRules()
const enums = ref<Record<string, LabelValue<string>[]>>({})

function enumLabel(type: string, code?: string) {
  return enums.value[type]?.find(option => option.value === code)?.label || code || '-'
}

async function search() {
  query.pageNum = 1
  await fetchRows()
}

async function remove(id?: number) {
  if (await showNotice('确认删除所选假日规则吗？')) {
    await removeRow(id)
  }
}

onMounted(async () => {
  await Promise.all([
    fetchRows(),
    ...["ExceptionCalendarRecurrenceType","CommonStatus"].map(async type => {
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
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="holidayRule" embedded
                              filename="假日规则.xlsx" service-name="basic-data" @imported="fetchRows"/>
        </template>
      </SystemDynamicQueryBar>
    </section>
    <section v-system-list-loading="loading" class="hk-panel basic-data-results system-standard-results-panel">
      <div class="basic-data-table-wrap system-table-layout-wrap">
        <table>
          <thead>
          <tr>
            <th data-column-code="ruleCode">规则编码</th>
            <th data-column-code="ruleName">规则名称</th>
            <th data-column-code="orgCode">组织编码</th>
            <th data-column-code="orgName">组织名称</th>
            <th data-column-code="recurrenceType">日期模式</th>
            <th data-column-code="specificDate">指定日期</th>
            <th data-column-code="weekDay">星期几</th>
            <th data-column-code="monthDay">每月几号</th>
            <th data-column-code="effectiveFrom">生效开始日期</th>
            <th data-column-code="effectiveTo">生效结束日期</th>
            <th data-column-code="timeRanges">放假时间段</th>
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
            <td>{{ row.ruleCode ?? '-' }}</td>
            <td>{{ row.ruleName ?? '-' }}</td>
            <td>{{ row.orgCode ?? '-' }}</td>
            <td>{{ row.orgName ?? '-' }}</td>
            <td>{{ enumLabel('ExceptionCalendarRecurrenceType', row.recurrenceType) }}</td>
            <td>{{ formatDisplayTime(row.specificDate) || '-' }}</td>
            <td>{{ row.weekDay ?? '-' }}</td>
            <td>{{ row.monthDay ?? '-' }}</td>
            <td>{{ formatDisplayTime(row.effectiveFrom) || '-' }}</td>
            <td>{{ formatDisplayTime(row.effectiveTo) || '-' }}</td>
            <td>{{ row.timeRanges ?? '-' }}</td>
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
        <p v-if="loading">正在加载假日规则...</p>
        <p v-else-if="!hasRows">暂无假日规则</p>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total" @change="fetchRows"/>
    </section>
    <HolidayRuleFormDialog :open="formOpen" :loading="saving || detailLoading" :title="formTitle"
                         :model-value="formModel" :error-message="dialogError"
                         @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemButton from '../components/SystemButton.vue'
import SystemCalculationRuleFormDialog from '../components/SystemCalculationRuleFormDialog.vue'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemCalculationRules} from '../composables/useSystemCalculationRules'

const service = getService('system')
const {
  loading, saving, validating, testing, listError, dialogError, validationMessage, testError, testResult,
  rows, total, hasRows, query, formOpen, formTitle, formModel,
  fetchRules, openCreateForm, openEditForm, submitForm, validateDraft, testDraft, removeRule, closeForm, resetFilters
} = useSystemCalculationRules()

async function handleSearch() {
  query.pageNum = 1
  await fetchRules()
}

async function handleReset() {
  resetFilters()
  await fetchRules()
}

async function handleDelete(ruleId: string | number, ruleName: string) {
  if (await showNotice(`确认删除计算规则“${ruleName}”吗？`)) await removeRule(ruleId)
}

onMounted(fetchRules)
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 计算规则`"
            description="配置输入参数和计算公式，并通过在线测试验证计算结果。">
    <div class="calculation-rule-page system-standard-page">
      <section class="hk-panel system-standard-filter-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #actions>
            <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
          </template>
          <template #moreActions>
            <SystemExcelActions
                :has-rows="rows.length > 0"
                :query="query"
                business-type="calculationRule"
                embedded
                filename="计算规则.xlsx"
                service-name="system"
                @imported="fetchRules"
            >
              <SystemButton data-button-name="重置" variant="ghost" @click="handleReset">重置</SystemButton>
            </SystemExcelActions>
          </template>
        </SystemDynamicQueryBar>
      </section>

      <section class="hk-panel system-standard-results-panel">
        <div class="calculation-rule-summary"><strong>{{ total }}</strong><span>条计算规则</span></div>
        <p v-if="listError" class="calculation-rule-error">{{ listError }}</p>
        <div class="calculation-rule-table-wrap system-table-layout-wrap">
          <table v-if="hasRows" class="calculation-rule-table system-table--managed">
            <thead>
            <tr>
              <th>规则编码</th>
              <th>规则名称</th>
              <th>公式</th>
              <th>返回类型</th>
              <th>小数位数</th>
              <th>参数数量</th>
              <th>状态</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.ruleId">
              <td>{{ row.ruleCode }}</td>
              <td>{{ row.ruleName }}</td>
              <td class="calculation-rule-expression">{{ row.expression }}</td>
              <td>{{ row.resultType }}</td>
              <td>{{ row.resultType === 'NUMBER' ? (row.decimalScale ?? 2) : '-' }}</td>
              <td>{{ row.inputDefinitions?.length ?? 0 }}</td>
              <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                        class="calculation-rule-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td class="system-table-operation-cell">
                <div class="calculation-rule-row-actions">
                  <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.ruleId || '')">编辑
                  </SystemButton>
                  <SystemButton data-button-name="删除" variant="danger"
                                @click="handleDelete(row.ruleId || '', row.ruleName)">删除
                  </SystemButton>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
          <div v-else-if="loading" class="calculation-rule-empty">正在加载计算规则...</div>
          <div v-else class="calculation-rule-empty">暂无计算规则</div>
        </div>
        <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                          @change="fetchRules"/>
      </section>
    </div>

    <SystemCalculationRuleFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                                     :open="formOpen" :test-error="testError" :test-result="testResult"
                                     :testing="testing" :title="formTitle" :validating="validating"
                                     :validation-message="validationMessage" @close="closeForm" @submit="submitForm"
                                     @test="testDraft" @validate="validateDraft"/>
  </AppShell>
</template>

<style scoped>
.calculation-rule-page {
  display: grid;
  gap: 12px;
}

.calculation-rule-summary {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 14px;
  color: #64748b;
}

.calculation-rule-summary strong {
  color: #16324a;
  font-size: 22px;
}

.calculation-rule-error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #ffd4db;
  border-radius: 8px;
  background: #fff6f7;
  color: #c0364e;
}

.calculation-rule-table-wrap {
  flex: 1 1 auto;
  min-height: 0;
  overflow: auto;
}

.calculation-rule-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.calculation-rule-table th, .calculation-rule-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
}

.calculation-rule-table th {
  background: #f8fafc;
  color: #475569;
  font-size: 13px;
}

.calculation-rule-expression {
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  color: #176989;
}

.calculation-rule-status {
  display: inline-flex;
  border-radius: 999px;
  padding: 4px 9px;
  font-size: 12px;
  font-weight: 700;
}

.calculation-rule-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.calculation-rule-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.calculation-rule-row-actions {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.calculation-rule-empty {
  display: grid;
  min-height: 260px;
  place-items: center;
  color: #94a3b8;
}
</style>


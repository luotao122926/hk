<script lang="ts" setup>
import {onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import SystemCalculationRuleFormDialog from '../components/SystemCalculationRuleFormDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemSelectField from '../components/SystemSelectField.vue'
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
    <div class="calculation-rule-page">
      <section class="hk-panel">
        <div class="calculation-rule-toolbar">
          <label class="calculation-rule-field">
            <span>规则编码</span>
            <input v-model.trim="query.ruleCode" placeholder="请输入规则编码" @keyup.enter="handleSearch"/>
          </label>
          <label class="calculation-rule-field">
            <span>规则名称</span>
            <input v-model.trim="query.ruleName" placeholder="请输入规则名称" @keyup.enter="handleSearch"/>
          </label>
          <label class="calculation-rule-field">
            <span>返回类型</span>
            <SystemSelectField v-model="query.resultType"
                               :options="[{value:'',label:'全部'},{value:'NUMBER',label:'数字'},{value:'STRING',label:'字符串'},{value:'BOOLEAN',label:'布尔值'}]"/>
          </label>
          <label class="calculation-rule-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]"/>
          </label>
          <div class="calculation-rule-actions">
            <button :disabled="loading" class="calculation-rule-btn" data-button-name="查询" @click="handleSearch">
              {{ loading ? '查询中...' : '查询' }}
            </button>
            <button class="calculation-rule-btn calculation-rule-btn--create" data-button-name="新增"
                    @click="openCreateForm">新增
            </button>
            <SystemMoreActions>
              <button data-button-name="重置" type="button" @click="handleReset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="calculation-rule-summary"><strong>{{ total }}</strong><span>条计算规则</span></div>
        <p v-if="listError" class="calculation-rule-error">{{ listError }}</p>
        <div class="calculation-rule-table-wrap">
          <table v-if="hasRows" class="calculation-rule-table">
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
                  <button data-button-name="编辑" @click="openEditForm(row.ruleId || '')">编辑</button>
                  <button class="is-danger" data-button-name="删除"
                          @click="handleDelete(row.ruleId || '', row.ruleName)">删除
                  </button>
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
  gap: 20px;
}

.calculation-rule-toolbar {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 14px;
}

.calculation-rule-field {
  display: grid;
  flex: 0 1 180px;
  gap: 7px;
}

.calculation-rule-field span {
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.calculation-rule-field input {
  width: 100%;
  min-height: 42px;
  box-sizing: border-box;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  padding: 9px 13px;
  color: #16324a;
  outline: none;
}

.calculation-rule-field input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.calculation-rule-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.calculation-rule-btn {
  min-height: 42px;
  border: 1px solid #0099cc;
  border-radius: 10px;
  padding: 0 16px;
  background: #0099cc;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}

.calculation-rule-btn--create {
  border-color: #168052;
  background: #168052;
}

.calculation-rule-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.calculation-rule-summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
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
  gap: 10px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.calculation-rule-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #027ca8;
  font-weight: 700;
  cursor: pointer;
}

.calculation-rule-row-actions button.is-danger {
  color: #d63d54;
}

.calculation-rule-empty {
  display: grid;
  min-height: 260px;
  place-items: center;
  color: #94a3b8;
}
</style>

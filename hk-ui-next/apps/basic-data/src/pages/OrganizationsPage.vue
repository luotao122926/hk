<script lang="ts" setup>
import {computed, onMounted} from 'vue'
import {formatDisplayTime, showNotice} from '@hk/core'
import OrganizationFormDialog from '../components/OrganizationFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import BasicDataStatusSelect from '../components/BasicDataStatusSelect.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import {useOrganizations} from '../composables/useOrganizations'

const {
  loading, saving, listError, dialogError, rows, options, total, query, hasRows, formOpen, formTitle, formModel,
  fetchOrganizations, fetchOrganizationOptions, openCreateForm, openEditForm, submitForm, removeOrganization,
  closeForm, resetFilters
} = useOrganizations()

const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

const organizationNames = computed(() => new Map(options.value.map(option => [option.id, option.orgName])))

function getParentName(parentId: number) {
  return parentId === 0 ? '根组织' : organizationNames.value.get(parentId) || `组织 ${parentId}`
}

async function handleSearch() {
  query.pageNum = 1;
  await fetchOrganizations()
}

async function handleReset() {
  resetFilters();
  await fetchOrganizations()
}

async function handleDelete(id: number, orgName: string) {
  if (await showNotice(`确认删除组织“${orgName}”吗？`)) await removeOrganization(id)
}

onMounted(() => Promise.all([fetchOrganizations(), fetchOrganizationOptions()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="organization-page basic-data-page">
    <header v-if="!props.embedded" class="organization-page__header">
      <div><span>BASIC DATA</span>
        <h1>组织管理</h1>
        <p>维护组织层级与基础资料</p></div>
      <button class="organization-command organization-command--primary" type="button" @click="openCreateForm()">
        新增组织
      </button>
    </header>

    <section class="organization-filter-band hk-panel basic-data-toolbar">
      <label class="basic-data-field"><span>组织代码</span><input v-model.trim="query.orgCode" placeholder="请输入组织代码"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>组织名称</span><input v-model.trim="query.orgName" placeholder="请输入组织名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="basic-data-field"><span>状态</span><BasicDataStatusSelect v-model="query.status"/></label>
      <div class="organization-filter-band__actions basic-data-actions">
        <button :disabled="loading" class="organization-command organization-command--primary basic-data-command basic-data-command--primary"
                data-button-name="查询" type="button"
                @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="organization-command organization-command--primary basic-data-command basic-data-command--primary"
                data-button-name="新增" type="button" @click="openCreateForm()">新增</button>
        <SystemMoreActions><button data-button-name="重置" type="button" @click="handleReset">重置</button></SystemMoreActions>
      </div>
    </section>

    <section class="organization-results hk-panel basic-data-results">
      <div class="organization-results__summary"><strong>{{ total }}</strong><span>条组织记录</span></div>
      <p v-if="listError" class="organization-results__error">{{ listError }}</p>
      <div class="organization-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="organization-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>组织代码</th>
            <th>组织名称</th>
            <th>上级组织</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="organization-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.orgCode }}</td>
            <td>{{ row.orgName }}</td>
            <td>{{ getParentName(row.parentId) }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="organization-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="organization-row-actions basic-data-row-actions">
                <button type="button" @click="openCreateForm(row.id || 0)">新增子组织</button>
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button" @click="handleDelete(row.id || 0, row.orgName)">删除</button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="organization-empty">正在加载组织数据...</div>
        <div v-else class="organization-empty">暂无组织数据</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize"
                           :total="total" @change="fetchOrganizations"/>
    </section>

    <OrganizationFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                            :open="formOpen" :options="options" :title="formTitle"
                            @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.organization-page {
  min-height: 100vh;
  padding: 24px 30px;
  background: #f1f5f9;
  color: #0f172a;
}

.organization-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.organization-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.organization-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.organization-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.organization-filter-band, .organization-results {
  max-width: 1440px;
  margin: 0 auto;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.organization-filter-band {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 12px;
  padding: 18px;
  border-radius: 8px 8px 0 0;
}

.organization-filter-band label {
  flex: 0 1 190px;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.organization-filter-band input, .organization-filter-band select {
  width: 100%;
  height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 11px;
  background: #fff;
  color: #0f172a;
  outline: none;
}

.organization-filter-band input:focus, .organization-filter-band select:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .1);
}

.organization-filter-band__actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.organization-command {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 15px;
  font-weight: 700;
  cursor: pointer;
}

.organization-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.organization-command--ghost {
  background: #fff;
  color: #334155;
}

.organization-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.organization-results {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
}

.organization-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.organization-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.organization-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.organization-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
}

.organization-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.organization-table th, .organization-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.organization-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.organization-table__operation {
  width: 210px;
}

.organization-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.organization-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.organization-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.organization-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.organization-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.organization-row-actions button.is-danger {
  color: #dc2626;
}

.organization-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@media (max-width: 720px) {
  .organization-page {
    padding: 18px 12px;
  }

  .organization-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .organization-filter-band label {
    flex: 1 1 100%;
  }

  .organization-filter-band__actions {
    width: 100%;
    justify-content: flex-end;
  }

  .organization-results {
    min-height: 440px;
  }

  .organization-table {
    min-width: 900px;
  }
}
</style>

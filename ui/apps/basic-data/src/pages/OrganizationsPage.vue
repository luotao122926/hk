<script lang="ts" setup>
import SystemAuditTableColumns from '../../../system/src/components/SystemAuditTableColumns.vue'
import {vSystemListLoading} from 'ui'
import {runtimeEnv} from 'config/runtime'
import {onMounted, ref} from 'vue'
import {showNotice, showError, getCommonEnumOptions, type LabelValue} from 'core'
import {SystemButton, SystemRowActions} from 'ui'
import OrganizationFormDialog from '../components/OrganizationFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {useOrganizations} from '../composables/useOrganizations'

const {
  loading, saving, listError, dialogError, rows, options, total, query, hasRows, formOpen, formTitle, formModel,
  fetchOrganizations, fetchOrganizationOptions, openCreateForm, openEditForm, submitForm, removeOrganization,
  closeForm, resetFilters
} = useOrganizations()

const typeOptions = ref<LabelValue<string>[]>([])
onMounted(async () => {
  try {
    typeOptions.value = await getCommonEnumOptions('OrganizationType', runtimeEnv.prefixes.basicData)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '加载组织类型失败')
  }
})
const props = withDefaults(defineProps<{ embedded?: boolean }>(), {embedded: false})

async function handleSearch() {
  query.pageNum = 1;
  await fetchOrganizations()
}

async function handleReset() {
  resetFilters();
  await fetchOrganizations()
}

async function handleDelete(id: number, orgName: string) {
  if (await showNotice(`确认删除组织“${orgName}”吗？`)) {
    await removeOrganization(id)
  }
}

onMounted(() => Promise.all([fetchOrganizations(), fetchOrganizationOptions()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}" class="organization-page basic-data-page system-standard-page">
    <header v-if="!props.embedded" class="organization-page__header">
      <div><span>BASIC DATA</span>
        <h1>生产组织</h1>
        <p>维护组织层级与基础资料</p></div>
      <SystemButton variant="primary" @click="openCreateForm()">新增</SystemButton>
    </header>

    <section class="organization-filter-band hk-panel basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm()">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="organization" embedded
                              filename="组织.xlsx" service-name="basic-data" update-support
                              @imported="fetchOrganizations"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="organization-results hk-panel basic-data-results system-standard-results-panel">
      <div class="organization-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="organization-table">
          <thead>
          <tr>
            <th data-column-code="orgCode">组织代码</th>
            <th data-column-code="orgName">组织名称</th>
            <th data-column-code="orgType">组织类型</th>
            <th data-column-code="parentOrgCode">上级组织</th>
            <th data-column-code="orgLevel">层级</th>
            <th data-column-code="status">状态</th>
            <SystemAuditTableColumns mode="header"/>
            <th class="organization-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.orgCode }}</td>
            <td>{{ row.orgName }}</td>
            <td>{{ typeOptions.find(option => option.value === row.orgType)?.label || row.orgType || '-' }}</td>
            <td>{{ row.parentOrgCode ? (row.parent?.orgName || row.parentOrgCode) : '根组织' }}</td>
            <td>{{ row.orgLevel }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="organization-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <SystemAuditTableColumns :row="row" mode="cells"/>
            <td class="system-table-operation-cell">
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.orgName)">删除
                </SystemButton>
                <SystemMoreActions>
                  <SystemButton data-button-name="新增" variant="secondary"
                                @click="openCreateForm(row.orgCode)">新增子组织
                  </SystemButton>
                </SystemMoreActions>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="!loading && !hasRows" class="organization-empty">暂无组织数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize"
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


.organization-results {
  position: relative;
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border-top: 0;
  border-radius: 0 0 8px 8px;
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

}
</style>

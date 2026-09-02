<script lang="ts" setup>
import {computed, onMounted} from 'vue'
import {RouterLink, useRoute} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemRoleUsers} from '../composables/useSystemRoleUsers'

const route = useRoute()
const service = getService('system')
const roleId = computed(() => String(route.params.roleId || ''))
const {
  loading,
  syncing,
  errorMessage,
  role,
  allocatedRows,
  candidateRows,
  allocatedTotal,
  candidateTotal,
  allocatedQuery,
  candidateQuery,
  selectedAllocatedIds,
  selectedCandidateIds,
  hasAllocatedRows,
  hasCandidateRows,
  fetchAll,
  fetchAllocatedUsers,
  fetchCandidateUsers,
  removeUser,
  removeSelectedUsers,
  assignSelectedUsers,
  resetAllocatedFilters,
  resetCandidateFilters
} = useSystemRoleUsers(roleId.value)

async function handleAllocatedSearch() {
  allocatedQuery.pageNum = 1
  await fetchAllocatedUsers()
}

async function handleCandidateSearch() {
  candidateQuery.pageNum = 1
  await fetchCandidateUsers()
}

async function handleAllocatedReset() {
  resetAllocatedFilters()
  await fetchAllocatedUsers()
}

async function handleCandidateReset() {
  resetCandidateFilters()
  await fetchCandidateUsers()
}

async function handleRemoveUser(userId: string | number) {
  const confirmed = await showNotice(`确认移除角色用户 ${userId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeUser(userId)
  } catch (error) {
    console.error(error)
  }
}

async function handleRemoveSelected() {
  if (!selectedAllocatedIds.value.length) {
    return
  }
  const confirmed = await showNotice(`确认移除选中的 ${selectedAllocatedIds.value.length} 个用户吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeSelectedUsers()
  } catch (error) {
    console.error(error)
  }
}

async function handleAssignSelected() {
  if (!selectedCandidateIds.value.length) {
    return
  }
  try {
    await assignSelectedUsers()
  } catch (error) {
    console.error(error)
  }
}

function toggleSelected(
    list: typeof selectedAllocatedIds | typeof selectedCandidateIds,
    userId: string | number,
    checked: boolean
) {
  const next = new Set(list.value)
  if (checked) {
    next.add(userId)
  } else {
    next.delete(userId)
  }
  list.value = Array.from(next)
}

function toggleAll(
    list: typeof selectedAllocatedIds | typeof selectedCandidateIds,
    rows: Array<{ userId: string | number }>,
    checked: boolean
) {
  list.value = checked ? rows.map((item) => item.userId) : []
}

onMounted(fetchAll)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 角色分配用户`"
      description="继续沿着 system 服务迁移角色授权链路，这一页负责查看已分配用户，并批量添加或移除用户。"
  >
    <div class="role-users-page">
      <section class="hk-panel role-summary">
        <div>
          <p class="hk-eyebrow">当前角色</p>
          <h2 class="hk-card-title">{{ role?.roleName || `角色 ${roleId}` }}</h2>
          <p class="hk-card-desc">权限字符：{{ role?.roleKey || '-' }}</p>
        </div>
        <div class="role-summary-links">
          <SystemMoreActions>
            <RouterLink class="role-btn role-btn--plain" data-button-access-ignore="true" to="/roles">返回角色列表
            </RouterLink>
          </SystemMoreActions>
        </div>
      </section>

      <p v-if="errorMessage" class="role-error">{{ errorMessage }}</p>

      <section class="hk-panel">
        <div class="table-head">
          <div>
            <p class="hk-eyebrow">已分配</p>
            <h3>已分配用户</h3>
            <p class="hk-card-desc">当前共 {{ allocatedTotal }} 位用户持有该角色。</p>
          </div>
          <button :disabled="syncing || !selectedAllocatedIds.length" class="role-btn" data-button-name="批量移除"
                  @click="handleRemoveSelected">
            {{ syncing ? '处理中...' : `批量移除 (${selectedAllocatedIds.length})` }}
          </button>
        </div>

        <div class="filters">
          <label class="filters-field">
            <span>用户名称</span>
            <input v-model="allocatedQuery.userName" placeholder="按用户名称筛选" type="text"
                   @keyup.enter="handleAllocatedSearch"/>
          </label>
          <label class="filters-field">
            <span>手机号码</span>
            <input v-model="allocatedQuery.phonenumber" placeholder="按手机号码筛选" type="text"
                   @keyup.enter="handleAllocatedSearch"/>
          </label>
          <div class="filters-actions">
            <button :disabled="loading" class="role-btn" data-button-name="查询" @click="handleAllocatedSearch">查询
            </button>
            <SystemMoreActions>
              <button class="role-btn role-btn--plain" data-button-name="重置" @click="handleAllocatedReset">重置
              </button>
            </SystemMoreActions>
          </div>
        </div>

        <div v-if="hasAllocatedRows" class="table-wrap">
          <table class="role-table">
            <thead>
            <tr>
              <th>
                <input
                    :checked="selectedAllocatedIds.length === allocatedRows.length && allocatedRows.length > 0"
                    type="checkbox"
                    @change="toggleAll(selectedAllocatedIds, allocatedRows, ($event.target as HTMLInputElement).checked)"
                />
              </th>
              <th>用户编号</th>
              <th>用户名称</th>
              <th>昵称</th>
              <th>部门</th>
              <th>手机号码</th>
              <th>状态</th>
              <SystemAuditTableColumns :fields="['createTime']" mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in allocatedRows" :key="row.userId">
              <td>
                <input
                    :checked="selectedAllocatedIds.includes(row.userId)"
                    type="checkbox"
                    @change="toggleSelected(selectedAllocatedIds, row.userId, ($event.target as HTMLInputElement).checked)"
                />
              </td>
              <td>{{ row.userId }}</td>
              <td>{{ row.userName }}</td>
              <td>{{ row.nickName || '-' }}</td>
              <td>{{ row.deptName || '-' }}</td>
              <td>{{ row.phonenumber || '-' }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="role-status">
                    {{ row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :fields="['createTime']" :row="row" mode="cells"/>
              <td>
                <button class="role-link role-link--danger" data-button-name="移除"
                        @click="handleRemoveUser(row.userId)">移除
                </button>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="role-empty">暂无已分配用户</div>
        <SystemPagination
            v-model:page-num="allocatedQuery.pageNum"
            v-model:page-size="allocatedQuery.pageSize"
            :total="allocatedTotal"
            @change="fetchAllocatedUsers"
        />
      </section>

      <section class="hk-panel">
        <div class="table-head">
          <div>
            <p class="hk-eyebrow">待分配</p>
            <h3>待分配用户</h3>
            <p class="hk-card-desc">当前共 {{ candidateTotal }} 位用户可加入该角色。</p>
          </div>
          <button :disabled="syncing || !selectedCandidateIds.length" class="role-btn role-btn--create"
                  data-button-name="批量分配"
                  @click="handleAssignSelected">
            {{ syncing ? '处理中...' : `批量分配 (${selectedCandidateIds.length})` }}
          </button>
        </div>

        <div class="filters">
          <label class="filters-field">
            <span>用户名称</span>
            <input v-model="candidateQuery.userName" placeholder="按用户名称筛选" type="text"
                   @keyup.enter="handleCandidateSearch"/>
          </label>
          <label class="filters-field">
            <span>手机号码</span>
            <input v-model="candidateQuery.phonenumber" placeholder="按手机号码筛选" type="text"
                   @keyup.enter="handleCandidateSearch"/>
          </label>
          <div class="filters-actions">
            <button :disabled="loading" class="role-btn" data-button-name="查询" @click="handleCandidateSearch">查询
            </button>
            <SystemMoreActions>
              <button class="role-btn role-btn--plain" data-button-name="重置" @click="handleCandidateReset">重置
              </button>
            </SystemMoreActions>
          </div>
        </div>

        <div v-if="hasCandidateRows" class="table-wrap">
          <table class="role-table">
            <thead>
            <tr>
              <th>
                <input
                    :checked="selectedCandidateIds.length === candidateRows.length && candidateRows.length > 0"
                    type="checkbox"
                    @change="toggleAll(selectedCandidateIds, candidateRows, ($event.target as HTMLInputElement).checked)"
                />
              </th>
              <th>用户编号</th>
              <th>用户名称</th>
              <th>昵称</th>
              <th>部门</th>
              <th>手机号码</th>
              <th>状态</th>
              <SystemAuditTableColumns :fields="['createTime']" mode="header"/>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in candidateRows" :key="row.userId">
              <td>
                <input
                    :checked="selectedCandidateIds.includes(row.userId)"
                    type="checkbox"
                    @change="toggleSelected(selectedCandidateIds, row.userId, ($event.target as HTMLInputElement).checked)"
                />
              </td>
              <td>{{ row.userId }}</td>
              <td>{{ row.userName }}</td>
              <td>{{ row.nickName || '-' }}</td>
              <td>{{ row.deptName || '-' }}</td>
              <td>{{ row.phonenumber || '-' }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="role-status">
                    {{ row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <SystemAuditTableColumns :fields="['createTime']" :row="row" mode="cells"/>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="role-empty">暂无可分配用户</div>
        <SystemPagination
            v-model:page-num="candidateQuery.pageNum"
            v-model:page-size="candidateQuery.pageSize"
            :total="candidateTotal"
            @change="fetchCandidateUsers"
        />
      </section>
    </div>
  </AppShell>
</template>

<style scoped>
.role-users-page {
  display: grid;
  gap: 20px;
}

.role-summary, .table-head, .filters, .filters-actions, .role-summary-links {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
}

.filters {
  margin: 20px 0 16px;
}

.filters-field {
  display: grid;
  gap: 8px;
  min-width: 220px;
  flex: 1;
}

.filters-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.filters-field input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
}

.role-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 14px;
  background: #16a34a;
  color: white;
  font-weight: 700;
  cursor: pointer;
  text-decoration: none;
}

.role-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.role-btn--soft {
  background: #0f766e;
}

.role-btn--create {
  background: #2563eb;
}

.role-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.role-error {
  margin: 0;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.table-wrap {
  overflow: visible;
}

.role-table {
  width: 100%;
  border-collapse: collapse;
}

.role-table th, .role-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.role-table th {
  color: #475569;
  font-weight: 700;
}

.role-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.role-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.role-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.role-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.role-link--danger {
  color: #dc2626;
}

.role-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>


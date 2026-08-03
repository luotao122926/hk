<script lang="ts" setup>
import {onMounted} from 'vue'
import {RouterLink} from 'vue-router'
import {AppShell} from '@hk/ui'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemRoleDataScopeDialog from '../components/SystemRoleDataScopeDialog.vue'
import SystemRoleFormDialog from '../components/SystemRoleFormDialog.vue'
import {useSystemRoles} from '../composables/useSystemRoles'

const service = getService('system')
const {
  loading,
  saving,
  dataScopeSaving,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  formOpen,
  dataScopeOpen,
  formTitle,
  formModel,
  dataScopeModel,
  resourceOptions,
  deptOptions,
  fetchRoles,
  toggleStatus,
  openCreateForm,
  openEditForm,
  openDataScope,
  submitForm,
  submitDataScope,
  removeRole,
  closeForm,
  closeDataScope,
  resetFilters
} = useSystemRoles()

async function handleSearch() {
  query.pageNum = 1
  await fetchRoles()
}

async function handleReset() {
  resetFilters()
  await fetchRoles()
}

async function handleToggleStatus(roleId: string | number) {
  const row = rows.value.find((item) => item.roleId === roleId)
  if (!row) {
    return
  }
  try {
    await toggleStatus(row)
  } catch (error) {
    console.error(error)
  }
}

async function handleDelete(roleId: string | number) {
  const confirmed = await showNotice(`确认删除角色 ${roleId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeRole(roleId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchRoles)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 角色管理`"
      description="角色管理已经迁入新的 system 子应用，这一版已经接上角色表单、菜单权限、数据权限，并补上了分配用户入口。"
  >
    <div class="roles-page">
      <section class="hk-panel">
        <div class="roles-toolbar">
          <label class="roles-field">
            <span>角色名称</span>
            <input v-model="query.roleName" placeholder="请输入角色名称" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="roles-field">
            <span>权限字符</span>
            <input v-model="query.roleKey" placeholder="请输入权限字符" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="roles-field">
            <span>状态</span>
            <select v-model="query.status">
              <option value="">全部</option>
              <option value="0">启用</option>
              <option value="1">停用</option>
            </select>
          </label>
          <div class="roles-actions">
            <button :disabled="loading" class="roles-btn" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="roles-btn roles-btn--create" @click="openCreateForm">新增角色</button>
            <SystemMoreActions>
              <button class="roles-btn roles-btn--soft" @click="handleReset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="roles-summary">
          <div>
            <p class="hk-eyebrow">角色总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
          <p class="hk-card-desc">
            这一页现在已经覆盖角色主流程，并把“分配用户”独立迁到了专门页面，便于继续扩展权限管理体验。</p>
        </div>

        <p v-if="errorMessage" class="roles-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="roles-table-wrap">
          <table class="roles-table">
            <thead>
            <tr>
              <th>角色编号</th>
              <th>角色名称</th>
              <th>权限字符</th>
              <th>显示顺序</th>
              <th>状态</th>
              <th>创建时间</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.roleId">
              <td>{{ row.roleId }}</td>
              <td>{{ row.roleName }}</td>
              <td>{{ row.roleKey }}</td>
              <td>{{ row.roleSort ?? 0 }}</td>
              <td>
                  <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="roles-status">
                    {{ row.status === '0' ? '启用' : '停用' }}
                  </span>
              </td>
              <td>{{ row.createTime || '-' }}</td>
              <td>
                <div class="roles-row-actions">
                  <button class="roles-link" @click="handleToggleStatus(row.roleId || '')">
                    {{ row.status === '0' ? '停用' : '启用' }}
                  </button>
                  <button class="roles-link" @click="openEditForm(row.roleId || '')">编辑</button>
                  <button class="roles-link roles-link--danger" @click="handleDelete(row.roleId || '')">删除</button>
                  <SystemMoreActions>
                    <button class="roles-link" @click="openDataScope(row.roleId || '')">数据权限</button>
                    <RouterLink :to="`/roles/${row.roleId}/users`" class="roles-link">分配用户</RouterLink>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="roles-empty">暂无角色数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchRoles"
        />
      </section>
    </div>

    <SystemRoleFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :resource-options="resourceOptions"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />

    <SystemRoleDataScopeDialog
        :dept-options="deptOptions"
        :loading="dataScopeSaving"
        :model-value="dataScopeModel"
        :open="dataScopeOpen"
        @close="closeDataScope"
        @submit="submitDataScope"
    />
  </AppShell>
</template>

<style scoped>
.roles-page {
  display: grid;
  gap: 20px;
}

.roles-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.roles-field {
  display: grid;
  gap: 8px;
}

.roles-field span {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.roles-field input, .roles-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.roles-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.roles-btn {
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

.roles-btn--soft {
  background: #0f766e;
}

.roles-btn--create {
  background: #2563eb;
}

.roles-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.roles-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.roles-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.roles-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.roles-table-wrap {
  overflow: visible;
}

.roles-table {
  width: 100%;
  border-collapse: collapse;
}

.roles-table th, .roles-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.roles-table th {
  color: #475569;
  font-weight: 700;
}

.roles-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.roles-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.roles-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.roles-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.roles-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
  text-decoration: none;
}

.roles-link--danger {
  color: #dc2626;
}

.roles-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>

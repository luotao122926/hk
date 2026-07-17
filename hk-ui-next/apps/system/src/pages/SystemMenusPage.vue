<script setup lang="ts">
import { onMounted } from 'vue'
import { AppShell } from '@hk/ui'
import { getService, runtimeEnv } from '@hk/config'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemMenuFormDialog from '../components/SystemMenuFormDialog.vue'
import SystemPagination from '../components/SystemPagination.vue'
import { useSystemMenus } from '../composables/useSystemMenus'

const service = getService('system')
const {
  loading,
  saving,
  sortSaving,
  errorMessage,
  query,
  total,
  viewRows,
  hasRows,
  formOpen,
  formTitle,
  formModel,
  parentOptions,
  fetchMenus,
  openCreateForm,
  openEditForm,
  submitForm,
  submitSort,
  removeMenu,
  closeForm,
  resetFilters
} = useSystemMenus()

function menuTypeLabel(type?: string) {
  if (type === 'M') return '目录'
  if (type === 'C') return '菜单'
  if (type === 'F') return '按钮'
  return '-'
}

async function handleSearch() {
  query.pageNum = 1
  await fetchMenus()
}

async function handleReset() {
  resetFilters()
  await fetchMenus()
}

async function handleDelete(menuId: string | number) {
  const confirmed = window.confirm(`确认删除菜单 ${menuId} 吗？`)
  if (!confirmed) {
    return
  }
  try {
    await removeMenu(menuId)
  } catch (error) {
    console.error(error)
  }
}

async function handleSaveSort() {
  try {
    await submitSort()
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchMenus)
</script>

<template>
  <AppShell
    :title="`${service.title} / 菜单管理`"
    description="菜单管理已经迁移到新的 system 子应用，当前支持树形列表、增删改以及排序保存。"
    :accent="service.accent"
    :env-label="runtimeEnv.appEnv"
  >
    <div class="menu-page">
      <section class="hk-panel">
        <div class="menu-toolbar">
          <label class="menu-field">
            <span>菜单名称</span>
            <input v-model="query.menuName" type="text" placeholder="请输入菜单名称" @keyup.enter="handleSearch" />
          </label>
          <label class="menu-field">
            <span>状态</span>
            <select v-model="query.status">
              <option value="">全部</option>
              <option value="0">启用</option>
              <option value="1">停用</option>
            </select>
          </label>
          <div class="menu-actions">
            <button class="menu-btn" :disabled="loading" @click="handleSearch">{{ loading ? '查询中...' : '查询' }}</button>
            <button class="menu-btn menu-btn--soft" @click="openCreateForm()">新增菜单</button>
            <SystemMoreActions>
              <button class="menu-btn menu-btn--plain" @click="handleReset">重置</button>
              <button class="menu-btn menu-btn--create" :disabled="sortSaving" @click="handleSaveSort">
                {{ sortSaving ? '保存中...' : '保存排序' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="menu-summary">
          <div>
            <p class="hk-eyebrow">菜单树</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
          <p class="hk-card-desc">这一页先把旧系统菜单主能力迁入，后面可以继续增强图标选择、路由校验和更细的交互反馈。</p>
        </div>

        <p v-if="errorMessage" class="menu-error">{{ errorMessage }}</p>

        <div v-if="hasRows" class="menu-table-wrap">
          <table class="menu-table">
            <thead>
              <tr>
                <th>菜单名称</th>
                <th>类型</th>
                <th>排序</th>
                <th>路由地址</th>
                <th>组件路径</th>
                <th>权限字符</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in viewRows" :key="item.row.menuId">
                <td>
                  <div class="menu-name" :style="{ paddingLeft: `${item.depth * 18}px` }">
                    <span>{{ item.row.menuName }}</span>
                  </div>
                </td>
                <td>{{ menuTypeLabel(item.row.menuType) }}</td>
                <td>
                  <input v-model.number="item.row.orderNum" class="menu-order" type="number" min="0" />
                </td>
                <td>{{ item.row.path || '-' }}</td>
                <td>{{ item.row.component || '-' }}</td>
                <td>{{ item.row.perms || '-' }}</td>
                <td>
                  <span class="menu-status" :class="item.row.status === '0' ? 'is-active' : 'is-inactive'">
                    {{ item.row.status === '0' ? '启用' : '停用' }}
                  </span>
                </td>
                <td>
                  <div class="menu-row-actions">
                    <button class="menu-link" @click="openCreateForm(item.row)">新增下级</button>
                    <button class="menu-link" @click="openEditForm(item.row.menuId || '')">编辑</button>
                    <button class="menu-link menu-link--danger" @click="handleDelete(item.row.menuId || '')">删除</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading" class="menu-empty">暂无菜单数据</div>
        <SystemPagination
          v-model:page-num="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
        />
      </section>
    </div>

    <SystemMenuFormDialog
      :open="formOpen"
      :loading="saving"
      :title="formTitle"
      :model-value="formModel"
      :parent-options="parentOptions"
      @close="closeForm"
      @submit="submitForm"
    />
  </AppShell>
</template>

<style scoped>
.menu-page { display: grid; gap: 20px; }
.menu-toolbar { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 16px; }
.menu-field { display: grid; gap: 8px; }
.menu-field span { font-size: 13px; font-weight: 700; color: #334155; }
.menu-field input, .menu-field select { width: 100%; border: 1px solid rgba(148, 163, 184, 0.35); border-radius: 14px; padding: 12px 14px; font-size: 14px; background: white; }
.menu-actions { display: flex; align-items: end; gap: 12px; flex-wrap: wrap; }
.menu-btn { display: inline-flex; align-items: center; justify-content: center; min-height: 44px; padding: 0 16px; border: none; border-radius: 14px; background: #16a34a; color: white; font-weight: 700; cursor: pointer; text-decoration: none; }
.menu-btn--plain { background: #e2e8f0; color: #0f172a; }
.menu-btn--soft { background: #0f766e; }
.menu-btn--create { background: #2563eb; }
.menu-summary { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; margin-bottom: 16px; }
.menu-error { margin: 0 0 16px; border-radius: 14px; background: #fef2f2; color: #b91c1c; padding: 12px 14px; }
.menu-table-wrap { overflow: visible; }
.menu-table { width: 100%; border-collapse: collapse; }
.menu-table th, .menu-table td { padding: 14px 12px; border-bottom: 1px solid rgba(148, 163, 184, 0.2); text-align: left; font-size: 14px; vertical-align: middle; }
.menu-table th { color: #475569; font-weight: 700; }
.menu-name { display: flex; align-items: center; min-height: 32px; }
.menu-order { width: 92px; border: 1px solid rgba(148, 163, 184, 0.35); border-radius: 10px; padding: 8px 10px; font-size: 14px; }
.menu-status { display: inline-flex; align-items: center; border-radius: 999px; padding: 6px 10px; font-size: 12px; font-weight: 700; }
.menu-status.is-active { background: #dcfce7; color: #166534; }
.menu-status.is-inactive { background: #fee2e2; color: #991b1b; }
.menu-row-actions { display: flex; gap: 8px; flex-wrap: nowrap; }
.menu-link { border: none; background: transparent; color: #0f766e; font-weight: 700; cursor: pointer; padding: 0; }
.menu-link--danger { color: #dc2626; }
.menu-empty { padding: 32px 0 12px; color: #64748b; text-align: center; }
</style>

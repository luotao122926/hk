<script lang="ts" setup>
import {onMounted, reactive} from 'vue'
import {AppShell} from '@hk/ui'
import {getService, runtimeEnv} from '@hk/config'
import {showNotice} from '@hk/core'
import SystemColumnFormDialog from '../components/SystemColumnFormDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemColumns} from '../composables/useSystemColumns'

const service = getService('system')
const state = reactive(useSystemColumns())

async function search() {
  state.query.pageNum = 1
  await state.fetchColumns()
}

async function reset() {
  state.resetFilters()
  await state.fetchColumns()
}

async function remove(id: string | number, name: string) {
  if (!await showNotice(`确认删除列“${name}”吗？`)) return
  try {
    await state.removeColumn(id)
  } catch (error) {
    console.error(error)
  }
}

onMounted(async () => {
  await Promise.all([
    state.loadOptions(),
    state.fetchColumns()
  ])
})
</script>

<template>
  <AppShell :accent="service.accent" :env-label="runtimeEnv.appEnv" :title="`${service.title} / 列管理`"
            description="维护可绑定到页面的数据列定义。">
    <div class="catalog-page">
      <section class="hk-panel">
        <div class="catalog-toolbar">
          <label class="catalog-field">
            <span>绑定页面</span>
            <select v-model="state.query.pageId">
              <option value="">全部</option>
              <option v-for="page in state.pageOptions" :key="page.pageId" :value="page.pageId">{{
                  page.pageName
                }}
              </option>
            </select>
          </label>
          <label class="catalog-field">
            <span>列编码</span>
            <input v-model="state.query.columnCode" @keyup.enter="search"/>
          </label>
          <label class="catalog-field">
            <span>列名称</span>
            <input v-model="state.query.columnName" @keyup.enter="search"/>
          </label>
          <label class="catalog-field">
            <span>状态</span>
            <select v-model="state.query.status">
              <option value="">全部</option>
              <option value="0">启用</option>
              <option value="1">停用</option>
            </select>
          </label>
          <div class="catalog-actions">
            <button @click="search">查询</button>
            <button class="create" @click="state.openCreateForm">新增列</button>
            <SystemMoreActions>
              <button class="plain" @click="reset">重置</button>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <h2 class="hk-card-title">{{ state.total }}</h2>
        <p v-if="state.errorMessage" class="error">{{ state.errorMessage }}</p>
        <div v-if="state.hasRows" class="catalog-table-wrap">
          <table>
            <thead>
            <tr>
              <th>列编码</th>
              <th>列名称</th>
              <th>绑定页面</th>
              <th>排序</th>
              <th>状态</th>
              <th>创建时间</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in state.rows" :key="row.columnId">
              <td>{{ row.columnCode }}</td>
              <td>{{ row.columnName }}</td>
              <td>{{
                  state.pageOptions.find((page) => String(page.pageId) === String(row.pageId))?.pageName || row.pageId || '-'
                }}
              </td>
              <td>{{ row.orderNum ?? 0 }}</td>
              <td>{{ row.status === '0' ? '启用' : '停用' }}</td>
              <td>{{ row.createTime || '-' }}</td>
              <td>
                <div class="catalog-row-actions">
                  <button @click="state.openEditForm(row.columnId || '')">编辑</button>
                  <button class="danger" @click="remove(row.columnId || '', row.columnName)">删除</button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!state.loading" class="empty">暂无列数据</div>
        <SystemPagination v-model:page-num="state.query.pageNum" v-model:page-size="state.query.pageSize"
                          :total="state.total" @change="state.fetchColumns"/>
      </section>
    </div>
    <SystemColumnFormDialog
        :loading="state.saving"
        :model-value="state.formModel"
        :open="state.formOpen"
        :pages="state.pageOptions"
        :title="state.formTitle"
        @close="state.closeForm"
        @submit="state.submitForm"
    />
  </AppShell>
</template>

<style scoped>
.catalog-page {
  display: grid;
  gap: 20px
}

.catalog-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px
}

.catalog-field {
  display: grid;
  gap: 7px;
  flex: 0 1 180px
}

.catalog-field span {
  font-size: 12px;
  font-weight: 700;
  color: #334155
}

.catalog-field input, .catalog-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, .35);
  background: #fff
}

.catalog-actions {
  display: flex;
  flex: 1;
  justify-content: flex-end;
  gap: 8px;
  margin-left: auto
}

.catalog-actions button {
  border: 0;
  background: #16a34a;
  color: white;
  cursor: pointer
}

.catalog-actions .create {
  background: #2563eb
}

.catalog-actions .plain {
  background: #e2e8f0;
  color: #0f172a
}

.catalog-table-wrap {
  overflow: visible
}

table {
  width: 100%;
  border-collapse: collapse
}

th, td {
  padding: 12px 10px;
  border-bottom: 1px solid rgba(148, 163, 184, .2);
  text-align: left;
  font-size: 13px
}

.catalog-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap
}

.catalog-row-actions button {
  border: 0;
  background: transparent;
  color: #0f766e;
  cursor: pointer
}

.catalog-row-actions .danger {
  color: #dc2626
}

.error {
  color: #b91c1c
}

.empty {
  padding: 30px;
  text-align: center;
  color: #64748b
}
</style>

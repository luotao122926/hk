<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {computed, onMounted} from 'vue'
import {useRoute} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {exportCsv, formatDisplayTime, type OperlogRow, showNotice, usePagePermissions} from '@hk/core'
import SystemOperlogDetailDialog from '../components/SystemOperlogDetailDialog.vue'
import SystemDateRangeField from '../components/SystemDateRangeField.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemOperlogs} from '../composables/useSystemOperlogs'

const service = getService('system')
const route = useRoute()
const pagePermissions = usePagePermissions()
const permittedColumnCodes = computed(() => pagePermissions.columnCodes.value)
const {
  loading,
  cleaning,
  deleting,
  errorMessage,
  rows,
  total,
  query,
  selectedIds,
  hasRows,
  detailOpen,
  detailModel,
  fetchOperlogs,
  openDetail,
  removeOperlog,
  cleanAllOperlogs,
  closeDetail,
  resetFilters
} = useSystemOperlogs()

function businessTypeLabel(value?: string | number) {
  const map: Record<string, string> = {
    '0': '其它',
    '1': '新增',
    '2': '修改',
    '3': '删除',
    '4': '授权',
    '5': '导出',
    '6': '导入',
    '7': '强退',
    '8': '生成代码',
    '9': '清空数据'
  }
  return map[String(value ?? '')] || String(value ?? '-')
}

async function handleSearch() {
  query.pageNum = 1
  await fetchOperlogs()
}

async function handleReset() {
  resetFilters()
  await fetchOperlogs()
}

async function handleDelete(operId?: string | number) {
  const targetId = operId ?? selectedIds.value[0]
  if (targetId === undefined) {
    return
  }
  if (!await showNotice(`确认删除操作日志 ${targetId} 吗？`)) {
    return
  }
  try {
    await removeOperlog(targetId)
  } catch (error) {
    console.error(error)
  }
}

async function handleClean() {
  if (!await showNotice('确认清空全部操作日志吗？')) {
    return
  }
  try {
    await cleanAllOperlogs()
  } catch (error) {
    console.error(error)
  }
}

function handleSelectionChange(event: Event, operId: string | number) {
  const checked = (event.target as HTMLInputElement).checked
  const next = new Set(selectedIds.value)
  if (checked) {
    next.add(operId)
  } else {
    next.delete(operId)
  }
  selectedIds.value = Array.from(next)
}

function handleExport() {
  exportCsv<OperlogRow>('system-operlogs.csv', [
    {label: '日志编号', value: 'operId'},
    {label: '系统模块', value: 'title'},
    {label: '业务类型', value: (row) => businessTypeLabel(row.businessType)},
    {label: '请求方式', value: 'requestMethod'},
    {label: '操作人员', value: 'operName'},
    {label: '部门名称', value: 'deptName'},
    {label: '操作地址', value: 'operIp'},
    {label: '归属地', value: 'operLocation'},
    {label: '状态', value: (row) => (String(row.status ?? '1') === '0' ? '正常' : '异常')},
    {label: '操作时间', value: (row) => formatDisplayTime(row.operTime)},
    {label: '耗时(ms)', value: 'costTime'}
  ], rows.value)
}

function loadColumnPermissions() {
  return pagePermissions.load({
    systemId: String(route.query.systemId || ''),
    menuId: String(route.query.menuId || ''),
    pageId: String(route.query.pageId || '')
  })
}

onMounted(() => Promise.all([fetchOperlogs(), loadColumnPermissions()]))
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 操作日志`"
      description="操作日志已经迁移到新的 system 子应用，当前支持查询、时间筛选、详情查看、删除、清空与表格导出。"
  >
    <div class="log-page">
      <section class="hk-panel">
        <div class="log-toolbar">
          <label class="log-field">
            <span>操作地址</span>
            <input v-model="query.operIp" placeholder="请输入操作地址" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="log-field">
            <span>系统模块</span>
            <input v-model="query.title" placeholder="请输入系统模块" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="log-field">
            <span>操作人员</span>
            <input v-model="query.operName" placeholder="请输入操作人员" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="log-field">
            <span>业务类型</span>
            <SystemSelectField v-model="query.businessType"
                               :options="[{value:'',label:'全部'},{value:'1',label:'新增'},{value:'2',label:'修改'},{value:'3',label:'删除'},{value:'4',label:'授权'},{value:'5',label:'导出'},{value:'6',label:'导入'},{value:'7',label:'强退'},{value:'8',label:'生成代码'},{value:'9',label:'清空数据'}]"
                               placeholder="请选择"/>
          </label>
          <label class="log-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status"
                               :options="[{value:'',label:'全部'},{value:'0',label:'正常'},{value:'1',label:'异常'}]"
                               placeholder="请选择"/>
          </label>
          <SystemDateRangeField
              v-model:end="query.endTime"
              v-model:start="query.beginTime"
              type="datetime-local"
          />
          <div class="log-actions">
            <button :disabled="loading" class="log-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button :disabled="deleting || !selectedIds.length" class="log-btn log-btn--danger"
                    data-button-name="删除选中" @click="handleDelete()">
              {{ deleting ? '删除中...' : '删除选中' }}
            </button>
            <SystemMoreActions>
              <button class="log-btn log-btn--plain" data-button-name="重置" @click="handleReset">重置</button>
              <button :disabled="!rows.length" class="log-btn log-btn--warning" data-button-name="导出"
                      @click="handleExport">导出
              </button>
              <button :disabled="cleaning" class="log-btn log-btn--danger" data-button-name="清空日志"
                      @click="handleClean">
                {{ cleaning ? '清空中...' : '清空日志' }}
              </button>
            </SystemMoreActions>
          </div>
        </div>
      </section>
      <section class="hk-panel">
        <div class="log-summary">
          <div>
            <p class="hk-eyebrow">日志总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>
        <p v-if="errorMessage" class="log-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="log-table-wrap">
          <table class="log-table">
            <thead>
            <tr>
              <th></th>
              <th>日志编号</th>
              <th>系统模块</th>
              <th>业务类型</th>
              <th>方法名称</th>
              <th>操作类别</th>
              <th>请求方式</th>
              <th>操作人员</th>
              <th>部门名称</th>
              <th>请求地址</th>
              <th>地址</th>
              <th>状态</th>
              <th>错误消息</th>
              <th>操作时间</th>
              <th>耗时</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.operId">
              <td><input :checked="selectedIds.includes(row.operId || '')" type="checkbox"
                         @change="handleSelectionChange($event, row.operId || '')"/></td>
              <td>{{ row.operId }}</td>
              <td>{{ row.title || '-' }}</td>
              <td>{{ businessTypeLabel(row.businessType) }}</td>
              <td>{{ row.method || '-' }}</td>
              <td>{{ row.operatorType ?? '-' }}</td>
              <td>{{ row.requestMethod || '-' }}</td>
              <td>{{ row.operName || '-' }}</td>
              <td>{{ row.deptName || '-' }}</td>
              <td>{{ row.operUrl || '-' }}</td>
              <td>{{ row.operIp || '-' }}</td>
              <td>
                  <span :class="String(row.status ?? '1') === '0' ? 'is-active' : 'is-inactive'" class="log-status">
                    {{ String(row.status ?? '1') === '0' ? '正常' : '异常' }}
                  </span>
              </td>
              <td>{{ row.errorMsg || '-' }}</td>
              <td>{{ formatDisplayTime(row.operTime) }}</td>
              <td>{{ row.costTime ?? 0 }} ms</td>
              <td>
                <div class="log-row-actions">
                  <button class="log-link" data-button-name="详情" @click="openDetail(row)">详情</button>
                  <button class="log-link log-link--danger" data-button-name="删除"
                          @click="handleDelete(row.operId || '')">删除
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="log-empty">暂无操作日志</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchOperlogs"
        />
      </section>
    </div>
    <SystemOperlogDetailDialog
        :column-codes="permittedColumnCodes"
        :model-value="detailModel"
        :open="detailOpen"
        :unrestricted="pagePermissions.columnUnrestricted.value"
        @close="closeDetail"
    />
  </AppShell>
</template>

<style scoped>
.log-page {
  display: grid;
  gap: 20px;
}

.log-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.log-field {
  display: grid;
  gap: 8px;
}

.log-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.log-field input, .log-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.log-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.log-btn {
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

.log-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.log-btn--danger {
  background: #dc2626;
}

.log-btn--warning {
  background: #d97706;
}

.log-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.log-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.log-table-wrap {
  overflow: visible;
}

.log-table {
  width: 100%;
  border-collapse: collapse;
}

.log-table th, .log-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.log-table th {
  color: #475569;
  font-weight: 700;
}

.log-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.log-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.log-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.log-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.log-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.log-link--danger {
  color: #dc2626;
}

.log-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>

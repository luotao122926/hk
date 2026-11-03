<script lang="ts" setup>
import {vSystemListLoading} from '@hk/ui'
import {runtimeEnv} from '@hk/config/runtime'
import {computed, onMounted, reactive, ref, shallowRef} from 'vue'
import {
  deleteJobGroup,
  formatDisplayTime,
  type JobGroupListQuery,
  type JobGroupRow,
  listJobGroups,
  saveJobGroup,
  showNotice
} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import SystemDialog from '../../../system/src/components/SystemDialog.vue'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'

const rows = ref<JobGroupRow[]>([])
const total = shallowRef(0)
const loading = shallowRef(false)
const saving = shallowRef(false)
const formOpen = shallowRef(false)
const listError = shallowRef('')
const formError = shallowRef('')
const formTitle = shallowRef('新增执行器')
const query = reactive<JobGroupListQuery>({pageNum: 1, pageSize: 10})
const form = reactive<JobGroupRow>(createEmptyForm())
const hasRows = computed(() => rows.value.length > 0)
const addressTypeOptions = [
  {value: 0, label: '自动注册'},
  {value: 1, label: '手动录入'}
]

function createEmptyForm(): JobGroupRow {
  return {appname: '', name: '', addressType: 0, addressList: '', accessToken: ''}
}

function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error ? error.message : fallback
}

async function load() {
  loading.value = true
  listError.value = ''
  try {
    const response = await listJobGroups(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (error) {
    listError.value = errorMessage(error, '获取执行器失败')
  } finally {
    loading.value = false
  }
}

async function handleSearch(body: Record<string, unknown>) {
  Object.keys(query).forEach((key) => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  Object.assign(query, body)
  query.pageNum = 1
  await load()
}

async function handleReset() {
  Object.keys(query).forEach((key) => {
    if (key !== 'pageNum' && key !== 'pageSize') {
      delete query[key]
    }
  })
  query.pageNum = 1
  await load()
}

function openCreateForm() {
  Object.assign(form, createEmptyForm())
  formTitle.value = '新增执行器'
  formError.value = ''
  formOpen.value = true
}

function openEditForm(row: JobGroupRow) {
  Object.assign(form, createEmptyForm(), row)
  formTitle.value = '编辑执行器'
  formError.value = ''
  formOpen.value = true
}

function closeForm() {
  if (saving.value) {
    return
  }
  formOpen.value = false
  formError.value = ''
}

async function submitForm() {
  formError.value = ''
  if (!form.appname.trim() || !form.name.trim()) {
    formError.value = '请输入 AppName 和执行器名称'
    return
  }
  saving.value = true
  try {
    await saveJobGroup({...form})
    formOpen.value = false
    await load()
  } catch (error) {
    formError.value = errorMessage(error, '保存执行器失败')
  } finally {
    saving.value = false
  }
}

async function removeExecutor(row: JobGroupRow) {
  if (!await showNotice(`确认删除执行器“${row.name}”吗？`)) {
    return
  }
  try {
    await deleteJobGroup(row.id || 0)
    await load()
  } catch (error) {
    listError.value = errorMessage(error, '删除执行器失败')
  }
}

onMounted(load)
</script>

<template>
  <div class="executor-page system-standard-page">
    <section class="hk-panel system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.job" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section v-system-list-loading="loading" class="hk-panel system-standard-results-panel">
      <div class="executor-table-wrap system-table-layout-wrap">
        <table class="executor-table system-table--managed">
          <thead>
          <tr>
            <th data-column-code="appname">AppName</th>
            <th data-column-code="name">执行器名称</th>
            <th data-column-code="addressType">注册方式</th>
            <th data-column-code="addressList">地址列表</th>
            <th data-column-code="updateTime">更新时间</th>
            <th class="system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.appname }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.addressType === 0 ? '自动注册' : '手动录入' }}</td>
            <td>{{ row.addressList || '-' }}</td>
            <td>{{ formatDisplayTime(row.updateTime) }}</td>
            <td>
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row)">编辑</SystemButton>
                <SystemButton data-button-name="删除" variant="danger" @click="removeExecutor(row)">删除</SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
      </div>
      <div v-if="loading" class="executor-empty">正在加载执行器...</div>
      <div v-if="!loading && !hasRows" class="executor-empty">暂无执行器数据</div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="load"/>
    </section>

    <SystemDialog :loading="saving" :open="formOpen" :title="formTitle" eyebrow="JOB EXECUTOR" @close="closeForm"
                  @submit="submitForm">
      <p v-if="formError" class="system-dialog-error">{{ formError }}</p>
      <div class="system-dialog-grid">
        <label class="system-dialog-field" data-column-code="appname"><span>AppName</span><input
            v-model.trim="form.appname" maxlength="64"/></label>
        <label class="system-dialog-field" data-column-code="name"><span>执行器名称</span><input
            v-model.trim="form.name" maxlength="64"/></label>
        <label class="system-dialog-field" data-column-code="addressType"><span>注册方式</span>
          <SystemSelectField v-model="form.addressType" :clearable="false" :options="addressTypeOptions"/>
        </label>
        <label class="system-dialog-field" data-column-code="accessToken"><span>访问令牌</span><input
            v-model.trim="form.accessToken" maxlength="50"/></label>
        <label class="system-dialog-field system-dialog-field--full"
               data-column-code="addressList"><span>地址列表</span><textarea v-model.trim="form.addressList"
                                                                             placeholder="多个地址使用逗号分隔"
                                                                             rows="3"/></label>
      </div>
    </SystemDialog>
  </div>
</template>

<style scoped>
.executor-error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border-radius: 10px;
  background: #fef2f2;
  color: #b91c1c
}

.executor-empty {
  padding: 28px 0 8px;
  color: #64748b;
  text-align: center
}
</style>

<script setup lang="ts">
import {onMounted, reactive, ref} from 'vue'
import {
  changeWorkflowBusinessTypeStatus,
  createWorkflowBusinessType,
  listWorkflowBusinessTypes,
  updateWorkflowBusinessType,
  type WorkflowBusinessType
} from '@hk/core'

const rows = ref<WorkflowBusinessType[]>([])
const total = ref(0)
const loading = ref(false)
const error = ref('')
const dialogOpen = ref(false)
const editing = ref(false)
const query = reactive({businessName: '', businessType: '', pageNum: 1, pageSize: 20})
const form = reactive<Partial<WorkflowBusinessType>>({})

function resetForm(row?: WorkflowBusinessType) {
  Object.keys(form).forEach(key => delete (form as Record<string, unknown>)[key])
  Object.assign(form, row || {businessType: '', businessName: '', formCode: '', formName: '', processCode: '', processName: '', extensionService: '', titleField: ''})
  editing.value = Boolean(row)
  dialogOpen.value = true
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const response = await listWorkflowBusinessTypes(query)
    rows.value = response.rows || []
    total.value = response.total || 0
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '流程定义加载失败'
  } finally {
    loading.value = false
  }
}

async function save() {
  error.value = ''
  try {
    if (editing.value) await updateWorkflowBusinessType(form)
    else await createWorkflowBusinessType(form)
    dialogOpen.value = false
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '流程定义保存失败'
  }
}

async function toggle(row: WorkflowBusinessType) {
  await changeWorkflowBusinessTypeStatus(row, row.status === '0' ? '1' : '0')
  await load()
}

onMounted(load)
</script>

<template>
  <section class="workflow-page">
    <header class="workflow-page-header">
      <div><h1>流程定义</h1><p>维护业务类型、版本绑定和业务扩展服务。</p></div>
      <button class="workflow-btn workflow-btn--primary" @click="resetForm()">新增定义</button>
    </header>
    <div class="workflow-toolbar">
      <input v-model="query.businessName" class="workflow-input" placeholder="业务名称" @keyup.enter="load">
      <input v-model="query.businessType" class="workflow-input" placeholder="业务类型编码" @keyup.enter="load">
      <button class="workflow-btn" @click="load">查询</button>
    </div>
    <p v-if="error" class="workflow-error">{{ error }}</p>
    <div class="workflow-panel">
      <div class="workflow-table-wrap">
        <table class="workflow-table">
          <thead><tr><th>业务类型</th><th>名称</th><th>表单版本</th><th>流程版本</th><th>扩展服务</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td><strong>{{ row.businessType }}</strong><br><small>{{ row.formCode }} / {{ row.processCode }}</small></td>
            <td>{{ row.businessName }}</td>
            <td>{{ row.currentFormVersionNo ? `v${row.currentFormVersionNo}` : '未发布' }}</td>
            <td>{{ row.currentProcessVersionNo ? `v${row.currentProcessVersionNo}` : '未发布' }}</td>
            <td>{{ row.extensionService }}</td>
            <td><span class="workflow-badge" :class="{'workflow-badge--active': row.status === '0'}">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td><button class="workflow-btn" @click="resetForm(row)">编辑</button> <button class="workflow-btn" @click="toggle(row)">{{ row.status === '0' ? '停用' : '启用' }}</button></td>
          </tr>
          </tbody>
        </table>
        <div v-if="!loading && rows.length === 0" class="workflow-empty">暂无流程定义</div>
      </div>
      <div class="workflow-panel__header"><span>共 {{ total }} 条</span><span v-if="loading">加载中...</span></div>
    </div>

    <div v-if="dialogOpen" class="workflow-dialog-mask" @click.self="dialogOpen = false">
      <div class="workflow-dialog">
        <header><h2>{{ editing ? '编辑流程定义' : '新增流程定义' }}</h2><button class="workflow-btn" @click="dialogOpen = false">关闭</button></header>
        <div class="workflow-form">
          <div class="workflow-field--inline">
            <label class="workflow-field">业务类型<input v-model.trim="form.businessType" :disabled="editing" class="workflow-input"></label>
            <label class="workflow-field">业务名称<input v-model.trim="form.businessName" class="workflow-input"></label>
          </div>
          <div class="workflow-field--inline">
            <label class="workflow-field">表单编码<input v-model.trim="form.formCode" :disabled="editing" class="workflow-input"></label>
            <label class="workflow-field">表单名称<input v-model.trim="form.formName" class="workflow-input"></label>
          </div>
          <div class="workflow-field--inline">
            <label class="workflow-field">流程编码<input v-model.trim="form.processCode" :disabled="editing" class="workflow-input"></label>
            <label class="workflow-field">流程名称<input v-model.trim="form.processName" class="workflow-input"></label>
          </div>
          <div class="workflow-field--inline">
            <label class="workflow-field">扩展服务<input v-model.trim="form.extensionService" class="workflow-input"></label>
            <label class="workflow-field">标题字段<input v-model.trim="form.titleField" class="workflow-input"></label>
          </div>
        </div>
        <footer><button class="workflow-btn" @click="dialogOpen = false">取消</button><button class="workflow-btn workflow-btn--primary" @click="save">保存</button></footer>
      </div>
    </div>
  </section>
</template>

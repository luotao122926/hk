<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {listMyWorkflowApplications, type WorkflowApplicationListItem} from '@hk/core'

const rows = ref<WorkflowApplicationListItem[]>([])
const status = ref('')
const error = ref('')
async function load() { try { const response = await listMyWorkflowApplications({status: status.value, pageNum: 1, pageSize: 50}); rows.value = response.rows || [] } catch (cause) { error.value = cause instanceof Error ? cause.message : '申请加载失败' } }
onMounted(load)
</script>

<template><section class="workflow-page"><header class="workflow-page-header"><div><h1>我的申请</h1><p>查看由当前账号发起的流程与冻结版本。</p></div><div class="workflow-toolbar"><select v-model="status" class="workflow-select" @change="load"><option value="">全部状态</option><option>APPROVING</option><option>RETURNED</option><option>APPROVED</option><option>REJECTED</option></select><button class="workflow-btn" @click="load">刷新</button></div></header><p v-if="error" class="workflow-error">{{ error }}</p><div class="workflow-panel"><div class="workflow-table-wrap"><table class="workflow-table"><thead><tr><th>标题</th><th>业务类型</th><th>业务标识</th><th>状态</th><th>提交时间</th><th>完成时间</th><th>操作</th></tr></thead><tbody><tr v-for="row in rows" :key="row.applicationId"><td><strong>{{ row.title }}</strong></td><td>{{ row.businessType }}</td><td>{{ row.businessId }}</td><td><span class="workflow-badge">{{ row.status }}</span></td><td>{{ row.submittedAt }}</td><td>{{ row.finishedAt || '-' }}</td><td><a class="workflow-btn" :href="`/hk/workflow/applications/${row.applicationId}`">查看</a></td></tr></tbody></table><div v-if="rows.length===0" class="workflow-empty">暂无申请记录</div></div></div></section></template>

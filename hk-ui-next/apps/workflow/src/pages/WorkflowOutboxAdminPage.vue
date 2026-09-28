<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {listWorkflowOutbox, retryWorkflowOutbox, type WorkflowOutboxEvent} from '@hk/core'
const rows = ref<WorkflowOutboxEvent[]>([])
const status = ref('')
const error = ref('')
async function load() { try { rows.value = (await listWorkflowOutbox({status:status.value,pageNum:1,pageSize:100})).rows || [] } catch (cause) { error.value = cause instanceof Error ? cause.message : '事件加载失败' } }
async function retry(row: WorkflowOutboxEvent) { await retryWorkflowOutbox(row.id); await load() }
onMounted(load)
</script>

<template><section class="workflow-page"><header class="workflow-page-header"><div><h1>事件投递</h1><p>查看回调投递顺序、重试状态和死信原因。</p></div><div class="workflow-toolbar"><select v-model="status" class="workflow-select" @change="load"><option value="">全部状态</option><option>PENDING</option><option>PROCESSING</option><option>RETRY</option><option>COMPLETED</option><option>DEAD</option></select><button class="workflow-btn" @click="load">刷新</button></div></header><p v-if="error" class="workflow-error">{{ error }}</p><div class="workflow-panel"><div class="workflow-table-wrap"><table class="workflow-table"><thead><tr><th>申请</th><th>事件</th><th>序号</th><th>目标服务</th><th>状态</th><th>重试</th><th>最近错误</th><th>操作</th></tr></thead><tbody><tr v-for="row in rows" :key="row.id"><td>{{ row.applicationId }}</td><td>{{ row.eventType }}<br><small>{{ row.eventId }}</small></td><td>{{ row.seq }}</td><td>{{ row.targetService }}</td><td><span class="workflow-badge">{{ row.status }}</span></td><td>{{ row.retryCount }}</td><td>{{ row.lastError || '-' }}</td><td><button v-if="row.status !== 'COMPLETED'" class="workflow-btn" @click="retry(row)">重投</button></td></tr></tbody></table><div v-if="rows.length===0" class="workflow-empty">暂无事件记录</div></div></div></section></template>

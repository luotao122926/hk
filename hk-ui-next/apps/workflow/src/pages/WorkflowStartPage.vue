<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {listWorkflowBusinessTypes, type WorkflowBusinessType} from '@hk/core'
const rows = ref<WorkflowBusinessType[]>([])
onMounted(async () => { rows.value = (await listWorkflowBusinessTypes({status: '0', pageSize: 200})).rows || [] })
</script>

<template><section class="workflow-page"><header class="workflow-page-header"><div><h1>可发起流程</h1><p>当前已启用并完成联合发布的业务流程。</p></div></header><div class="workflow-panel"><div class="workflow-table-wrap"><table class="workflow-table"><thead><tr><th>业务类型</th><th>名称</th><th>表单版本</th><th>流程版本</th><th>业务服务</th></tr></thead><tbody><tr v-for="row in rows.filter(item=>item.currentFormVersionId&&item.currentProcessVersionId)" :key="row.id"><td>{{ row.businessType }}</td><td>{{ row.businessName }}</td><td>v{{ row.currentFormVersionNo }}</td><td>v{{ row.currentProcessVersionNo }}</td><td>{{ row.extensionService }}</td></tr></tbody></table></div></div></section></template>

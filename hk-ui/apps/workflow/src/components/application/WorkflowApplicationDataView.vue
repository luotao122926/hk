<script lang="ts" setup>
import {computed} from 'vue'
import type {WorkflowApplicationDetail} from '@hk/core'
import {getWorkflowBusinessView} from '../../utils/workflow-view-registry'
import WorkflowDataDetail from './WorkflowDataDetail.vue'

const props = defineProps<{ detail: WorkflowApplicationDetail }>()
const custom = computed(() => getWorkflowBusinessView(props.detail.detailPageCode)?.detail)
</script>
<template>
  <component :is="custom" v-if="custom" :detail="detail"/>
  <WorkflowDataDetail v-else :fields="detail.fields" :permissions="detail.fieldPermissions"/>
</template>

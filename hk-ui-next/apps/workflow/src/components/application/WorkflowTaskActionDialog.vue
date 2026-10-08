<script setup lang="ts">
import {ref, watch} from 'vue'
import type {WorkflowTaskListItem} from '@hk/core'
import {SystemButton} from '@hk/ui'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import SystemDialog from '../../../../system/src/components/SystemDialog.vue'

const props = defineProps<{
  task: WorkflowTaskListItem
  actions: string[]
  submitting: boolean
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: {action: string; comment: string}]
}>()

const action = ref(props.actions[0] || 'APPROVE')
const comment = ref('')

watch(() => props.actions, actions => {
  action.value = actions[0] || 'APPROVE'
}, {immediate: true})

function actionLabel(value: string) {
  return value === 'APPROVE' ? '同意' : value === 'REJECT_END' ? '拒绝并结束' : value
}
</script>

<template>
  <SystemDialog :open="true" :loading="submitting" :title="`办理 ${task.title}`" confirm-text="确认提交" @close="emit('close')" @submit="emit('submit', {action, comment})">
    <div class="system-dialog-grid system-dialog-grid--single">
      <label class="system-dialog-field">
        <span>审批动作</span>
        <SystemSelectField v-model="action" :disabled="submitting" :options="actions.map(item => ({value: item, label: actionLabel(item)}))"/>
      </label>
      <label class="system-dialog-field">
        <span>审批意见</span>
        <textarea v-model="comment" class="workflow-textarea" :disabled="submitting"></textarea>
      </label>
    </div>
  </SystemDialog>
</template>

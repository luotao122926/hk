<script lang="ts" setup>
import {ref, shallowRef, watch} from 'vue'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import SystemDialog from '../../../../system/src/components/SystemDialog.vue'
import WorkflowUserSelect from '../process/WorkflowUserSelect.vue'
import type {WorkflowTaskActionPayload} from '../../composables/useWorkflowTaskAction'

const props = defineProps<{
  task: { title: string }
  actions: string[]
  submitting: boolean
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: WorkflowTaskActionPayload]
}>()

const action = ref(props.actions[0] || 'APPROVE')
const comment = ref('')
const targetUserId = shallowRef<string | number | Array<string | number> | null>(null)

watch(action, () => {
  targetUserId.value = null
})

watch(() => props.actions, actions => {
  action.value = actions[0] || 'APPROVE'
}, {immediate: true})

function actionLabel(value: string) {
  return value === 'APPROVE' ? '同意' : value === 'REJECT_END' ? '拒绝并结束' : value === 'TRANSFER' ? '转审' : value
}

function submit() {
  const target = targetUserId.value
  emit('submit', {
    action: action.value, comment: comment.value,
    targetUserIds: action.value === 'TRANSFER' && target != null && !Array.isArray(target) ? [String(target)] : []
  })
}
</script>

<template>
  <SystemDialog :loading="submitting" :open="true" :title="`办理 ${task.title}`" confirm-text="确认提交"
                @close="emit('close')" @submit="submit">
    <div class="system-dialog-grid system-dialog-grid--single">
      <label class="system-dialog-field">
        <span>审批动作</span>
        <SystemSelectField v-model="action" :disabled="submitting"
                           :options="actions.map(item => ({value: item, label: actionLabel(item)}))"/>
      </label>
      <label v-if="action === 'TRANSFER'" class="system-dialog-field">
        <span>转审人</span>
        <WorkflowUserSelect v-model="targetUserId" :disabled="submitting"/>
      </label>
      <label class="system-dialog-field">
        <span>审批意见</span>
        <textarea v-model="comment" :disabled="submitting" class="workflow-textarea"></textarea>
      </label>
    </div>
  </SystemDialog>
</template>

<script setup lang="ts">
import {ref, watch} from 'vue'
import type {WorkflowTaskListItem} from '@hk/core'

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
  <div class="workflow-dialog-mask" role="presentation">
    <section class="workflow-dialog" role="dialog" aria-modal="true" aria-labelledby="workflow-action-title">
      <header>
        <h2 id="workflow-action-title">办理 {{ task.title }}</h2>
        <button class="workflow-btn" :disabled="submitting" @click="emit('close')">关闭</button>
      </header>
      <div class="workflow-form">
        <label class="workflow-field">审批动作<select v-model="action" class="workflow-select" :disabled="submitting"><option v-for="item in actions" :key="item" :value="item">{{ actionLabel(item) }}</option></select></label>
        <label class="workflow-field">审批意见<textarea v-model="comment" class="workflow-textarea" :disabled="submitting"></textarea></label>
      </div>
      <footer>
        <button class="workflow-btn" :disabled="submitting" @click="emit('close')">取消</button>
        <button class="workflow-btn workflow-btn--primary" :disabled="submitting" @click="emit('submit', {action, comment})">{{ submitting ? '提交中' : '确认提交' }}</button>
      </footer>
    </section>
  </div>
</template>

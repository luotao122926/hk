<script lang="ts" setup>
import {computed} from 'vue'
import {formatDisplayTime, type WorkflowApplicationDetail} from '@hk/core'
import {useWorkflowEnumOptions} from '../../composables/useWorkflowEnumOptions'

const props = defineProps<{ detail: WorkflowApplicationDetail }>()
const {getLabel: getStatusLabel} = useWorkflowEnumOptions('WorkflowApplicationStatusEnum')
const statusLabel = computed(() => getStatusLabel(props.detail.status))
const statusClass = computed(() => ({
  APPROVING: 'active',
  RETURNED: 'returned',
  APPROVED: 'approved',
  REJECTED: 'rejected'
})[props.detail.status])
const submittedAt = computed(() => props.detail.submittedAt
    || props.detail.timeline.find(item => item.action === 'SUBMIT')?.occurredAt)
</script>

<template>
  <section aria-label="申请信息" class="workflow-application-summary">
    <header class="workflow-application-summary__header">
      <span aria-hidden="true" class="workflow-application-summary__avatar">{{
          detail.applicantName?.slice(0, 1) || '申'
        }}</span>
      <div class="workflow-application-summary__title-row">
        <h1 class="workflow-application-summary__title">{{ detail.applicantName || '未知申请人' }}的{{
            detail.title
          }}</h1>
        <span :class="`workflow-badge--${statusClass}`" class="workflow-badge">{{ statusLabel }}</span>
      </div>
    </header>
    <dl class="workflow-application-summary__fields">
      <div class="workflow-application-summary__field">
        <dt>提交时间</dt>
        <dd>{{ formatDisplayTime(submittedAt) || '-' }}</dd>
      </div>
    </dl>
    <slot/>
  </section>
</template>

<style scoped>
.workflow-application-summary__header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 24px;
}

.workflow-application-summary__avatar {
  display: grid;
  place-items: center;
  flex: 0 0 36px;
  width: 36px;
  height: 36px;
  border-radius: 7px;
  background: var(--hk-primary-soft);
  color: var(--hk-primary);
  font-size: 16px;
  font-weight: 600;
}

.workflow-application-summary__title-row {
  min-width: 0;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.workflow-application-summary__title {
  margin: 0;
  color: var(--hk-text);
  font-size: 16px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.workflow-application-summary__fields {
  margin: 0;
}

.workflow-application-summary__field {
  display: grid;
  grid-template-columns: 100px minmax(0, 1fr);
  gap: 12px;
  padding: 9px 0;
  font-size: 13px;
  line-height: 1.6;
}

.workflow-application-summary__field dt, .workflow-application-summary__field dd {
  margin: 0;
  overflow-wrap: anywhere;
}

.workflow-application-summary__field dt {
  color: var(--hk-text-soft);
}

.workflow-application-summary__field dd {
  color: var(--hk-text);
}
</style>

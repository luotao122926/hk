<script lang="ts" setup>
import {computed} from 'vue'
import type {WorkflowApprovalPath} from '@hk/core'
import {approvalPathProgress} from '../../utils/workflow-approval-path'

const props = defineProps<{ path?: WorkflowApprovalPath }>()
const progress = computed(() => approvalPathProgress(props.path))
</script>

<template>
  <section aria-label="审批路径" class="workflow-approval-path">
    <div class="workflow-approval-path__header">
      <h2>审批路径</h2>
      <div aria-label="节点状态说明" class="workflow-approval-path__legend">
        <span class="workflow-approval-path__legend-item workflow-approval-path__legend-item--visited">已处理</span>
        <span class="workflow-approval-path__legend-item workflow-approval-path__legend-item--current">审批中</span>
        <span class="workflow-approval-path__legend-item">待审批</span>
      </div>
    </div>
    <ol v-if="props.path?.nodes.length" class="workflow-approval-path__list">
      <li v-for="node in props.path.nodes" :key="node.nodeId"
          :class="`workflow-approval-path__item--${node.state.toLowerCase()}`"
          class="workflow-approval-path__item">
        <div aria-hidden="true" class="workflow-approval-path__status"></div>
        <div class="workflow-approval-path__content">
          <div class="workflow-approval-path__title">
            <strong>{{ node.label }}</strong>
            <span class="workflow-approval-path__type">{{ node.approvalType }}</span>
            <span class="workflow-approval-path__state">{{ progress[node.nodeId]?.label }}</span>
          </div>
          <div class="workflow-approval-path__people">
            <span class="workflow-approval-path__people-label">审批人</span>
            <span v-if="node.participants.length"
                  class="workflow-approval-path__people-value">{{ node.participants.join('、') }}</span>
            <span v-else class="workflow-approval-path__people-value workflow-approval-path__people-value--empty">待流程运行后确定</span>
          </div>
        </div>
      </li>
    </ol>
    <div v-else class="workflow-detail-empty">暂无审批节点</div>
  </section>
</template>

<style scoped>
.workflow-approval-path {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--hk-panel-border);
}

.workflow-approval-path__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.workflow-approval-path__header h2 {
  margin: 0;
  color: var(--hk-text, #294756);
  font-size: 15px;
}

.workflow-approval-path__legend {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.workflow-approval-path__legend-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--hk-text-soft, #768996);
  font-size: 12px;
}

.workflow-approval-path__legend-item::before,
.workflow-approval-path__status {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--hk-text-soft, #768996);
  content: '';
}

.workflow-approval-path__legend-item--visited::before {
  background: var(--hk-primary, #07877b);
}

.workflow-approval-path__legend-item--current::before {
  background: var(--hk-warning, #ca8a04);
}

.workflow-approval-path__list {
  display: grid;
  gap: 8px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.workflow-approval-path__item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  min-width: 0;
  padding: 11px 13px;
  border: 1px solid var(--hk-panel-border, #dce5e8);
  border-radius: 7px;
  background: var(--theme-panel-bg, #fff);
}

.workflow-approval-path__item--visited {
  border-color: color-mix(in srgb, var(--hk-primary, #07877b) 45%, var(--hk-panel-border, #dce5e8));
}

.workflow-approval-path__item--current {
  border-color: color-mix(in srgb, var(--hk-warning, #ca8a04) 55%, var(--hk-panel-border, #dce5e8));
}

.workflow-approval-path__item--visited .workflow-approval-path__status {
  background: var(--hk-primary, #07877b);
}

.workflow-approval-path__item--current .workflow-approval-path__status {
  background: var(--hk-warning, #ca8a04);
}

.workflow-approval-path__content {
  min-width: 0;
  flex: 1 1 auto;
}

.workflow-approval-path__title,
.workflow-approval-path__people {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  min-width: 0;
}

.workflow-approval-path__title strong {
  color: var(--hk-text, #294756);
  font-size: 13px;
}

.workflow-approval-path__type,
.workflow-approval-path__state {
  display: inline-flex;
  align-items: center;
  min-height: 22px;
  padding: 0 7px;
  border-radius: 4px;
  background: var(--theme-page-bg, #f3f6f8);
  color: var(--hk-text-soft, #768996);
  font-size: 12px;
}

.workflow-approval-path__state {
  margin-left: auto;
}

.workflow-approval-path__item--current .workflow-approval-path__state {
  color: var(--hk-warning, #a66b00);
}

.workflow-approval-path__item--visited .workflow-approval-path__state {
  color: var(--hk-primary, #07877b);
}

.workflow-approval-path__people {
  margin-top: 7px;
  color: var(--hk-text-soft, #768996);
  font-size: 12px;
}

.workflow-approval-path__people-label {
  flex: 0 0 auto;
}

.workflow-approval-path__people-value {
  min-width: 0;
  overflow-wrap: anywhere;
  color: var(--hk-text, #294756);
}

.workflow-approval-path__people-value--empty {
  color: var(--hk-text-soft, #768996);
}

.workflow-detail-empty {
  padding: 16px 0;
  color: var(--hk-text-soft, #768996);
  font-size: 13px;
}

@media (max-width: 640px) {
  .workflow-approval-path__header {
    align-items: flex-start;
    flex-direction: column;
    gap: 8px;
  }

  .workflow-approval-path__state {
    margin-left: 0;
  }
}
</style>

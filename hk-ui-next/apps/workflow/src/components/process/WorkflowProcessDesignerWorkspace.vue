<script setup lang="ts">
import {watch} from 'vue'
import {type WorkflowDesignBusinessContext} from '@hk/core'
import {SystemButton} from '@hk/ui'
import WorkflowNodePalette from './WorkflowNodePalette.vue'
import WorkflowNodePropertyPanel from './WorkflowNodePropertyPanel.vue'
import WorkflowProcessCanvas from './WorkflowProcessCanvas.vue'
import {useWorkflowProcessDesigner} from '../../composables/useWorkflowProcessDesigner'

const props = defineProps<{
  business: WorkflowDesignBusinessContext
  startNew?: boolean
}>()

const emit = defineEmits<{back: []}>()

const {
  rules,
  model,
  selected,
  formFields,
  draftId,
  selectedIndex,
  currentVersionLabel,
  loading,
  saving,
  publishing,
  loadWorkspace,
  save,
  publish,
  addNode,
  removeSelected,
  updateEdges
} = useWorkflowProcessDesigner()

watch(
  () => [props.business.businessType, props.startNew] as const,
  () => void loadWorkspace(props.business, props.startNew),
  {immediate: true}
)
</script>

<template>
  <section class="workflow-page workflow-special-page">
    <section class="workflow-designer-filter system-standard-filter-panel">
      <div class="workflow-designer-filter__fields">
        <div class="workflow-filter-field">
          <span>业务类型</span>
          <div class="workflow-filter-value">{{ business.businessName }}（{{ business.businessType }}）</div>
        </div>
        <div class="workflow-filter-field">
          <span>流程版本</span>
          <div class="workflow-filter-value">{{ currentVersionLabel }}</div>
        </div>
      </div>
      <div class="workflow-standard-actions">
        <SystemButton variant="secondary" @click="emit('back')">返回流程列表</SystemButton>
        <SystemButton :disabled="loading || saving" data-button-name="保存草稿" variant="secondary" @click="save">
          {{ saving ? '保存中...' : '保存草稿' }}
        </SystemButton>
        <SystemButton :disabled="loading || publishing || !draftId" data-button-name="联合发布"
                      variant="primary" @click="publish">
          {{ publishing ? '发布中...' : '联合发布' }}
        </SystemButton>
      </div>
    </section>
    <div v-if="loading" class="workflow-panel workflow-empty">加载流程设计中...</div>
    <div v-else class="workflow-process-designer">
      <WorkflowNodePalette @add="addNode"/>
      <WorkflowProcessCanvas :edges="model.edges" :nodes="model.nodes" :rules="rules"
                             :selected-index="selectedIndex"
                             @add-node="addNode($event.type, $event.position)"
                             @select="selectedIndex = $event"
                             @update-edges="updateEdges"
                             @update:nodes="model.nodes = $event"/>
      <WorkflowNodePropertyPanel v-model:node="selected" :fields="formFields" :rules="rules"
                                 @remove="removeSelected"/>
    </div>
  </section>
</template>

<style scoped>
.workflow-page.workflow-special-page {
  width: 100%;
  height: 100%;
  min-width: 0;
  min-height: 0;
  flex: 1 1 0;
  overflow: hidden;
}

.workflow-page.workflow-special-page > .workflow-designer-filter {
  flex: 0 0 auto;
}

.workflow-page.workflow-special-page > .workflow-process-designer {
  width: 100%;
  height: 0;
  flex: 1 1 0;
}

.workflow-process-designer {
  display: grid;
  grid-template-columns: minmax(180px, 220px) minmax(360px, 1fr) minmax(290px, 360px);
  gap: 12px;
  align-items: stretch;
  min-height: 0;
  flex: 1 1 0;
}

.workflow-filter-value {
  min-height: 42px;
  display: flex;
  align-items: center;
  padding: 0 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #f1f6fa;
  color: #38566d;
  font-size: 14px;
  font-weight: 600;
}

@media (max-width: 1100px) {
  .workflow-process-designer { grid-template-columns: 210px minmax(0, 1fr); }
  .workflow-process-designer > :last-child { grid-column: 1 / -1; }
}

@media (max-width: 720px) {
  .workflow-process-designer { grid-template-columns: 1fr; }
  .workflow-process-designer > :last-child { grid-column: auto; }
}
</style>

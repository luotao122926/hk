<script lang="ts" setup>
import {watch} from 'vue'
import {type WorkflowDefinitionContext} from '@hk/core'
import {SystemButton} from '@hk/ui'
import WorkflowNodePalette from './WorkflowNodePalette.vue'
import WorkflowNodePropertyPanel from './WorkflowNodePropertyPanel.vue'
import WorkflowProcessCanvas from './WorkflowProcessCanvas.vue'
import {useWorkflowProcessDesigner} from '../../composables/useWorkflowProcessDesigner'

const props = defineProps<{
  business: WorkflowDefinitionContext
  startNew?: boolean
  initialVersionNo?: number
}>()

const emit = defineEmits<{ back: [] }>()

const {
  rules,
  model,
  selected,
  formFields,
  refreshFields,
  selectedIndex,
  currentVersionLabel,
  loading,
  loadFailed,
  saving,
  publishing,
  readOnly,
  isPublished,
  createDraftFromSelected,
  loadWorkspace,
  save,
  publish,
  addNode,
  insertNode,
  addBranch,
  autoLayout,
  removeSelected,
  updateEdges
} = useWorkflowProcessDesigner()

watch(
    () => [props.business.definitionCode, props.startNew, props.initialVersionNo] as const,
    () => void loadWorkspace(props.business, props.startNew, props.initialVersionNo),
    {immediate: true}
)
</script>

<template>
  <section class="workflow-page workflow-special-page">
    <section class="workflow-designer-filter system-standard-filter-panel">
      <div class="workflow-designer-filter__fields">
        <div class="workflow-filter-field">
          <span>流程定义</span>
          <div class="workflow-filter-value">{{ business.definitionName }}（{{ business.definitionCode }}）</div>
        </div>
        <label class="workflow-filter-field">
          <span>详情页面编码（可选）</span>
          <input v-model.trim="model.detailPageCode" :disabled="readOnly" class="workflow-input"
                 placeholder="已注册的专用页面编码"/>
        </label>
        <div class="workflow-filter-field">
          <span>流程版本</span>
          <div class="workflow-filter-value">{{ currentVersionLabel }}</div>
        </div>
      </div>
      <div class="workflow-standard-actions">
        <SystemButton v-if="business.extensionService" :disabled="readOnly || loading || loadFailed"
                      data-button-access-ignore="true"
                      variant="secondary" @click="refreshFields">更新业务字段
        </SystemButton>
        <SystemButton data-button-access-ignore="true" variant="secondary" @click="emit('back')">返回流程列表
        </SystemButton>
        <SystemButton v-if="readOnly || isPublished" :disabled="loading || loadFailed" data-button-name="新增"
                      variant="secondary" @click="createDraftFromSelected">创建新草稿
        </SystemButton>
        <SystemButton :disabled="loading || loadFailed || saving || publishing || readOnly" data-button-name="保存草稿"
                      variant="secondary" @click="save()">
          {{ saving ? '保存中...' : '保存草稿' }}
        </SystemButton>
        <SystemButton :disabled="loading || loadFailed || publishing || saving || readOnly" data-button-name="发布"
                      variant="primary" @click="publish">
          {{ publishing ? '发布中...' : '发布' }}
        </SystemButton>
      </div>
    </section>
    <div v-if="loading" class="workflow-panel workflow-empty">加载流程设计中...</div>
    <div v-else-if="loadFailed" class="workflow-panel workflow-empty">
      <SystemButton data-button-access-ignore="true" variant="secondary"
                    @click="loadWorkspace(business, startNew, initialVersionNo)">重新加载
      </SystemButton>
    </div>
    <div v-else class="workflow-process-designer">
      <WorkflowNodePalette :inert="readOnly" @add="addNode"/>
      <WorkflowProcessCanvas :edges="model.edges" :nodes="model.nodes" :read-only="readOnly"
                             :rules="rules" :selected-index="selectedIndex"
                             @layout="autoLayout"
                             @select="selectedIndex = $event"
                             @add-node="addNode($event.type, $event.position)"
                             @insert-node="insertNode($event.edgeIndex, $event.type, $event.label)"
                             @add-branch="addBranch"
                             @update-edges="updateEdges"
                             @update:nodes="model.nodes = $event"/>
      <WorkflowNodePropertyPanel v-model:edges="model.edges" v-model:node="selected"
                                 :enum-service-prefix="`/${business.extensionService || 'system'}`"
                                 :fields="formFields" :inert="readOnly"
                                 :nodes="model.nodes" :rules="rules"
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
  flex: 1 1 0;
}

.workflow-process-designer {
  display: grid;
  grid-template-columns: minmax(150px, .65fr) minmax(0, 2.5fr) minmax(240px, 1fr);
  grid-template-rows: minmax(0, 1fr);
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
  .workflow-process-designer {
    grid-template-columns: minmax(130px, .6fr) minmax(0, 2fr);
    grid-template-rows: minmax(20rem, 1fr) minmax(14rem, .65fr);
    overflow: auto;
  }

  .workflow-process-designer > :last-child {
    grid-column: 1 / -1;
  }
}

@media (max-width: 720px) {
  .workflow-process-designer {
    grid-template-columns: minmax(0, 1fr);
    grid-template-rows: minmax(12rem, .5fr) minmax(28rem, 1fr) minmax(14rem, .65fr);
  }

  .workflow-process-designer > :last-child {
    grid-column: auto;
  }
}
</style>

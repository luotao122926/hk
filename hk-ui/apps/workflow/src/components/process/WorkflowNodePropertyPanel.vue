<script lang="ts" setup>
import {computed} from 'vue'
import {SystemButton} from '@hk/ui'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'
import type {ApprovalRuleDescriptor, WorkflowConditionField, WorkflowProcessEdge, WorkflowProcessNode} from '@hk/core'
import WorkflowBranchConditionEditor from './WorkflowBranchConditionEditor.vue'
import WorkflowApprovalRuleEditor from './WorkflowApprovalRuleEditor.vue'
import WorkflowNodePermissionEditor from './WorkflowNodePermissionEditor.vue'

const node = defineModel<WorkflowProcessNode | undefined>('node')
const edges = defineModel<WorkflowProcessEdge[]>('edges', {required: true})
const props = defineProps<{
  rules: ApprovalRuleDescriptor[]
  fields: WorkflowConditionField[]
  nodes: WorkflowProcessNode[]
  enumServicePrefix: string
}>()
defineEmits<{ remove: [] }>()
const personnelNode = computed(() => node.value && ['APPROVAL', 'COUNTERSIGN', 'CC'].includes(node.value.nodeType))
const approvalNode = computed(() => node.value && ['APPROVAL', 'COUNTERSIGN'].includes(node.value.nodeType))
const branchNode = computed(() => node.value?.gatewayRole === 'ROUTE' ? props.nodes.find(item => item.nodeId === node.value?.branchOwnerId) : node.value)
</script>

<template>
  <aside class="workflow-designer-pane">
    <div class="workflow-designer-pane__header">
      <h2>节点属性</h2>
      <SystemButton v-if="node && !['START','END'].includes(node.nodeType) && node.gatewayRole !== 'JOIN'"
                    variant="danger" @click="$emit('remove')">删除
      </SystemButton>
    </div>
    <div v-if="node" class="workflow-node-properties">
      <label class="workflow-field"><span>节点编码</span><input :value="node.nodeId" class="workflow-input"
                                                                readonly></label>
      <label class="workflow-field"><span>节点名称</span><input v-model.trim="node.label" class="workflow-input"
                                                                maxlength="100"></label>
      <WorkflowApprovalRuleEditor v-if="personnelNode" :node="node" :rules="rules"/>
      <WorkflowBranchConditionEditor
          v-if="branchNode && ['CONDITION', 'PARALLEL'].includes(node.nodeType) && node.gatewayRole !== 'JOIN'"
          v-model:edges="edges"
          :enum-service-prefix="enumServicePrefix" :fields="fields"
          :node="branchNode" :nodes="nodes"
          :selected-edge-id="node.gatewayRole === 'ROUTE' ? node.branchEdgeId : undefined"/>
      <template v-if="approvalNode">
        <label v-if="node.nodeType === 'COUNTERSIGN'" class="workflow-field"><span>会签方式</span>
          <SystemSelectField v-model="node.approvalMode"
                             :options="[{value: 'ALL', label: '全部通过'}, {value: 'ANY', label: '任一通过'}]"/>
        </label>
        <section class="workflow-node-actions">
          <strong>允许动作</strong>
          <label><input v-model="node.allowedActions" type="checkbox" value="APPROVE"> 同意</label>
          <label><input v-model="node.allowedActions" type="checkbox" value="REJECT_END"> 拒绝结束</label>
          <label><input v-model="node.allowedActions" type="checkbox" value="TRANSFER"> 转审</label>
        </section>
        <WorkflowNodePermissionEditor :fields="fields" :node="node"/>
      </template>
      <section v-if="personnelNode" class="workflow-node-notification">
        <strong>节点通知</strong>
        <label><input v-model="node.notificationPolicy!.onEnter" type="checkbox"> 进入节点</label>
        <span>站外通知</span>
        <label><input v-model="node.notificationPolicy!.channels" type="checkbox" value="MAIL"> 邮箱</label>
        <label><input v-model="node.notificationPolicy!.channels" type="checkbox" value="SMS"> 短信</label>
      </section>
    </div>
    <div v-else class="workflow-empty">选择节点后编辑属性</div>
  </aside>
</template>

<style scoped>
.workflow-node-properties {
  padding: 14px;
  display: grid;
  align-content: start;
  gap: 13px;
}

.workflow-node-actions, .workflow-node-notification {
  display: grid;
  gap: 7px;
  padding-top: 12px;
  border-top: 1px solid #e1e9ec;
  color: #47606e;
  font-size: 13px;
}

.workflow-node-actions label, .workflow-node-notification label {
  display: flex;
  align-items: center;
  gap: 7px;
}
</style>

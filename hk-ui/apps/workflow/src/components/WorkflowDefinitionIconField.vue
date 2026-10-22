<script lang="ts" setup>
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import WorkflowDefinitionIcon from './WorkflowDefinitionIcon.vue'
import {workflowIconOptions} from '../utils/workflow-start-catalog'

const model = defineModel<string>()
</script>
<template>
  <div class="workflow-icon-field">
    <div class="workflow-icon-field__choice">
      <WorkflowDefinitionIcon :value="model"/>
      <SystemSelectField :model-value="workflowIconOptions.some(option => option.value === model) ? model : null"
                         :options="workflowIconOptions" placeholder="选择内置图标"
                         @update:model-value="model = String($event || '')"/>
    </div>
    <input v-model.trim="model" aria-label="自定义流程图标" class="workflow-input" maxlength="512"
           placeholder="也可填写 emoji 或图片地址">
  </div>
</template>
<style scoped>
.workflow-icon-field {
  display: grid;
  gap: 7px;
  min-width: 0;
}

.workflow-icon-field__choice {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.workflow-icon-field__choice > :last-child {
  flex: 1;
  min-width: 0;
}
</style>

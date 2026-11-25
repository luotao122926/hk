<script setup lang="ts">
import {reactive, watch} from 'vue'
import {createEmptyTool, type LabelValue, type ToolRow} from 'core'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'

const props = defineProps<{
  types: LabelValue<string>[]; open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: ToolRow
}>()
const emit = defineEmits<{close: []; submit: [payload: ToolRow]}>()
const model = reactive<ToolRow>(createEmptyTool())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyTool(), value)
}, {immediate: true, deep: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage" eyebrow="模具工装"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="toolType"><span>类型</span><SystemSelectField v-model="model.toolType" :options="types" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="availableQty"><span>可用数量</span><input v-model.number="model.availableQty" type="number" min="0" max="2147483647" step="1" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="productionRatio"><span>投产比</span><input :value="model.productionRatio ?? ''" type="number" min="0.000001" step="0.000001" :disabled="loading" @input="model.productionRatio = ($event.target as HTMLInputElement).value === '' ? null : Number(($event.target as HTMLInputElement).value)"/></label>
      <label class="system-dialog-field" data-column-code="toolCode"><span>模具工装编码</span><input v-model.trim="model.toolCode" maxlength="20" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="toolName"><span>模具工装名称</span><input v-model.trim="model.toolName" maxlength="100" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>数据状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>

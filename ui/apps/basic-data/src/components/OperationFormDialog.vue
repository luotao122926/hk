<script setup lang="ts">
import {reactive, watch} from 'vue'
import {createEmptyOperation, type OperationRow} from 'core'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: OperationRow
}>()
const emit = defineEmits<{close: []; submit: [payload: OperationRow]}>()
const model = reactive<OperationRow>(createEmptyOperation())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyOperation(), value)
}, {immediate: true, deep: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage" eyebrow="工序"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="operationCode"><span>工序编码</span><input v-model.trim="model.operationCode" maxlength="20" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="operationName"><span>工序名称</span><input v-model.trim="model.operationName" maxlength="50" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="seqNo"><span>序号</span><input v-model.number="model.seqNo" type="number" min="1" max="2147483647" step="1" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>数据状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>

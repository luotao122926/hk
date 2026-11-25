<script setup lang="ts">
import {reactive, watch} from 'vue'
import {createEmptyStandardRouting, type StandardRoutingRow} from 'core'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: StandardRoutingRow
}>()
const emit = defineEmits<{close: []; submit: [payload: StandardRoutingRow]}>()
const model = reactive<StandardRoutingRow>(createEmptyStandardRouting())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyStandardRouting(), value)
}, {immediate: true, deep: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage" eyebrow="标准工序"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="standardRoutingCode"><span>标准工序编码</span><input v-model.trim="model.standardRoutingCode" maxlength="20" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="standardRoutingName"><span>标准工序名称</span><input v-model.trim="model.standardRoutingName" maxlength="50" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>数据状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>

<script setup lang="ts">
import {reactive, watch} from 'vue'
import {createEmptyRouting, type RoutingRow} from 'core'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: RoutingRow
}>()
const emit = defineEmits<{close: []; submit: [payload: RoutingRow]}>()
const model = reactive<RoutingRow>(createEmptyRouting())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyRouting(), value)
}, {immediate: true, deep: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage" eyebrow="工艺路径"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="routingCode"><span>工艺路径编码</span><input v-model.trim="model.routingCode" maxlength="20" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="routingName"><span>工艺路径名称</span><input v-model.trim="model.routingName" maxlength="50" required :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="status"><span>数据状态</span><BasicDataStatusSwitch v-model="model.status" :disabled="loading"/></label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3" :disabled="loading"/></label>
    </div>
  </BasicDataFormDialog>
</template>

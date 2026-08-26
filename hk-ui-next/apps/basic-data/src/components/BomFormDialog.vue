<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {BomRow} from '@hk/core'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: BomRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: BomRow] }>()
const localModel = reactive<BomRow>({
  materialCode: '', materialName: '', parentMaterialCode: '', parentMaterialName: '',
  quantity: 1, virtualPart: '0', version: '', status: '0', remark: ''
})

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, materialCode: '', materialName: '', parentMaterialCode: '', parentMaterialName: '',
      quantity: 1, virtualPart: '0', version: '', status: '0', remark: '', ...value
    }),
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage" :loading="loading" :open="open" :title="title"
                       eyebrow="标准BOM数据" @close="emit('close')" @submit="handleSubmit">
    <div class="bom-dialog__grid system-dialog-grid">
      <label><span>父件编码</span><input v-model.trim="localModel.parentMaterialCode" maxlength="64"
                                         placeholder="请输入父件编码"/></label>
      <label><span>父件名称</span><input v-model.trim="localModel.parentMaterialName" maxlength="100"
                                         placeholder="请输入父件名称"/></label>
      <label><span>物料编码</span><input v-model.trim="localModel.materialCode" maxlength="64"
                                         placeholder="请输入物料编码"/></label>
      <label><span>物料名称</span><input v-model.trim="localModel.materialName" maxlength="100"
                                         placeholder="请输入物料名称"/></label>
      <label><span>数量</span><input v-model.number="localModel.quantity" min="0.000001" step="0.000001"
                                     type="number"/></label>
      <label><span>版本号</span><input v-model.trim="localModel.version" maxlength="64"
                                       placeholder="请输入版本号"/></label>
      <label><span>虚拟件</span><SystemBooleanSwitch v-model="localModel.virtualPart" active-label="是"
                                                    active-value="1" aria-label="是否虚拟件"
                                                    inactive-label="否" inactive-value="0"/></label>
      <label><span>状态</span><BasicDataStatusSwitch v-model="localModel.status"/></label>
      <label class="bom-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                  placeholder="请输入备注" rows="3"/></label>
    </div>
  </BasicDataFormDialog>
</template>

<style scoped>
.bom-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.bom-dialog__full {
  grid-column: 1 / -1;
}

@media (max-width: 640px) {
  .bom-dialog__grid {
    grid-template-columns: 1fr;
  }

  .bom-dialog__full {
    grid-column: auto;
  }
}
</style>

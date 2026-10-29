<script setup lang="ts">
import {computed, reactive, ref, shallowRef, watch} from 'vue'
import {createEmptyDemand, getCommonApiOptions, type DemandRow, type LabelValue} from '@hk/core'
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from '../../../basic-data/src/components/BasicDataFormDialog.vue'
import BasicDataStatusSwitch from '../../../basic-data/src/components/BasicDataStatusSwitch.vue'
import PlanUnitSelectField from '../../../basic-data/src/components/PlanUnitSelectField.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: DemandRow
}>()
const emit = defineEmits<{close: []; submit: [payload: DemandRow]}>()
const model = reactive<DemandRow>(createEmptyDemand())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => delete (model as unknown as Record<string, unknown>)[key])
  Object.assign(model, createEmptyDemand(), value)
}, {immediate: true, deep: true})
</script>

<template>
  <BasicDataFormDialog :open="open" :title="title" :loading="loading"
                       :error-message="errorMessage" eyebrow="其他需求"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="demandRowId">
        <span>需求行编号</span><input v-model.trim="model.demandRowId" maxlength="20"  placeholder="留空自动生成"/>
      </label>
      <label class="system-dialog-field" data-column-code="planUnitId">
        <span>计划单元</span><PlanUnitSelectField v-model="model.planUnitId"/>
      </label>
      <label class="system-dialog-field" data-column-code="demandVersion">
        <span>需求版本</span><input v-model.trim="model.demandVersion" maxlength="20"  />
      </label>
      <label class="system-dialog-field" data-column-code="demandStartDate">
        <span>需求开始时间</span><SystemDatePicker v-model="model.demandStartDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="demandEndDate">
        <span>需求完成时间</span><SystemDatePicker v-model="model.demandEndDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="demandQty">
        <span>需求数量</span><input v-model.number="model.demandQty" type="number" min="0.0001" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="customerRef">
        <span>客户信息</span><input v-model.trim="model.customerRef" maxlength="2"  />
      </label>
      <label class="system-dialog-field" data-column-code="priority">
        <span>优先级</span><input v-model.number="model.priority" type="number" min="0" max="99" step="1" />
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span><BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

<script setup lang="ts">
import {reactive, watch} from 'vue'
import {createEmptyShiftRule, type ShiftRuleRow} from 'core'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ShiftRuleRow
}>()
const emit = defineEmits<{close: []; submit: [payload: ShiftRuleRow]}>()
const model = reactive<ShiftRuleRow>(createEmptyShiftRule())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => Reflect.deleteProperty(model, key))
  Object.assign(model, createEmptyShiftRule(), value)
}, {immediate: true, deep: true})

</script>

<template>
  <BasicDataFormDialog :open="open" :loading="loading" :title="title" :error-message="errorMessage"
                       eyebrow="班次规则" @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="shiftCode">
        <span>班次编码</span><input v-model="model.shiftCode" maxlength="20" required/>
      </label>
      <label class="system-dialog-field" data-column-code="shiftName">
        <span>班次名称</span><input v-model="model.shiftName" maxlength="100" required/>
      </label>
      <label class="system-dialog-field" data-column-code="startDate">
        <span>起始日期</span>
        <SystemDatePicker v-model="model.startDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="endDate">
        <span>截止日期</span>
        <SystemDatePicker v-model="model.endDate" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="shiftHoursPerDay">
        <span>每天班次时长（小时）</span>
        <input v-model="model.shiftHoursPerDay" type="number" min="0.0001" max="99999.9999" step="0.0001" required/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>启停状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

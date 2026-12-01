<script lang="ts" setup>
import {reactive, watch} from 'vue'
import {createEmptyCustomer, type CustomerRow} from 'core'
import BasicDataFormDialog from './BasicDataFormDialog.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'

const props = defineProps<{
  open: boolean; loading: boolean; title: string; errorMessage: string; modelValue: CustomerRow
}>()
const emit = defineEmits<{ close: []; submit: [payload: CustomerRow] }>()
const model = reactive<CustomerRow>(createEmptyCustomer())
watch(() => props.modelValue, value => {
  Object.keys(model).forEach(key => delete (model as unknown as Record<string, unknown>)[key])
  Object.assign(model, createEmptyCustomer(), value)
}, {immediate: true, deep: true})

</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage" :loading="loading" :open="open"
                       :title="title" eyebrow="客户信息"
                       @close="emit('close')" @submit="emit('submit', {...model})">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="customerCode">
        <span>客户编码</span><input v-model.trim="model.customerCode" maxlength="20" required/>
      </label>
      <label class="system-dialog-field" data-column-code="customerName">
        <span>客户名称</span><input v-model.trim="model.customerName" maxlength="50" required/>
      </label>
      <label class="system-dialog-field" data-column-code="customerGrade">
        <span>客户等级</span>
        <input v-model.trim="model.customerGrade" maxlength="10" placeholder="请输入客户等级"/>
      </label>
      <label class="system-dialog-field" data-column-code="customerWeight">
        <span>客户权重</span>
        <input v-model.number="model.customerWeight" type="number" min="0" max="100" step="1"
               placeholder="请输入0～100的客户权重" :disabled="loading"/>
      </label>
      <label class="system-dialog-field" data-column-code="contactPhone">
        <span>联系方式</span><input v-model.trim="model.contactPhone" maxlength="32"/>
      </label>
      <label class="system-dialog-field" data-column-code="address">
        <span>客户地址</span><textarea v-model="model.address" maxlength="500" rows="3"/>
      </label>
      <label class="system-dialog-field" data-column-code="status">
        <span>数据状态</span>
        <BasicDataStatusSwitch v-model="model.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark">
        <span>备注</span><textarea v-model="model.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

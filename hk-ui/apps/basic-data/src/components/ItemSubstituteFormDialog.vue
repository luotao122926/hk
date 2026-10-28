<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {ItemRow, ItemSubstituteRow} from '@hk/core'
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ItemSubstituteRow
  items: ItemRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: ItemSubstituteRow] }>()
const localModel = reactive<ItemSubstituteRow>({
  primaryItemCode: '', substituteItemCode: '', altPriority: 1, drawQty: 1,
  dmdUsageRule: '', effectiveFrom: '', effectiveTo: '', enabledFlag: '是', subExtraCost: null,
  status: '0', remark: ''
})
const itemOptions = computed(() => props.items.map(item => ({
  value: item.itemCode, label: `${item.itemName}（${item.itemCode}）`
})))
const substituteOptions = computed(() => itemOptions.value.filter(item => item.value !== localModel.primaryItemCode))
watch(() => props.modelValue, value => Object.assign(localModel, {
  id: undefined, primaryItemCode: '', substituteItemCode: '', altPriority: 1, drawQty: 1,
  dmdUsageRule: '', effectiveFrom: '', effectiveTo: '', enabledFlag: '是', subExtraCost: null,
  status: '0', remark: '', ...value
}), {immediate: true, deep: true})

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage" :loading="loading" :open="open" :title="title"
                       eyebrow="替代料数据" @close="emit('close')" @submit="handleSubmit">
    <div class="system-dialog-grid">
      <label class="system-dialog-field" data-column-code="primaryItemCode"><span>主物料代码</span>
        <SystemSelectField v-model="localModel.primaryItemCode" :options="itemOptions" placeholder="请选择主物料"/>
      </label>
      <label class="system-dialog-field" data-column-code="substituteItemCode"><span>替代物料代码</span>
        <SystemSelectField v-model="localModel.substituteItemCode" :options="substituteOptions"
                           placeholder="请选择替代物料"/>
      </label>
      <label class="system-dialog-field" data-column-code="altPriority"><span>优先序</span>
        <input v-model.number="localModel.altPriority" max="99" min="0" step="1" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="drawQty"><span>用量比例</span>
        <input v-model="localModel.drawQty" max="99999.9999" min="0.0001" step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="dmdUsageRule"><span>需求用法编码</span>
        <input v-model.trim="localModel.dmdUsageRule" maxlength="20" placeholder="请输入需求用法编码"/>
      </label>
      <label class="system-dialog-field" data-column-code="subExtraCost"><span>替代附加成本（元/件）</span>
        <input v-model="localModel.subExtraCost" placeholder="可为空" step="0.0001" type="number"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveFrom"><span>生效日期</span>
        <SystemDatePicker v-model="localModel.effectiveFrom" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="effectiveTo"><span>失效日期</span>
        <SystemDatePicker v-model="localModel.effectiveTo" type="date"/>
      </label>
      <label class="system-dialog-field" data-column-code="enabledFlag"><span>是否启用</span>
        <SystemBooleanSwitch v-model="localModel.enabledFlag" active-value="是" inactive-value="否"/>
      </label>
      <label class="system-dialog-field" data-column-code="status"><span>状态</span>
        <BasicDataStatusSwitch v-model="localModel.status"/>
      </label>
      <label class="system-dialog-field" data-column-code="remark"><span>备注</span>
        <textarea v-model="localModel.remark" maxlength="500" rows="3"/>
      </label>
    </div>
  </BasicDataFormDialog>
</template>

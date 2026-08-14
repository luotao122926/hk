<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {DataSourceConfigRow, TenantRow} from '@hk/core'
import SystemDialog from './SystemDialog.vue'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  optionsLoading: boolean
  errorMessage: string
  title: string
  modelValue: TenantRow
  dataSourceOptions: DataSourceConfigRow[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: TenantRow]
}>()

const localModel = reactive<TenantRow>({
  tenantId: undefined,
  tenantCode: '',
  tenantName: '',
  dataSourceKey: '',
  orderNum: 0,
  status: '0',
  remark: ''
})

const dataSourceSelectOptions = computed(() => props.dataSourceOptions.map((item) => ({
  value: item.dataSourceKey,
  label: item.dataSourceKey
})))

const statusOptions = [
  {value: '0', label: '启用'},
  {value: '1', label: '停用'}
]

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        tenantId: undefined,
        tenantCode: '',
        tenantName: '',
        dataSourceKey: '',
        orderNum: 0,
        status: '0',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <SystemDialog
      :loading="loading"
      :open="open"
      :title="title"
      eyebrow="租户管理"
      width="min(720px, 100%)"
      @close="emit('close')"
      @submit="handleSubmit"
  >
      <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>租户编码</span>
          <input v-model="localModel.tenantCode" class="system-input" placeholder="请输入租户编码" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>租户名称</span>
          <input v-model="localModel.tenantName" class="system-input" placeholder="请输入租户名称" type="text"/>
        </label>

        <label class="system-dialog-field system-dialog-field--full">
          <span>数据源键</span>
          <SystemSelectField
              v-model="localModel.dataSourceKey"
              :disabled="optionsLoading"
              :options="dataSourceSelectOptions"
              :placeholder="optionsLoading ? '数据源加载中...' : '请选择数据源键'"
          />
        </label>

        <label class="system-dialog-field">
          <span>显示顺序</span>
          <input v-model="localModel.orderNum" class="system-input" min="0" placeholder="请输入显示顺序" type="number"/>
        </label>

        <label class="system-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="localModel.status" :options="statusOptions" placeholder="请选择状态"/>
        </label>

        <label class="system-dialog-field system-dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" class="system-textarea" placeholder="请输入备注" rows="3"/>
        </label>
      </div>
  </SystemDialog>
</template>

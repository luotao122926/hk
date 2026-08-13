<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {DataSourceConfigRow, TenantRow} from '@hk/core'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  optionsLoading: boolean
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
  label: `${item.dataSourceKey}（${item.databaseType || '未知类型'}）`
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
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">租户管理</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>租户编码</span>
          <input v-model="localModel.tenantCode" placeholder="请输入租户编码" type="text"/>
        </label>

        <label class="dialog-field">
          <span>租户名称</span>
          <input v-model="localModel.tenantName" placeholder="请输入租户名称" type="text"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>数据源键</span>
          <SystemSelectField
              v-model="localModel.dataSourceKey"
              :disabled="optionsLoading"
              :options="dataSourceSelectOptions"
              :placeholder="optionsLoading ? '数据源加载中...' : '请选择数据源键'"
          />
        </label>

        <label class="dialog-field">
          <span>显示顺序</span>
          <input v-model="localModel.orderNum" min="0" placeholder="请输入显示顺序" type="number"/>
        </label>

        <label class="dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="localModel.status" :options="statusOptions" placeholder="请选择状态"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" placeholder="请输入备注" rows="3"/>
        </label>
      </div>

      <footer class="dialog-footer">
        <button class="dialog-btn dialog-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="dialog-btn" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {DataSourceConfigRow} from '@hk/core'
import SystemDialog from './SystemDialog.vue'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  errorMessage: string
  title: string
  modelValue: DataSourceConfigRow
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: DataSourceConfigRow]
}>()

const localModel = reactive<DataSourceConfigRow>({
  id: undefined,
  dataSourceKey: '',
  url: '',
  username: '',
  password: '',
  driverClassName: 'com.mysql.cj.jdbc.Driver',
  minIdle: 1,
  maxActive: 20,
  maxWait: 60000,
  status: '0',
  remark: ''
})

const statusOptions = [
  {value: '0', label: '启用'},
  {value: '1', label: '停用'}
]

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        id: undefined,
        dataSourceKey: '',
        url: '',
        username: '',
        driverClassName: 'com.mysql.cj.jdbc.Driver',
        minIdle: 1,
        maxActive: 20,
        maxWait: 60000,
        status: '0',
        remark: '',
        ...value,
        password: ''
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
      eyebrow="数据源配置"
      width="min(820px, 100%)"
      @close="emit('close')"
      @submit="handleSubmit"
  >
    <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
    <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>数据源键</span>
          <input v-model="localModel.dataSourceKey" class="system-input" placeholder="例如 tenant:demo" type="text"/>
        </label>

        <label class="system-dialog-field system-dialog-field--full">
          <span>JDBC 连接地址</span>
          <input v-model="localModel.url" class="system-input" placeholder="请输入 JDBC 连接地址" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>数据库用户名</span>
          <input v-model="localModel.username" class="system-input" autocomplete="off" placeholder="请输入用户名" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>数据库密码</span>
          <input v-model="localModel.password" class="system-input" autocomplete="new-password" placeholder="编辑时留空表示不修改" type="password"/>
        </label>

        <label class="system-dialog-field system-dialog-field--full">
          <span>驱动类名</span>
          <input v-model="localModel.driverClassName" class="system-input" placeholder="请输入驱动类名" type="text"/>
        </label>

        <label class="system-dialog-field">
          <span>最小空闲连接数</span>
          <input v-model="localModel.minIdle" class="system-input" min="0" placeholder="1" type="number"/>
        </label>

        <label class="system-dialog-field">
          <span>最大活动连接数</span>
          <input v-model="localModel.maxActive" class="system-input" min="1" placeholder="20" type="number"/>
        </label>

        <label class="system-dialog-field">
          <span>最大等待时间</span>
          <input v-model="localModel.maxWait" class="system-input" min="0" placeholder="60000" type="number"/>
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

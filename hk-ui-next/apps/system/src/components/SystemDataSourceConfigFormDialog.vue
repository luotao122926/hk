<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {DataSourceConfigRow} from '@hk/core'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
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
  databaseType: 'mysql',
  url: '',
  username: '',
  password: '',
  driverClassName: 'com.mysql.cj.jdbc.Driver',
  minIdle: 1,
  maxActive: 20,
  maxWait: 60000,
  validationQuery: 'SELECT 1',
  status: '0',
  remark: ''
})

const databaseTypeOptions = [
  {value: 'mysql', label: 'MySQL'},
  {value: 'postgresql', label: 'PostgreSQL'},
  {value: 'oracle', label: 'Oracle'}
]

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
        databaseType: 'mysql',
        url: '',
        username: '',
        driverClassName: 'com.mysql.cj.jdbc.Driver',
        minIdle: 1,
        maxActive: 20,
        maxWait: 60000,
        validationQuery: 'SELECT 1',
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
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">数据源配置</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>数据源键</span>
          <input v-model="localModel.dataSourceKey" placeholder="例如 tenant:demo" type="text"/>
        </label>

        <label class="dialog-field">
          <span>数据库类型</span>
          <SystemSelectField v-model="localModel.databaseType" :options="databaseTypeOptions" placeholder="请选择数据库类型"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>JDBC 连接地址</span>
          <input v-model="localModel.url" placeholder="请输入 JDBC 连接地址" type="text"/>
        </label>

        <label class="dialog-field">
          <span>数据库用户名</span>
          <input v-model="localModel.username" autocomplete="off" placeholder="请输入用户名" type="text"/>
        </label>

        <label class="dialog-field">
          <span>数据库密码</span>
          <input v-model="localModel.password" autocomplete="new-password" placeholder="编辑时留空表示不修改" type="password"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>驱动类名</span>
          <input v-model="localModel.driverClassName" placeholder="请输入驱动类名" type="text"/>
        </label>

        <label class="dialog-field">
          <span>最小空闲连接数</span>
          <input v-model="localModel.minIdle" min="0" placeholder="1" type="number"/>
        </label>

        <label class="dialog-field">
          <span>最大活动连接数</span>
          <input v-model="localModel.maxActive" min="1" placeholder="20" type="number"/>
        </label>

        <label class="dialog-field">
          <span>最大等待时间</span>
          <input v-model="localModel.maxWait" min="0" placeholder="60000" type="number"/>
        </label>

        <label class="dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="localModel.status" :options="statusOptions" placeholder="请选择状态"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>连接校验 SQL</span>
          <input v-model="localModel.validationQuery" placeholder="SELECT 1" type="text"/>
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

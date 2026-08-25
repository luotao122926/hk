<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {OrganizationRow, WarehouseRow} from '@hk/core'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: WarehouseRow
  organizations: OrganizationRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: WarehouseRow] }>()
const localModel = reactive<WarehouseRow>({
  warehouseCode: '', warehouseName: '', orgId: undefined, orgCode: '', orgName: '',
  warehouseAddress: '', status: '0', remark: ''
})
const organizationSelectOptions = computed(() => props.organizations.map(organization => ({
  value: organization.id || 0,
  label: `${organization.orgName}（${organization.orgCode}）`
})))

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined,
      warehouseCode: '',
      warehouseName: '',
      orgId: undefined,
      orgCode: '',
      orgName: '',
      warehouseAddress: '',
      status: '0',
      remark: '',
      ...value
    }),
    {immediate: true, deep: true}
)

function handleOrganizationChange(value?: string | number | Array<string | number> | null) {
  localModel.orgId = value == null || Array.isArray(value) ? undefined : Number(value)
  const organization = props.organizations.find(option => option.id === localModel.orgId)
  localModel.orgCode = organization?.orgCode || ''
  localModel.orgName = organization?.orgName || ''
}

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="warehouse-dialog-mask" role="presentation">
    <section aria-modal="true" class="warehouse-dialog" role="dialog">
      <header class="warehouse-dialog__header">
        <div><span>仓库资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="warehouse-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="warehouse-dialog__body">
        <p v-if="errorMessage" class="warehouse-dialog__error">{{ errorMessage }}</p>
        <div class="warehouse-dialog__grid">
          <label><span>仓库代码</span><input v-model.trim="localModel.warehouseCode" maxlength="64"
                                             placeholder="请输入仓库代码"/></label>
          <label><span>仓库名称</span><input v-model.trim="localModel.warehouseName" maxlength="100"
                                             placeholder="请输入仓库名称"/></label>
          <label>
            <span>所属组织</span>
            <SystemSelectField :model-value="localModel.orgId" :options="organizationSelectOptions"
                               placeholder="请选择所属组织" @update:model-value="handleOrganizationChange"/>
          </label>
          <label><span>组织代码</span><input :value="localModel.orgCode" disabled/></label>
          <label class="warehouse-dialog__full"><span>仓库地址</span><input v-model.trim="localModel.warehouseAddress"
                                                                            maxlength="255"
                                                                            placeholder="请输入仓库地址"/></label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="warehouse-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                           placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="warehouse-dialog__footer">
        <button class="warehouse-btn warehouse-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="warehouse-btn warehouse-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.warehouse-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.warehouse-dialog {
  width: min(760px, 100%);
  max-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2);
}

.warehouse-dialog__header, .warehouse-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.warehouse-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.warehouse-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.warehouse-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.warehouse-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.warehouse-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.warehouse-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.warehouse-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.warehouse-dialog__grid input, .warehouse-dialog__grid select, .warehouse-dialog__grid textarea {
  width: 100%;
  min-height: 42px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 9px 12px;
  background: #fff;
  color: #0f172a;
  font: inherit;
  font-weight: 500;
  outline: none;
}

.warehouse-dialog__grid input:focus, .warehouse-dialog__grid select:focus, .warehouse-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.warehouse-dialog__grid input:disabled {
  background: #f8fafc;
  color: #64748b;
}

.warehouse-dialog__full {
  grid-column: 1 / -1;
}

.warehouse-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.warehouse-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.warehouse-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.warehouse-btn--ghost {
  background: #fff;
  color: #334155;
}

.warehouse-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.warehouse-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .warehouse-dialog__grid {
    grid-template-columns: 1fr;
  }

  .warehouse-dialog__full {
    grid-column: auto;
  }
}
</style>

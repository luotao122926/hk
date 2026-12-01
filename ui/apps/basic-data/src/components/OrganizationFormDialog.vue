<script lang="ts" setup>
import {computed, reactive, ref, watch} from 'vue'
import {getCommonEnumOptions, showError, type LabelValue, type OrganizationRow} from 'core'
import {runtimeEnv} from 'config/runtime'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue'
import BasicDataFormDialog from './BasicDataFormDialog.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: OrganizationRow
  options: OrganizationRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: OrganizationRow] }>()
const localModel = reactive<OrganizationRow>({
  orgCode: '',
  orgName: '',
  orgType: '',
  parentOrgCode: '',
  orgLevel: 1,
  status: '0',
  remark: ''
})
const typeOptions = ref<LabelValue<string>[]>([])
watch(() => props.open, async open => {
  if (!open || typeOptions.value.length) return
  try {
    typeOptions.value = await getCommonEnumOptions('OrganizationType', runtimeEnv.prefixes.basicData)
  } catch (error) {
    void showError(error instanceof Error ? error.message : '加载组织类型失败')
  }
}, {immediate: true})
const parentOptions = computed(() => props.options.filter(option => option.id !== localModel.id))
const parentSelectOptions = computed(() => [
  {value: '', label: '根组织'},
  ...parentOptions.value.map(option => ({value: option.orgCode, label: `${option.orgName}（${option.orgCode}）`}))
])

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, orgCode: '', orgName: '', orgType: '', parentId: 0, status: '0', remark: '', ...value
    }),
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <BasicDataFormDialog :error-message="errorMessage" :loading="loading" :open="open" :title="title"
                       eyebrow="组织资料" @close="emit('close')" @submit="handleSubmit">
    <div class="organization-dialog__grid system-dialog-grid">
      <label data-column-code="orgCode"><span>组织代码</span><input v-model.trim="localModel.orgCode" maxlength="20"
                                                                    placeholder="请输入组织代码"/></label>
      <label data-column-code="orgName"><span>组织名称</span><input v-model.trim="localModel.orgName" maxlength="50"
                                                                    placeholder="请输入组织名称"/></label>
      <label data-column-code="orgType"><span>组织类型</span>
        <SystemSelectField v-model="localModel.orgType" :options="typeOptions" :disabled="loading"/>
      </label>
      <label data-column-code="parentOrgCode">
        <span>上级组织</span>
        <SystemSelectField v-model="localModel.parentOrgCode" :clearable="false" :options="parentSelectOptions"/>
      </label>
      <label data-column-code="orgLevel"><span>层级</span>
        <input v-model.number="localModel.orgLevel" max="99" min="1" step="1" type="number"/>
      </label>
      <label><span>状态</span>
        <BasicDataStatusSwitch v-model="localModel.status"/>
      </label>
      <label class="organization-dialog__full"><span>备注</span><textarea v-model="localModel.remark"
                                                                          maxlength="500" placeholder="请输入备注"
                                                                          rows="3"/></label>
    </div>
  </BasicDataFormDialog>
</template>

<style scoped>
.organization-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.organization-dialog {
  width: min(700px, 100%);
  max-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2);
}

.organization-dialog__header, .organization-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.organization-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.organization-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.organization-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.organization-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.organization-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.organization-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.organization-dialog__grid label {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.organization-dialog__grid input, .organization-dialog__grid select, .organization-dialog__grid textarea {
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

.organization-dialog__grid input:focus, .organization-dialog__grid select:focus, .organization-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.organization-dialog__full {
  grid-column: 1 / -1;
}

.organization-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.organization-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.organization-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.organization-btn--ghost {
  background: #fff;
  color: #334155;
}

.organization-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.organization-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .organization-dialog__grid {
    grid-template-columns: 1fr;
  }

  .organization-dialog__full {
    grid-column: auto;
  }
}
</style>

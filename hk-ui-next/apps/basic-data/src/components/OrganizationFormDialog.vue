<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {OrganizationRow} from '@hk/core'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: OrganizationRow
  options: OrganizationRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: OrganizationRow] }>()
const localModel = reactive<OrganizationRow>({orgCode: '', orgName: '', parentId: 0, status: '0', remark: ''})
const parentOptions = computed(() => props.options.filter(option => option.id !== localModel.id))
const parentSelectOptions = computed(() => [
  {value: 0, label: '根组织'},
  ...parentOptions.value.map(option => ({value: option.id || 0, label: `${option.orgName}（${option.orgCode}）`}))
])

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined, orgCode: '', orgName: '', parentId: 0, status: '0', remark: '', ...value
    }),
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="organization-dialog-mask" role="presentation">
    <section aria-modal="true" class="organization-dialog" role="dialog">
      <header class="organization-dialog__header">
        <div><span>组织资料</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="organization-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="organization-dialog__body">
        <p v-if="errorMessage" class="organization-dialog__error">{{ errorMessage }}</p>
        <div class="organization-dialog__grid">
          <label><span>组织代码</span><input v-model.trim="localModel.orgCode" maxlength="64"
                                             placeholder="请输入组织代码"/></label>
          <label><span>组织名称</span><input v-model.trim="localModel.orgName" maxlength="100"
                                             placeholder="请输入组织名称"/></label>
          <label>
            <span>上级组织</span>
            <SystemSelectField v-model="localModel.parentId" :clearable="false" :options="parentSelectOptions"/>
          </label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="organization-dialog__full"><span>备注</span><textarea v-model="localModel.remark"
                                                                              maxlength="500" placeholder="请输入备注"
                                                                              rows="3"/></label>
        </div>
      </div>
      <footer class="organization-dialog__footer">
        <button class="organization-btn organization-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="organization-btn organization-btn--primary" type="button"
                @click="handleSubmit">{{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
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

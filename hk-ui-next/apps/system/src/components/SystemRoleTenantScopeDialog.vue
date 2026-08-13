<script setup lang="ts">
import {computed, reactive, watch} from 'vue'
import type {RoleRow, TenantOption} from '@hk/core'
import SystemDialog from './SystemDialog.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  modelValue: RoleRow
  tenantOptions: TenantOption[]
  errorMessage: string
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: Pick<RoleRow, 'roleId' | 'tenantIds'>]
}>()

const form = reactive<Pick<RoleRow, 'roleId' | 'roleName' | 'roleKey' | 'tenantIds'>>({
  roleId: undefined,
  roleName: '',
  roleKey: '',
  tenantIds: []
})

watch(
    () => props.modelValue,
    (value) => {
      form.roleId = value.roleId
      form.roleName = value.roleName || ''
      form.roleKey = value.roleKey || ''
      form.tenantIds = Array.isArray(value.tenantIds) ? [...value.tenantIds] : []
    },
    {immediate: true, deep: true}
)

const selectedTenantIds = computed(() => new Set((form.tenantIds || []).map(String)))
const enabledTenantIds = computed(() => props.tenantOptions
    .filter((tenant) => tenant.status === '0')
    .map((tenant) => tenant.tenantId))
const allEnabledSelected = computed(() => enabledTenantIds.value.length > 0
    && enabledTenantIds.value.every((tenantId) => selectedTenantIds.value.has(String(tenantId))))

function toggleTenant(tenantId: string | number, checked: boolean) {
  const ids = form.tenantIds || []
  form.tenantIds = checked
      ? [...ids.filter((id) => String(id) !== String(tenantId)), tenantId]
      : ids.filter((id) => String(id) !== String(tenantId))
}

function toggleAll(checked: boolean) {
  const disabledSelected = (form.tenantIds || []).filter((tenantId) => {
    const tenant = props.tenantOptions.find((item) => String(item.tenantId) === String(tenantId))
    return tenant?.status !== '0'
  })
  form.tenantIds = checked ? [...disabledSelected, ...enabledTenantIds.value] : disabledSelected
}

function submit() {
  emit('submit', {
    roleId: form.roleId,
    tenantIds: [...(form.tenantIds || [])]
  })
}
</script>

<template>
  <SystemDialog
      :loading="loading"
      :open="open"
      confirm-text="保存租户权限"
      eyebrow="角色管理"
      title="租户权限"
      width="min(680px, 100%)"
      @close="emit('close')"
      @submit="submit"
  >
    <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>

    <section class="system-dialog-section">
      <p class="system-dialog-section-label">角色信息</p>
      <div class="system-dialog-grid">
        <label class="system-dialog-field">
          <span>角色名称</span>
          <input :value="form.roleName" class="system-input" disabled type="text" />
        </label>
        <label class="system-dialog-field">
          <span>权限字符</span>
          <input :value="form.roleKey" class="system-input" disabled type="text" />
        </label>
      </div>
    </section>

    <section class="system-dialog-section">
      <div class="tenant-scope-heading">
        <p class="system-dialog-section-label">可访问租户</p>
        <label class="tenant-scope-all">
          <input
              :checked="allEnabledSelected"
              :disabled="!enabledTenantIds.length"
              type="checkbox"
              @change="toggleAll(($event.target as HTMLInputElement).checked)"
          />
          <span>全选启用租户</span>
        </label>
      </div>

      <div v-if="tenantOptions.length" class="tenant-scope-list">
        <label v-for="tenant in tenantOptions" :key="tenant.tenantId" class="tenant-scope-item">
          <input
              :checked="selectedTenantIds.has(String(tenant.tenantId))"
              :disabled="tenant.status !== '0' && !selectedTenantIds.has(String(tenant.tenantId))"
              type="checkbox"
              @change="toggleTenant(tenant.tenantId, ($event.target as HTMLInputElement).checked)"
          />
          <span class="tenant-scope-item__content">
            <strong>{{ tenant.tenantName }}</strong>
            <small>{{ tenant.tenantCode }}</small>
          </span>
          <span :class="tenant.status === '0' ? 'is-enabled' : 'is-disabled'" class="tenant-scope-status">
            {{ tenant.status === '0' ? '启用' : '停用' }}
          </span>
        </label>
      </div>
      <div v-else class="tenant-scope-empty">暂无可授权租户</div>
    </section>
  </SystemDialog>
</template>

<style scoped>
.tenant-scope-heading,
.tenant-scope-item,
.tenant-scope-all {
  display: flex;
  align-items: center;
}

.tenant-scope-heading {
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.tenant-scope-heading .system-dialog-section-label {
  margin: 0;
}

.tenant-scope-all {
  gap: 7px;
  color: #38566d;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.tenant-scope-all input,
.tenant-scope-item input {
  width: 16px;
  height: 16px;
  accent-color: #0099cc;
}

.tenant-scope-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.tenant-scope-item {
  min-width: 0;
  min-height: 58px;
  gap: 10px;
  padding: 10px 12px;
  border: 1px solid #d6e4ee;
  border-radius: 8px;
  background: #fbfdff;
  cursor: pointer;
}

.tenant-scope-item:hover {
  border-color: #70bfdd;
  background: #f2faff;
}

.tenant-scope-item__content {
  min-width: 0;
  flex: 1;
  display: grid;
  gap: 3px;
}

.tenant-scope-item__content strong,
.tenant-scope-item__content small {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tenant-scope-item__content strong {
  color: #16324a;
  font-size: 14px;
}

.tenant-scope-item__content small {
  color: #7890a4;
  font-size: 12px;
}

.tenant-scope-status {
  flex: none;
  font-size: 12px;
  font-weight: 700;
}

.tenant-scope-status.is-enabled {
  color: #15803d;
}

.tenant-scope-status.is-disabled {
  color: #b91c1c;
}

.tenant-scope-empty {
  min-height: 100px;
  display: grid;
  place-items: center;
  border: 1px dashed #c9dbe9;
  border-radius: 8px;
  color: #7890a4;
  font-size: 13px;
}

@media (max-width: 620px) {
  .tenant-scope-list {
    grid-template-columns: 1fr;
  }
}
</style>

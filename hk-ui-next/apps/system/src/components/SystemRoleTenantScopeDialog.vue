<script lang="ts" setup>
import {computed, reactive, shallowRef, watch} from 'vue'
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
const tenantSearch = shallowRef('')

watch(
    () => props.modelValue,
    (value) => {
      form.roleId = value.roleId
      form.roleName = value.roleName || ''
      form.roleKey = value.roleKey || ''
      form.tenantIds = Array.isArray(value.tenantIds) ? [...value.tenantIds] : []
      tenantSearch.value = ''
    },
    {immediate: true, deep: true}
)

const selectedTenantIds = computed(() => new Set((form.tenantIds || []).map(String)))
const selectedTenantCount = computed(() => form.tenantIds?.length || 0)
const enabledTenantIds = computed(() => props.tenantOptions
    .filter((tenant) => tenant.status === '0')
    .map((tenant) => tenant.tenantId))
const allEnabledSelected = computed(() => enabledTenantIds.value.length > 0
    && enabledTenantIds.value.every((tenantId) => selectedTenantIds.value.has(String(tenantId))))
const filteredTenantOptions = computed(() => {
  const keyword = tenantSearch.value.trim().toLowerCase()
  if (!keyword) {
    return props.tenantOptions
  }
  return props.tenantOptions.filter((tenant) =>
      `${tenant.tenantName || ''} ${tenant.tenantCode || ''}`.toLowerCase().includes(keyword)
  )
})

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
      confirm-text="保存分配"
      eyebrow="角色管理"
      title="分配租户"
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
          <input :value="form.roleName" class="system-input" disabled type="text"/>
        </label>
        <label class="system-dialog-field">
          <span>权限字符</span>
          <input :value="form.roleKey" class="system-input" disabled type="text"/>
        </label>
      </div>
    </section>

    <section class="system-dialog-section">
      <div class="tenant-scope-heading">
        <p class="system-dialog-section-label">可访问租户 <span class="tenant-scope-count">已选择 {{
            selectedTenantCount
          }} 个</span></p>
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

      <label class="tenant-scope-search">
        <span class="sr-only">搜索租户</span>
        <input v-model="tenantSearch" class="system-input" placeholder="搜索租户名称或编码" type="search"/>
      </label>

      <div v-if="filteredTenantOptions.length" class="tenant-scope-list">
        <label
            v-for="tenant in filteredTenantOptions"
            :key="tenant.tenantId"
            :class="{'is-unavailable': tenant.status !== '0' && !selectedTenantIds.has(String(tenant.tenantId))}"
            class="tenant-scope-item"
        >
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
      <div v-else-if="tenantOptions.length" class="tenant-scope-empty">没有匹配的租户</div>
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

.tenant-scope-count {
  margin-left: 6px;
  color: #0099cc;
  font-size: 12px;
  font-weight: 700;
}

.tenant-scope-search {
  display: block;
  margin-bottom: 12px;
}

.tenant-scope-search .system-input {
  width: 100%;
  box-sizing: border-box;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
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
  max-height: 320px;
  padding: 2px 4px 4px 0;
  overflow-y: auto;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  scrollbar-width: thin;
  scrollbar-color: #a9c8dc transparent;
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

.tenant-scope-item.is-unavailable {
  cursor: not-allowed;
  opacity: 0.62;
}

.tenant-scope-item.is-unavailable:hover {
  border-color: #d6e4ee;
  background: #fbfdff;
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

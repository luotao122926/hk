<script setup lang="ts">
import { computed, reactive, watch } from 'vue'
import type { SystemModuleRow, TreeNode } from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: SystemModuleRow
  menuOptions: TreeNode[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: SystemModuleRow]
}>()

const form = reactive<SystemModuleRow>({
  systemId: undefined,
  systemCode: '',
  systemName: '',
  icon: '',
  path: '',
  orderNum: 0,
  status: '0',
  menuIds: [],
  remark: ''
})

watch(
  () => props.modelValue,
  (value) => {
    Object.assign(form, {
      systemId: undefined,
      systemCode: '',
      systemName: '',
      icon: '',
      path: '',
      orderNum: 0,
      status: '0',
      menuIds: [],
      remark: '',
      ...value
    })
    form.menuIds = Array.isArray(value.menuIds) ? [...value.menuIds] : []
  },
  { immediate: true, deep: true }
)

const flattenedMenus = computed(() => {
  const items: Array<{ id: string | number; label: string }> = []
  function walk(nodes: TreeNode[], prefix = '') {
    nodes.forEach((node) => {
      const label = prefix ? `${prefix} / ${node.label}` : node.label
      items.push({ id: node.id, label })
      if (node.children?.length) {
        walk(node.children, label)
      }
    })
  }
  walk(props.menuOptions)
  return items
})

function toggleMenu(menuId: string | number, checked: boolean) {
  const selected = new Set(form.menuIds || [])
  if (checked) {
    selected.add(menuId)
  } else {
    selected.delete(menuId)
  }
  form.menuIds = [...selected]
}

function handleSubmit() {
  emit('submit', {
    ...form,
    systemCode: form.systemCode.trim(),
    systemName: form.systemName.trim(),
    icon: form.icon?.trim(),
    path: form.path?.trim(),
    remark: form.remark?.trim(),
    menuIds: [...(form.menuIds || [])]
  })
}
</script>

<template>
  <div v-if="open" class="module-dialog-mask" @click.self="emit('close')">
    <section class="module-dialog-panel">
      <header class="module-dialog-header">
        <div>
          <p class="module-dialog-eyebrow">系统模块管理</p>
          <h2>{{ title }}</h2>
        </div>
        <button class="module-dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="module-dialog-grid">
        <label class="module-dialog-field">
          <span>系统编码</span>
          <input v-model="form.systemCode" type="text" maxlength="64" placeholder="请输入系统编码" />
        </label>
        <label class="module-dialog-field">
          <span>系统名称</span>
          <input v-model="form.systemName" type="text" maxlength="100" placeholder="请输入系统名称" />
        </label>
        <label class="module-dialog-field">
          <span>系统图标</span>
          <input v-model="form.icon" type="text" maxlength="100" placeholder="请输入图标标识" />
        </label>
        <label class="module-dialog-field">
          <span>路由路径</span>
          <input v-model="form.path" type="text" maxlength="255" placeholder="例如 /system" />
        </label>
        <label class="module-dialog-field">
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" type="number" min="0" />
        </label>
        <label class="module-dialog-field">
          <span>状态</span>
          <select v-model="form.status">
            <option value="0">正常</option>
            <option value="1">停用</option>
          </select>
        </label>

        <fieldset class="module-menu-field">
          <legend>关联菜单</legend>
          <div class="module-menu-options">
            <label v-for="menu in flattenedMenus" :key="menu.id" class="module-menu-option">
              <input
                type="checkbox"
                :checked="form.menuIds?.includes(menu.id)"
                @change="toggleMenu(menu.id, ($event.target as HTMLInputElement).checked)"
              />
              <span>{{ menu.label }}</span>
            </label>
            <p v-if="!flattenedMenus.length" class="module-menu-empty">暂无可关联菜单</p>
          </div>
        </fieldset>

        <label class="module-dialog-field module-dialog-field--full">
          <span>备注</span>
          <textarea v-model="form.remark" rows="4" maxlength="500" placeholder="请输入备注"></textarea>
        </label>
      </div>

      <footer class="module-dialog-actions">
        <button class="module-dialog-cancel" type="button" @click="emit('close')">取消</button>
        <button class="module-dialog-submit" type="button" :disabled="loading" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.module-dialog-mask { position: fixed; inset: 0; z-index: 56; display: grid; place-items: center; padding: 24px; background: rgba(15, 23, 42, 0.42); }
.module-dialog-panel { width: min(860px, 100%); max-height: calc(100vh - 48px); overflow-y: auto; padding: 28px; border-radius: 20px; background: #fff; box-shadow: 0 30px 80px rgba(15, 23, 42, 0.18); }
.module-dialog-header, .module-dialog-actions { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.module-dialog-header h2 { margin: 0; font-size: 24px; }
.module-dialog-eyebrow { margin: 0 0 8px; color: #64748b; font-size: 12px; font-weight: 700; }
.module-dialog-grid { margin-top: 24px; display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; }
.module-dialog-field { display: grid; gap: 8px; }
.module-dialog-field--full, .module-menu-field { grid-column: 1 / -1; }
.module-dialog-field span, .module-menu-field legend { color: #334155; font-size: 13px; font-weight: 700; }
.module-dialog-field input, .module-dialog-field select, .module-dialog-field textarea { width: 100%; border: 1px solid rgba(148, 163, 184, 0.35); border-radius: 8px; padding: 10px 12px; background: #fff; font: inherit; }
.module-menu-field { min-width: 0; margin: 0; padding: 0; border: 0; }
.module-menu-options { max-height: 240px; margin-top: 8px; overflow-y: auto; display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px 16px; padding: 12px; border: 1px solid rgba(148, 163, 184, 0.3); border-radius: 8px; }
.module-menu-option { min-width: 0; display: flex; align-items: flex-start; gap: 8px; color: #475569; font-size: 13px; }
.module-menu-option input { margin-top: 2px; }
.module-menu-option span { min-width: 0; overflow-wrap: anywhere; }
.module-menu-empty { grid-column: 1 / -1; margin: 0; color: #64748b; text-align: center; }
.module-dialog-actions { margin-top: 24px; justify-content: flex-end; }
.module-dialog-close, .module-dialog-cancel, .module-dialog-submit { border: 0; border-radius: 8px; padding: 0 16px; cursor: pointer; }
.module-dialog-close, .module-dialog-cancel { background: #e2e8f0; color: #0f172a; }
.module-dialog-submit { background: #2563eb; color: #fff; font-weight: 700; }
.module-dialog-submit:disabled { opacity: 0.65; cursor: not-allowed; }
@media (max-width: 760px) { .module-dialog-grid, .module-menu-options { grid-template-columns: 1fr; } }
</style>

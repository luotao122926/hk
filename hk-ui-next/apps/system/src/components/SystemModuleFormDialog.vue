<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {reactive, watch} from 'vue'
import type {SystemModuleRow, TreeNode} from '@hk/core'
import SystemMenuTreeList from './SystemMenuTreeList.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: SystemModuleRow
  menuOptions: TreeNode[]
  checkedKeys: Array<string | number>
  readonlyTree?: boolean
  errorMessage?: string
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: SystemModuleRow]
}>()

const form = reactive<SystemModuleRow>({
  systemId: undefined,
  systemCode: '',
  systemName: '',
  systemType: '1',
  icon: '',
  path: '',
  orderNum: 0,
  status: '0',
  menuIds: [],
  remark: ''
})
const localCheckedKeys = reactive<string[]>([])

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(form, {
        systemId: undefined,
        systemCode: '',
        systemName: '',
        systemType: '1',
        icon: '',
        path: '',
        orderNum: 0,
        status: '0',
        menuIds: [],
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

watch(
    () => props.checkedKeys,
    (value) => {
      localCheckedKeys.splice(0, localCheckedKeys.length, ...value.map(String))
    },
    {immediate: true, deep: true}
)

function collectKeys(node: TreeNode, keys: string[] = []) {
  keys.push(String(node.id))
  for (const child of node.children || []) {
    collectKeys(child, keys)
  }
  return keys
}

function toggleNode(node: TreeNode, checked: boolean) {
  if (props.readonlyTree) {
    return
  }
  const next = new Set(localCheckedKeys)
  for (const key of collectKeys(node)) {
    if (checked) {
      next.add(key)
    } else {
      next.delete(key)
    }
  }
  localCheckedKeys.splice(0, localCheckedKeys.length, ...next)
}

function extractMenuIds() {
  return localCheckedKeys
      .filter((key) => key.startsWith('menu:'))
      .map((key) => key.replace(/^menu:/, ''))
}

function handleSubmit() {
  emit('submit', {
    ...form,
    systemCode: form.systemCode.trim(),
    systemName: form.systemName.trim(),
    icon: form.icon?.trim(),
    path: form.path?.trim(),
    remark: form.remark?.trim(),
    menuIds: props.readonlyTree ? [...(form.menuIds || [])] : extractMenuIds()
  })
}
</script>

<template>
  <div v-if="open" class="module-dialog-mask">
    <section class="module-dialog-panel">
      <header class="module-dialog-header">
        <div>
          <p class="module-dialog-eyebrow">系统模块管理</p>
          <h2>{{ title }}</h2>
        </div>
        <button class="module-dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <p v-if="errorMessage" class="module-dialog-error">{{ errorMessage }}</p>

      <div class="module-dialog-grid">
        <label class="module-dialog-field">
          <span>系统编码</span>
          <input v-model="form.systemCode" maxlength="64" placeholder="请输入系统编码" type="text"/>
        </label>
        <label class="module-dialog-field">
          <span>系统名称</span>
          <input v-model="form.systemName" maxlength="100" placeholder="请输入系统名称" type="text"/>
        </label>
        <label class="module-dialog-field">
          <span>系统类型</span>
          <SystemSelectField v-model="form.systemType"
                             :options="[{value:'0',label:'系统管理'},{value:'1',label:'业务平台'}]"
                             placeholder="请选择"/>
        </label>
        <label class="module-dialog-field">
          <span>系统图标</span>
          <input v-model="form.icon" maxlength="100" placeholder="请输入图标标识" type="text"/>
        </label>
        <label class="module-dialog-field">
          <span>路由路径</span>
          <input v-model="form.path" maxlength="255" placeholder="例如 /system" type="text"/>
        </label>
        <label class="module-dialog-field">
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label class="module-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'正常'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>

        <fieldset class="module-menu-field">
          <legend>资源授权树</legend>
          <div class="module-menu-list">
            <div v-if="menuOptions.length" class="module-menu-list__header">
              <span>资源名称</span>
              <span>类型</span>
              <span>状态</span>
            </div>
            <SystemMenuTreeList
                v-if="menuOptions.length"
                :checked-keys="localCheckedKeys"
                :nodes="menuOptions"
                :readonly="readonlyTree"
                @toggle="toggleNode"
            />
            <p v-else class="module-menu-empty">暂无可关联资源</p>
          </div>
        </fieldset>

        <label class="module-dialog-field module-dialog-field--full">
          <span>备注</span>
          <textarea v-model="form.remark" maxlength="500" placeholder="请输入备注" rows="4"></textarea>
        </label>
      </div>

      <footer class="module-dialog-actions">
        <button class="module-dialog-cancel" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="module-dialog-submit" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.module-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 56;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(15, 23, 42, 0.42);
}

.module-dialog-panel {
  width: min(860px, 100%);
  max-height: calc(100vh - 48px);
  overflow-y: auto;
  padding: 28px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.18);
}

.module-dialog-error {
  margin: 14px 24px 0;
  padding: 10px 12px;
  border: 1px solid #ffd4db;
  border-radius: 9px;
  background: #fff6f7;
  color: #c0364e;
  font-size: 13px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.module-dialog-header, .module-dialog-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.module-dialog-header h2 {
  margin: 0;
  font-size: 24px;
}

.module-dialog-eyebrow {
  margin: 0 0 8px;
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
}

.module-dialog-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.module-dialog-field {
  display: grid;
  gap: 8px;
}

.module-dialog-field--full, .module-menu-field {
  grid-column: 1 / -1;
}

.module-dialog-field span, .module-menu-field legend {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.module-dialog-field input, .module-dialog-field select, .module-dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  padding: 10px 12px;
  background: #fff;
  font: inherit;
}

.module-menu-field {
  min-width: 0;
  margin: 0;
  padding: 0;
  border: 0;
}

.module-menu-list {
  max-height: 320px;
  margin-top: 8px;
  overflow-y: auto;
  border: 1px solid rgba(148, 163, 184, 0.3);
  border-radius: 6px;
}

.module-menu-list__header {
  min-height: 38px;
  display: grid;
  grid-template-columns: minmax(180px, 1fr) 72px 82px;
  align-items: center;
  gap: 8px;
  padding: 0 10px 0 46px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.24);
  background: #f1f5f9;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.module-menu-empty {
  margin: 0;
  padding: 28px 16px;
  color: #64748b;
  text-align: center;
}

.module-dialog-actions {
  margin-top: 24px;
  justify-content: flex-end;
}

.module-dialog-close, .module-dialog-cancel, .module-dialog-submit {
  border: 0;
  border-radius: 8px;
  padding: 0 16px;
  cursor: pointer;
}

.module-dialog-close, .module-dialog-cancel {
  background: #e2e8f0;
  color: #0f172a;
}

.module-dialog-submit {
  background: #2563eb;
  color: #fff;
  font-weight: 700;
}

.module-dialog-submit:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

@media (max-width: 760px) {
  .module-dialog-grid {
    grid-template-columns: 1fr;
  }
}
</style>

<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemMenuTreeList from './SystemMenuTreeList.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'
import SystemButton from './SystemButton.vue'

import {reactive, watch} from 'vue'
import type {MenuMutationPayload, SystemModuleRow, TreeNode} from '@hk/core'

interface MenuOption {
  value: string | number
  label: string
}

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: MenuMutationPayload
  parentOptions: MenuOption[]
  systems: SystemModuleRow[]
  pageOptions: TreeNode[]
  pageCheckedKeys: Array<string | number>
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: MenuMutationPayload]
}>()

const localModel = reactive<MenuMutationPayload>({
  menuId: undefined,
  systemId: '',
  parentId: 0,
  menuName: '',
  icon: '',
  orderNum: 0,
  isFrame: '1',
  path: '',
  isCache: '0',
  visible: '0',
  status: '0',
  remark: ''
})
const localPageCheckedKeys = reactive<string[]>([])

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        menuId: undefined,
        systemId: '',
        parentId: 0,
        menuName: '',
        icon: '',
        orderNum: 0,
        isFrame: '1',
        path: '',
        isCache: '0',
        visible: '0',
        status: '0',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

watch(
    () => props.pageCheckedKeys,
    (value) => {
      localPageCheckedKeys.splice(0, localPageCheckedKeys.length, ...value.map(String))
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

function togglePageNode(node: TreeNode, checked: boolean) {
  const next = new Set(localPageCheckedKeys)
  for (const key of collectKeys(node)) {
    if (checked) {
      next.add(key)
    }
    else {
      next.delete(key)
    }
  }
  localPageCheckedKeys.splice(0, localPageCheckedKeys.length, ...next)
}

function extractPageIds() {
  return localPageCheckedKeys
      .filter((key) => key.startsWith('page:'))
      .map((key) => key.replace(/^page:/, ''))
}

function handleSubmit() {
  emit('submit', {
    ...localModel,
    menuName: localModel.menuName.trim(),
    path: localModel.path?.trim(),
    remark: localModel.remark?.trim(),
    pageIds: extractPageIds()
  })
}
</script>

<template>
  <div v-if="open" class="dialog-mask">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">菜单管理</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label v-if="!localModel.menuId" class="dialog-field">
          <span>所属系统</span>
          <SystemSelectField v-model="localModel.systemId" :options="systems" disabled option-label="systemName"
                             option-value="systemId" placeholder="请选择"/>
        </label>

        <label v-if="parentOptions.length" class="dialog-field">
          <span>上级菜单</span>
          <SystemSelectField v-model="localModel.parentId" :options="parentOptions" option-label="label"
                             option-value="value" placeholder="请选择"/>
        </label>

        <label class="dialog-field">
          <span>菜单名称</span>
          <input v-model="localModel.menuName" placeholder="请输入菜单名称" type="text"/>
        </label>

        <label class="dialog-field">
          <span>图标</span>
          <input v-model="localModel.icon" placeholder="请输入图标标识" type="text"/>
        </label>

        <label class="dialog-field">
          <span>显示顺序</span>
          <input v-model.number="localModel.orderNum" min="0" type="number"/>
        </label>

        <label class="dialog-field">
          <span>路由地址</span>
          <input v-model="localModel.path" placeholder="请输入路由地址" type="text"/>
        </label>

        <div class="dialog-field">
          <span>是否外链</span>
          <SystemBooleanSwitch v-model="localModel.isFrame" active-value="0" aria-label="是否外链"
                               inactive-value="1"/>
        </div>

        <label class="dialog-field">
          <span>显示状态</span>
          <SystemSelectField v-model="localModel.visible" :options="[{value:'0',label:'显示'},{value:'1',label:'隐藏'}]"
                             placeholder="请选择"/>
        </label>

        <label class="dialog-field">
          <span>菜单状态</span>
          <SystemSelectField v-model="localModel.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>

        <label class="dialog-field dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" placeholder="请输入备注" rows="3"/>
        </label>

        <fieldset class="menu-page-field">
          <legend>关联页面及子页面</legend>
          <div class="menu-page-list">
            <div v-if="pageOptions.length" class="menu-page-list__header">
              <span>资源名称</span>
              <span>类型</span>
              <span>状态</span>
            </div>
            <SystemMenuTreeList
                v-if="pageOptions.length"
                :checked-keys="localPageCheckedKeys"
                :nodes="pageOptions"
                @toggle="togglePageNode"
            />
            <p v-else class="menu-page-empty">暂无可关联页面</p>
          </div>
        </fieldset>
      </div>

      <footer class="dialog-footer">
        <SystemButton class="dialog-btn--ghost" size="dialog" variant="ghost" @click="emit('close')">取消</SystemButton>
        <SystemButton :disabled="loading" size="dialog" variant="primary" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </SystemButton>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.32);
  display: grid;
  place-items: center;
  padding: 24px;
  z-index: 50;
}

.dialog-card {
  width: min(920px, 100%);
  max-height: calc(100vh - 48px);
  overflow-y: auto;
  border-radius: 20px;
  background: #fff;
  padding: 24px;
  border: 1px solid #cde3f2;
  box-shadow: 0 22px 50px rgba(24, 72, 108, .16), 0 0 0 1px rgba(0, 153, 204, .05);
  display: grid;
  gap: 20px;
}

.dialog-header, .dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.dialog-eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #16a34a;
  font-weight: 700;
}

.dialog-header h3 {
  margin: 0;
  font-size: 24px;
}

.dialog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.dialog-field {
  display: grid;
  gap: 8px;
}

.dialog-field--full {
  grid-column: 1 / -1;
}

.menu-page-field {
  min-width: 0;
  margin: 0;
  padding: 0;
  border: 0;
  grid-column: 1 / -1;
}

.menu-page-field legend {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.menu-page-list {
  max-height: 320px;
  margin-top: 8px;
  overflow-y: auto;
  border: 1px solid rgba(148, 163, 184, 0.3);
  border-radius: 6px;
}

.menu-page-list__header {
  position: sticky;
  top: 0;
  z-index: 1;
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

.menu-page-empty {
  margin: 0;
  padding: 28px 16px;
  color: #64748b;
  text-align: center;
}

.dialog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dialog-field input, .dialog-field select, .dialog-field textarea {
  width: 100%;
  min-height: var(--system-control-height, 34px);
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 8px;
  padding: 8px 10px;
  font-size: 13px;
  font-family: inherit;
}

.dialog-field textarea {
  min-height: 86px;
  resize: vertical;
}

.dialog-btn, .dialog-close {
  border: none;
  min-height: var(--system-control-height, 34px);
  border-radius: 8px;
  padding: 0 14px;
  font-weight: 700;
  cursor: pointer;
}

.dialog-btn {
  background: #16a34a;
  color: white;
}

.dialog-btn--ghost, .dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

@media (max-width: 760px) {
  .dialog-mask {
    padding: 12px;
  }

  .dialog-card {
    max-height: calc(100vh - 24px);
    overflow: auto;
  }
}
</style>

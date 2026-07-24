<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {MenuMutationPayload, SystemModuleRow} from '@hk/core'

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
  menuType: 'M',
  icon: '',
  orderNum: 0,
  isFrame: '1',
  path: '',
  component: '',
  routeName: '',
  query: '',
  isCache: '0',
  visible: '0',
  status: '0',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        menuId: undefined,
        systemId: '',
        parentId: 0,
        menuName: '',
        menuType: 'M',
        icon: '',
        orderNum: 0,
        isFrame: '1',
        path: '',
        component: '',
        routeName: '',
        query: '',
        isCache: '0',
        visible: '0',
        status: '0',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {
    ...localModel,
    menuName: localModel.menuName.trim(),
    path: localModel.path?.trim(),
    component: localModel.component?.trim(),
    routeName: localModel.routeName?.trim(),
    remark: localModel.remark?.trim()
  })
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">菜单管理</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid">
        <label class="dialog-field">
          <span>所属系统</span>
          <select v-model="localModel.systemId" disabled>
            <option v-for="item in systems" :key="item.systemId" :value="item.systemId">
              {{ item.systemName }}
            </option>
          </select>
        </label>

        <label class="dialog-field">
          <span>上级菜单</span>
          <select v-model="localModel.parentId">
            <option v-for="option in parentOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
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

        <label class="dialog-field">
          <span>是否外链</span>
          <select v-model="localModel.isFrame">
            <option value="1">否</option>
            <option value="0">是</option>
          </select>
        </label>

        <label class="dialog-field">
          <span>显示状态</span>
          <select v-model="localModel.visible">
            <option value="0">显示</option>
            <option value="1">隐藏</option>
          </select>
        </label>

        <label class="dialog-field">
          <span>菜单状态</span>
          <select v-model="localModel.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select>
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
  border-radius: 20px;
  background: #fff;
  padding: 24px;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.24);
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

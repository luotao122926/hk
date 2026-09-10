<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'

import {computed, reactive, watch} from 'vue'
import type {PageRow, SystemModuleRow} from '@hk/core'

interface MenuOption {
  value: string | number
  label: string
}

interface ParentPageOption {
  pageId: string | number
  pageName: string
}

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: PageRow
  systems: SystemModuleRow[]
  menus: MenuOption[]
  pages: PageRow[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: PageRow]
  menuChange: [menuId: string | number | null]
}>()

const form = reactive<PageRow>({
  pageName: '',
  systemId: undefined,
  menuId: undefined,
  parentId: 0,
  orderNum: 0,
  path: '',
  component: '',
  routeName: '',
  isFrame: '1',
  isCache: '0',
  visible: '0',
  status: '0',
  icon: '',
  remark: ''
})

const parentPageOptions = computed<ParentPageOption[]>(() => {
  const excludedIds = new Set<string>()
  const currentId = form.pageId == null ? '' : String(form.pageId)

  function excludeDescendants(pageId: string) {
    if (!pageId || excludedIds.has(pageId)) return
    excludedIds.add(pageId)
    props.pages
        .filter((page) => String(page.parentId ?? 0) === pageId)
        .forEach((page) => excludeDescendants(String(page.pageId ?? '')))
  }

  excludeDescendants(currentId)
  const availablePages = props.pages.filter((page) => !excludedIds.has(String(page.pageId ?? '')))
  if (!availablePages.length) return []

  const availableIds = new Set(availablePages.map((page) => String(page.pageId ?? '')))
  const childrenByParent = new Map<string, PageRow[]>()
  availablePages.forEach((page) => {
    const parentId = String(page.parentId ?? 0)
    const siblings = childrenByParent.get(parentId) || []
    siblings.push(page)
    childrenByParent.set(parentId, siblings)
  })
  childrenByParent.forEach((siblings) => siblings.sort((a, b) => (a.orderNum ?? 0) - (b.orderNum ?? 0)))

  const result: ParentPageOption[] = [{pageId: 0, pageName: '顶级页面'}]

  function append(page: PageRow, level: number) {
    if (page.pageId == null) return
    result.push({
      pageId: page.pageId,
      pageName: `${level > 0 ? `${'\u00a0\u00a0'.repeat(level)}- ` : ''}${page.pageName}`
    })
    ;(childrenByParent.get(String(page.pageId)) || []).forEach((child) => append(child, level + 1))
  }

  availablePages
      .filter((page) => {
        const parentId = String(page.parentId ?? 0)
        return parentId === '0' || !availableIds.has(parentId)
      })
      .forEach((page) => append(page, 0))
  return result
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(form, {
        pageName: '',
        systemId: undefined,
        menuId: undefined,
        parentId: 0,
        orderNum: 0,
        path: '',
        component: '',
        routeName: '',
        isFrame: '1',
        isCache: '0',
        visible: '0',
        status: '0',
        icon: '',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleMenuChange(value: string | number | Array<string | number> | null) {
  const menuId = Array.isArray(value) ? null : value
  form.menuId = menuId ?? undefined
  form.parentId = 0
  emit('menuChange', menuId)
}

function handleSubmit() {
  emit('submit', {
    ...form,
    pageName: form.pageName.trim(),
    path: form.path.trim(),
    component: form.component?.trim(),
    routeName: form.routeName?.trim(),
    remark: form.remark?.trim()
  })
}
</script>

<template>
  <div v-if="open" class="resource-dialog-mask">
    <section class="resource-dialog resource-dialog--wide">
      <header class="resource-dialog__header">
        <div>
          <p>页面管理</p>
          <h2>{{ title }}</h2>
        </div>
        <button type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="resource-form-grid">
        <label v-if="form.pageId == null">
          <span>所属系统</span>
          <SystemSelectField v-model="form.systemId" :options="systems" disabled option-label="systemName"
                             option-value="systemId" placeholder="请选择"/>
        </label>
        <label v-if="form.pageId == null">
          <span>所属菜单</span>
          <SystemSelectField v-model="form.menuId" :disabled="menus.length === 0" :options="menus"
                             :placeholder="menus.length ? '请选择' : '当前系统暂无菜单'"
                             option-label="label" option-value="value"
                             @change="handleMenuChange"/>
        </label>
        <label v-if="parentPageOptions.length">
          <span>父页面</span>
          <SystemSelectField v-model="form.parentId" :options="parentPageOptions" option-label="pageName"
                             option-value="pageId" placeholder="请选择"/>
        </label>
        <label>
          <span>页面名称</span>
          <input v-model="form.pageName" placeholder="请输入页面名称"/>
        </label>
        <label>
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label>
          <span>路由地址</span>
          <input v-model="form.path" placeholder="例如 users"/>
        </label>
        <label>
          <span>组件路径</span>
          <input v-model="form.component" placeholder="例如 hk-system/user/index"/>
        </label>
        <label>
          <span>路由名称</span>
          <input v-model="form.routeName" placeholder="请输入路由名称"/>
        </label>
        <label>
          <span>图标</span>
          <input v-model="form.icon" placeholder="请输入图标标识"/>
        </label>
        <label>
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>
        <label>
          <span>显示状态</span>
          <SystemSelectField v-model="form.visible" :options="[{value:'0',label:'显示'},{value:'1',label:'隐藏'}]"
                             placeholder="请选择"/>
        </label>
        <div class="resource-form-switch">
          <span>缓存</span>
          <SystemBooleanSwitch v-model="form.isCache" active-label="缓存" active-value="0" aria-label="页面缓存"
                               inactive-label="不缓存" inactive-value="1"/>
        </div>
      </div>

      <label class="resource-remark">
        <span>备注</span>
        <textarea v-model="form.remark" rows="3"/>
      </label>
      <footer class="resource-dialog__actions">
        <button type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="is-primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.resource-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 60;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .42)
}

.resource-dialog {
  width: min(720px, 100%);
  max-height: calc(100vh - 40px);
  overflow: auto;
  padding: 24px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2)
}

.resource-dialog--wide {
  width: min(980px, 100%)
}

.resource-dialog__header, .resource-dialog__actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px
}

.resource-dialog__header p {
  margin: 0 0 4px;
  color: #64748b;
  font-size: 12px;
  font-weight: 700
}

.resource-dialog__header h2 {
  margin: 0;
  font-size: 20px
}

.resource-dialog button {
  border: 0;
  background: #e2e8f0;
  color: #0f172a;
  cursor: pointer
}

.resource-form-grid {
  margin-top: 20px;
  display: grid;
  grid-template-columns:repeat(3, minmax(0, 1fr));
  gap: 14px
}

.resource-form-grid label, .resource-form-switch, .resource-remark {
  display: grid;
  gap: 7px
}

.resource-form-grid > :is(label, .resource-form-switch) > span, .resource-remark > span {
  color: #334155;
  font-size: 12px;
  font-weight: 700
}

.resource-form-grid input, .resource-form-grid select, .resource-remark textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, .38);
  border-radius: 6px;
  padding: 8px 10px;
  background: #fff;
  font: inherit
}

.resource-remark {
  margin-top: 16px
}

.resource-dialog__actions {
  margin-top: 20px;
  justify-content: flex-end
}

.resource-dialog__actions .is-primary {
  background: #2563eb;
  color: #fff
}

.resource-dialog__actions button:disabled {
  opacity: .6;
  cursor: not-allowed
}

@media (max-width: 760px) {
  .resource-form-grid {
    grid-template-columns:1fr
  }
}
</style>


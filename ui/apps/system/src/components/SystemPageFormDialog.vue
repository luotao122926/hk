<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'
import SystemButton from './SystemButton.vue'
import SystemDialog from './SystemDialog.vue'

import {computed, reactive, watch} from 'vue'
import type {PageRow, SystemModuleRow} from 'core'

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
  searchAliases: '',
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
  const currentId = form.id == null ? '' : String(form.id)

  function excludeDescendants(pageId: string) {
    if (!pageId || excludedIds.has(pageId)) {
      return
    }
    excludedIds.add(pageId)
    props.pages
        .filter((page) => String(page.parentId ?? 0) === pageId)
        .forEach((page) => excludeDescendants(String(page.id ?? '')))
  }

  excludeDescendants(currentId)
  const availablePages = props.pages.filter((page) => !excludedIds.has(String(page.id ?? '')))
  if (!availablePages.length) {
    return []
  }

  const availableIds = new Set(availablePages.map((page) => String(page.id ?? '')))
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
    if (page.id == null) {
      return
    }
    result.push({
      pageId: page.id,
      pageName: `${level > 0 ? `${'\u00a0\u00a0'.repeat(level)}- ` : ''}${page.pageName}`
    })
    ;(childrenByParent.get(String(page.id)) || []).forEach((child) => append(child, level + 1))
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
        searchAliases: '',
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
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="页面管理" width="min(980px, 100%)"
                @close="emit('close')" @submit="handleSubmit">
    <div class="system-dialog-grid">
      <label v-if="form.id == null" class="system-dialog-field">
        <span>所属系统</span>
        <SystemSelectField v-model="form.systemId" :options="systems" disabled option-label="systemName"
                           option-value="id" placeholder="请选择"/>
      </label>
      <label v-if="form.id == null" class="system-dialog-field">
        <span>所属菜单</span>
        <SystemSelectField v-model="form.menuId" :disabled="menus.length === 0" :options="menus"
                           :placeholder="menus.length ? '请选择' : '当前系统暂无菜单'"
                           option-label="label" option-value="value"
                           @change="handleMenuChange"/>
      </label>
      <label v-if="parentPageOptions.length" class="system-dialog-field">
        <span>父页面</span>
        <SystemSelectField v-model="form.parentId" :options="parentPageOptions" option-label="pageName"
                           option-value="id" placeholder="请选择"/>
      </label>
      <label class="system-dialog-field">
        <span>页面名称</span>
        <input v-model="form.pageName" placeholder="请输入页面名称"/>
      </label>
      <label class="system-dialog-field" data-column-code="searchAliases">
        <span>搜索别名</span>
        <input v-model="form.searchAliases" maxlength="1000" placeholder="业务简称或多音字拼音，用空格分隔"/>
      </label>
      <label class="system-dialog-field">
        <span>显示顺序</span>
        <input v-model.number="form.orderNum" min="0" type="number"/>
      </label>
      <label class="system-dialog-field">
        <span>路由地址</span>
        <input v-model="form.path" placeholder="例如 users"/>
      </label>
      <label class="system-dialog-field">
        <span>组件路径</span>
        <input v-model="form.component" placeholder="例如 system/user/index"/>
      </label>
      <label class="system-dialog-field">
        <span>路由名称</span>
        <input v-model="form.routeName" placeholder="请输入路由名称"/>
      </label>
      <label class="system-dialog-field">
        <span>图标</span>
        <input v-model="form.icon" placeholder="请输入图标标识"/>
      </label>
      <label class="system-dialog-field">
        <span>状态</span>
        <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                           placeholder="请选择"/>
      </label>
      <label class="system-dialog-field">
        <span>显示状态</span>
        <SystemSelectField v-model="form.visible" :options="[{value:'0',label:'显示'},{value:'1',label:'隐藏'}]"
                           placeholder="请选择"/>
      </label>
      <div class="system-dialog-field">
        <span>缓存</span>
        <SystemBooleanSwitch v-model="form.isCache" active-label="缓存" active-value="0" aria-label="页面缓存"
                             inactive-label="不缓存" inactive-value="1"/>
      </div>
    </div>

    <label class="system-dialog-field system-dialog-field--full">
      <span>备注</span>
      <textarea v-model="form.remark" rows="3"/>
    </label>
    <template #footer="{close, submit}">
      <SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton>
      <SystemButton :disabled="loading" size="dialog" variant="primary" @click="submit">
        {{ loading ? '保存中...' : '保存' }}
      </SystemButton>
    </template>
  </SystemDialog>
</template>

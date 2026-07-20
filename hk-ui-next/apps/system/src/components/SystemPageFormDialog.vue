<script setup lang="ts">
import { computed, reactive, watch } from 'vue'
import type { BtnRow, ColumnRow, PageRow, SystemModuleRow } from '@hk/core'

interface SelectOption { value: string | number; label: string }

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: PageRow
  systems: SystemModuleRow[]
  pages: PageRow[]
  menus: SelectOption[]
  btns: BtnRow[]
  columns: ColumnRow[]
}>()

const emit = defineEmits<{ close: []; submit: [payload: PageRow] }>()

const form = reactive<PageRow>({
  pageName: '', parentId: 0, orderNum: 0, path: '', component: '', routeName: '',
  isFrame: '1', isCache: '0', visible: '0', status: '0', perms: '', icon: '',
  systemId: '', menuId: '', menuIds: [], btnIds: [], columnIds: [], remark: ''
})

const parentPageOptions = computed(() => props.pages.filter((page) => String(page.pageId) !== String(form.pageId)))

watch(
  () => props.modelValue,
  (value) => {
    const next = {
      pageName: '', parentId: 0, orderNum: 0, path: '', component: '', routeName: '',
      isFrame: '1', isCache: '0', visible: '0', status: '0', perms: '', icon: '',
      systemId: '', menuId: '', menuIds: [], btnIds: [], columnIds: [], remark: '',
      ...value
    }
    Object.assign(form, {
      ...next,
      menuId: next.menuId || next.menuIds?.[0] || '',
      menuIds: next.menuId ? [next.menuId] : [...(next.menuIds || [])],
      btnIds: [...(next.btnIds || [])],
      columnIds: [...(next.columnIds || [])]
    })
  },
  { immediate: true, deep: true }
)

function isSelected(ids: Array<string | number> | undefined, id: string | number) {
  return (ids || []).some((value) => String(value) === String(id))
}

function toggleColumn(id: string | number, checked: boolean) {
  const values = new Set(form.columnIds || [])
  if (checked) values.add(id)
  else [...values].forEach((value) => String(value) === String(id) && values.delete(value))
  form.columnIds = [...values]
}

function toggleButton(id: string | number, checked: boolean) {
  const values = new Set(form.btnIds || [])
  if (checked) values.add(id)
  else [...values].forEach((value) => String(value) === String(id) && values.delete(value))
  form.btnIds = [...values]
}

function handleSubmit() {
  emit('submit', {
    ...form,
    menuId: form.menuId || undefined,
    menuIds: form.menuId ? [form.menuId] : [],
    pageName: form.pageName.trim(),
    path: form.path.trim(),
    component: form.component?.trim(),
    routeName: form.routeName?.trim(),
    remark: form.remark?.trim()
  })
}
</script>

<template>
  <div v-if="open" class="resource-dialog-mask" @click.self="emit('close')">
    <section class="resource-dialog resource-dialog--wide">
      <header class="resource-dialog__header"><div><p>页面管理</p><h2>{{ title }}</h2></div><button type="button" @click="emit('close')">关闭</button></header>
      <div class="resource-form-grid">
        <label><span>所属系统</span><select v-model="form.systemId" disabled><option v-for="item in systems" :key="item.systemId" :value="item.systemId">{{ item.systemName }}</option></select></label>
        <label><span>父页面</span><select v-model="form.parentId"><option :value="0">顶级页面</option><option v-for="item in parentPageOptions" :key="item.pageId" :value="item.pageId">{{ item.pageName }}</option></select></label>
        <label><span>页面名称</span><input v-model="form.pageName" placeholder="请输入页面名称" /></label>
        <label><span>显示顺序</span><input v-model.number="form.orderNum" type="number" min="0" /></label>
        <label><span>路由地址</span><input v-model="form.path" placeholder="例如 users" /></label>
        <label><span>组件路径</span><input v-model="form.component" placeholder="例如 hk-system/user/index" /></label>
        <label><span>路由名称</span><input v-model="form.routeName" placeholder="请输入路由名称" /></label>
        <label><span>图标</span><input v-model="form.icon" placeholder="请输入图标标识" /></label>
        <label><span>状态</span><select v-model="form.status"><option value="0">启用</option><option value="1">停用</option></select></label>
        <label><span>显示状态</span><select v-model="form.visible"><option value="0">显示</option><option value="1">隐藏</option></select></label>
        <label><span>缓存</span><select v-model="form.isCache"><option value="0">缓存</option><option value="1">不缓存</option></select></label>
      </div>

      <fieldset class="binding-field"><legend>关联菜单（单选）</legend><div class="binding-options"><label v-for="item in menus" :key="item.value"><input v-model="form.menuId" type="radio" name="page-menu" :value="item.value" /><span>{{ item.label }}</span></label><p v-if="!menus.length">暂无菜单数据</p></div></fieldset>

      <fieldset class="binding-field"><legend>页面按钮（仅显示当前已绑定）</legend><div class="binding-options"><label v-for="item in btns" :key="item.btnId"><input :checked="isSelected(form.btnIds,item.btnId||'')" type="checkbox" @change="toggleButton(item.btnId||'',($event.target as HTMLInputElement).checked)" /><span>{{ item.btnName }}</span></label><p v-if="!btns.length">暂无已绑定按钮</p></div></fieldset>

      <fieldset class="binding-field"><legend>页面列</legend><div class="binding-options"><label v-for="item in columns" :key="item.columnId"><input :checked="isSelected(form.columnIds,item.columnId||'')" type="checkbox" @change="toggleColumn(item.columnId||'',($event.target as HTMLInputElement).checked)" /><span>{{ item.columnName }} · {{ item.columnCode }}</span></label><p v-if="!columns.length">暂无列数据</p></div></fieldset>
      <label class="resource-remark"><span>备注</span><textarea v-model="form.remark" rows="3" /></label>
      <footer class="resource-dialog__actions"><button type="button" @click="emit('close')">取消</button><button class="is-primary" type="button" :disabled="loading" @click="handleSubmit">{{ loading ? '保存中...' : '保存' }}</button></footer>
    </section>
  </div>
</template>

<style scoped>
.resource-dialog-mask{position:fixed;inset:0;z-index:60;display:grid;place-items:center;padding:20px;background:rgba(15,23,42,.42)}
.resource-dialog{width:min(720px,100%);max-height:calc(100vh - 40px);overflow:auto;padding:24px;border-radius:8px;background:#fff;box-shadow:0 24px 70px rgba(15,23,42,.2)}.resource-dialog--wide{width:min(980px,100%)}
.resource-dialog__header,.resource-dialog__actions{display:flex;align-items:center;justify-content:space-between;gap:12px}.resource-dialog__header p{margin:0 0 4px;color:#64748b;font-size:12px;font-weight:700}.resource-dialog__header h2{margin:0;font-size:20px}.resource-dialog button{border:0;background:#e2e8f0;color:#0f172a;cursor:pointer}
.resource-form-grid{margin-top:20px;display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:14px}.resource-form-grid label,.resource-remark{display:grid;gap:7px}.resource-form-grid span,.resource-remark span,.binding-field legend{color:#334155;font-size:12px;font-weight:700}.resource-form-grid input,.resource-form-grid select,.resource-remark textarea{width:100%;border:1px solid rgba(148,163,184,.38);border-radius:6px;padding:8px 10px;background:#fff;font:inherit}
.binding-field{min-width:0;margin:16px 0 0;padding:0;border:0}.binding-options{max-height:180px;overflow:auto;margin-top:7px;padding:10px;border:1px solid rgba(148,163,184,.28);border-radius:6px;display:grid;gap:8px}.binding-options label{display:flex;align-items:center;gap:8px;color:#475569;font-size:12px;line-height:18px}.binding-options input{flex:0 0 auto;width:14px;height:14px;margin:0}.binding-options p{margin:8px;color:#94a3b8;text-align:center}.resource-remark{margin-top:16px}.resource-dialog__actions{margin-top:20px;justify-content:flex-end}.resource-dialog__actions .is-primary{background:#2563eb;color:#fff}.resource-dialog__actions button:disabled{opacity:.6}
@media(max-width:760px){.resource-form-grid{grid-template-columns:1fr}}
</style>

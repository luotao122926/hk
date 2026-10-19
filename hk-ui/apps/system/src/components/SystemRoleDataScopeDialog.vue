<script lang="ts" setup>
import type {DataScopeMetadata, DataScopeRule, RoleRow, TreeNode} from '@hk/core'
import {DataPermissionOperator, DataPermissionValueType, DeptDataScope} from '@hk/core'
import {computed, ref, shallowRef, watch} from 'vue'
import SystemDialog from './SystemDialog.vue'
import SystemButton from './SystemButton.vue'
import SystemSelectField from './SystemSelectField.vue'
import SystemDataScopeRuleEditor from './SystemDataScopeRuleEditor.vue'

const props = defineProps<{
  open: boolean; loading: boolean; ready: boolean; modelValue: RoleRow; deptOptions: TreeNode[]
  rules: DataScopeRule[]; metadata: DataScopeMetadata; errorMessage: string
}>()
const emit = defineEmits<{ close: []; submit: [payload: DataScopeRule[]] }>()
const draft = ref<DataScopeRule[]>([])
const selected = shallowRef<number | null>(null)
const localError = shallowRef('')
watch(() => props.rules, value => {
  draft.value = JSON.parse(JSON.stringify(value))
  selected.value = value.length ? 0 : null
  localError.value = ''
}, {immediate: true})
const ruleOptions = computed(() => draft.value.map((rule, index) => ({
  value: index,
  label: rule.scopeName || '未命名规则'
})))

function addRule() {
  draft.value.push({
    scopeName: '',
    dataScope: DeptDataScope.SELF,
    deptIds: [],
    includeChildren: false,
    status: '0',
    columns: []
  })
  selected.value = draft.value.length - 1
}

function removeRule() {
  if (selected.value == null || !window.confirm('移除此权限规则？保存后生效。')) {
    return
  }
  draft.value.splice(selected.value, 1)
  selected.value = draft.value.length ? Math.min(selected.value, draft.value.length - 1) : null
}

function submit() {
  localError.value = ''
  for (const rule of draft.value) {
    if (!rule.scopeName.trim() || !Object.values(DeptDataScope).some(scope => scope === rule.dataScope)
        || (rule.dataScope === DeptDataScope.CUSTOM && !rule.deptIds.length)) {
      localError.value = '请填写每条权限名称并选择有效部门范围；自定义范围必须选择部门'
      return
    }
    for (const condition of rule.columns) {
      if (!props.metadata.pages.some(page => String(page.pageId) === String(condition.pageId))
          || !props.metadata.columns.some(column => String(column.pageId) === String(condition.pageId)
              && String(column.columnId) === String(condition.columnId))) {
        localError.value = '规则中的页面已无角色授权，或字段已失效、不支持过滤，请重新选择或明确移除条件后保存'
        return
      }
      if (!condition.pageId || !condition.columnId || !condition.operator
          || (condition.valueType === DataPermissionValueType.FIXED && !new Set<string>([DataPermissionOperator.IS_NULL, DataPermissionOperator.IS_NOT_NULL]).has(condition.operator)
              && (!condition.valueContent.length || condition.valueContent.some(value => !value.trim())))) {
        localError.value = '请补齐页面、字段、运算符及过滤值'
        return
      }
    }
  }
  if (!draft.value.length && !window.confirm('取消全部数据授权后，受保护接口将拒绝访问，是否保存？')) {
    return
  }
  emit('submit', draft.value.map(rule => ({
    ...rule,
    columns: rule.columns.map((condition, orderNum) => ({...condition, orderNum}))
  })))
}
</script>

<template>
  <SystemDialog :confirm-disabled="!ready" :eyebrow="modelValue.roleName || '角色管理'" :loading="loading" :open="open"
                confirm-text="保存数据权限"
                title="数据权限" width="min(960px, 100%)" @close="emit('close')" @submit="submit">
    <div class="scope-editor">
      <p v-if="errorMessage || localError" class="system-dialog-error" role="alert">{{ localError || errorMessage }}</p>
      <p v-if="loading">正在加载或保存数据权限…</p>
      <div class="scope-toolbar">
        <SystemSelectField :clearable="false" :disabled="loading || !ready"
                           :model-value="selected" :options="ruleOptions" placeholder="选择权限规则"
                           @update:model-value="selected = $event == null ? null : Number($event)"/>
        <SystemButton :disabled="loading || !ready" variant="secondary" @click="addRule">添加规则</SystemButton>
        <SystemButton :disabled="loading || !ready || selected == null" variant="danger" @click="removeRule">移除规则
        </SystemButton>
      </div>
      <SystemDataScopeRuleEditor v-if="selected != null && draft[selected]"
                                 :key="String(draft[selected].id || selected)"
                                 :dept-options="deptOptions" :disabled="loading" :metadata="metadata"
                                 :model-value="draft[selected]"
                                 @update:model-value="draft[selected!] = $event"/>
      <p v-else>
        暂无规则。添加规则并选择部门/本人范围；仅按字段过滤时选择“全部数据”再添加字段条件。无有效授权的受保护查询将拒绝访问。</p>
      <p>保存后受影响用户需要重新登录。数据权限不会改变页面、按钮和列展示权限。</p>
      <p>
        页面仅展示当前角色已授权的页面，字段包含页面内所有支持过滤的有效列，不受列展示权限限制；调整资源权限后请重新打开此弹框。</p>
    </div>
  </SystemDialog>
</template>

<style scoped>
.scope-editor {
  display: grid;
  gap: 15px;
}

.scope-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.scope-toolbar > :first-child {
  flex: 1;
  min-width: 180px;
}

p {
  margin: 0;
  color: #526579;
  font-size: 13px;
  line-height: 1.6;
}

.scope-error {
  color: #b42318;
}
</style>


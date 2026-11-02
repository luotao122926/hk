<script lang="ts" setup>
import type {DataScopeCondition, DataScopeMetadata, DataScopeRule, TreeNode} from '@hk/core'
import {DataPermissionOperator, DataPermissionValueType, DeptDataScope} from '@hk/core'
import {computed, shallowRef} from 'vue'
import SystemSelectField from './SystemSelectField.vue'
import SystemBooleanSwitch from './SystemBooleanSwitch.vue'
import SystemButton from './SystemButton.vue'
import SystemDataScopeConditionEditor from './SystemDataScopeConditionEditor.vue'

const props = defineProps<{
  modelValue: DataScopeRule;
  metadata: DataScopeMetadata;
  deptOptions: TreeNode[];
  disabled: boolean
}>()
const emit = defineEmits<{ 'update:modelValue': [value: DataScopeRule] }>()
const initialPage = props.modelValue.columns[0]?.pageId
const selectedPage = shallowRef<string | null>(props.metadata.pages.some(page => String(page.pageId) === String(initialPage))
    ? String(initialPage) : null)
const pageOptions = computed(() => props.metadata.pages.map(item => ({
  value: String(item.pageId),
  label: item.pageName
})))
const canAddCondition = computed(() => props.metadata.columns.some(item => String(item.pageId) === String(selectedPage.value)))
const departments = computed(() => {
  const result: Array<{ value: string | number; label: string }> = []

  function walk(nodes: TreeNode[], prefix = '') {
    nodes.forEach(node => {
      const label = prefix ? prefix + ' / ' + node.label : node.label
      result.push({value: node.id, label})
      walk(node.children || [], label)
    })
  }

  walk(props.deptOptions)
  return result
})
const scopeOptions = computed(() => [
  {value: DeptDataScope.ALL, label: '全部数据'}, {value: DeptDataScope.CUSTOM, label: '自定义部门'},
  {value: DeptDataScope.DEPT, label: '本部门'}, {value: DeptDataScope.DEPT_AND_CHILD, label: '本部门及下级'},
  {value: DeptDataScope.SELF, label: '仅本人'}
])

function update(patch: Partial<DataScopeRule>) {
  emit('update:modelValue', {...props.modelValue, ...patch})
}

function updateScope(value: unknown) {
  const scope = Object.values(DeptDataScope).find(item => item === value)
  if (!scope) {
    return
  }
  update(scope === DeptDataScope.CUSTOM ? {dataScope: scope} : {dataScope: scope, deptIds: [], includeChildren: false})
}

function updateCondition(index: number, condition: DataScopeCondition) {
  const columns = [...props.modelValue.columns]
  columns[index] = condition
  update({columns})
}

function addCondition() {
  update({
    columns: [...props.modelValue.columns, {
      pageId: selectedPage.value || undefined,
      operator: DataPermissionOperator.EQ,
      valueType: DataPermissionValueType.FIXED,
      valueContent: [],
      valueLabels: []
    }]
  })
}
</script>

<template>
  <div class="rule-editor">
    <div class="system-dialog-grid">
      <label class="system-dialog-field"><span>权限名称</span><input :disabled="disabled" :value="modelValue.scopeName"
                                                                     maxlength="100"
                                                                     @input="update({scopeName: ($event.target as HTMLInputElement).value})"/></label>
      <label class="system-dialog-field"><span>部门范围</span>
        <SystemSelectField :clearable="false" :disabled="disabled" :model-value="modelValue.dataScope"
                           :options="scopeOptions"
                           @update:model-value="updateScope"/>
      </label>
      <label v-if="modelValue.dataScope === DeptDataScope.CUSTOM" class="system-dialog-field"><span>自定义部门</span>
        <SystemSelectField :disabled="disabled" :model-value="modelValue.deptIds" :options="departments" multiple
                           @update:model-value="update({deptIds: Array.isArray($event) ? $event : []})"/>
      </label>
      <label v-if="modelValue.dataScope === DeptDataScope.CUSTOM" class="system-dialog-field"><span>包含下级部门</span>
        <SystemBooleanSwitch :active-value="true" :disabled="disabled" :inactive-value="false"
                             :model-value="modelValue.includeChildren"
                             @update:model-value="update({includeChildren: Boolean($event)})"/>
      </label>
      <label class="system-dialog-field"><span>启用规则</span>
        <SystemBooleanSwitch :disabled="disabled" :model-value="modelValue.status" active-label="启用" active-value="0"
                             inactive-label="停用" inactive-value="1"
                             @update:model-value="update({status: String($event)})"/>
      </label>
      <label class="system-dialog-field"><span>备注</span><input :disabled="disabled" :value="modelValue.remark"
                                                                 maxlength="500"
                                                                 @input="update({remark: ($event.target as HTMLInputElement).value})"/></label>
    </div>
    <div class="system-dialog-grid">
      <label class="system-dialog-field"><span>添加条件的页面（可不选）</span>
        <SystemSelectField :disabled="disabled" :model-value="selectedPage" :options="pageOptions"
                           @update:model-value="selectedPage = $event == null ? null : String($event)"/>
      </label>
      <div class="system-dialog-field"><span>字段条件</span>
        <SystemButton :disabled="disabled || !canAddCondition" variant="secondary" @click="addCondition">添加字段条件
        </SystemButton>
      </div>
    </div>
    <p v-if="!modelValue.columns.length">未配置字段条件：只保存部门/本人范围，页面选择不会单独产生绑定。</p>
    <p v-if="selectedPage && !canAddCondition">该页面没有支持过滤的有效字段，仅可保存部门/本人范围。</p>
    <p>
      部门范围必选。仅按字段过滤时请选择“全部数据”。每条规则使用部门/本人范围“且”当前页面条件，不同规则和角色之间为“或”；当前页面无条件时仍使用该规则的部门范围。</p>
    <SystemDataScopeConditionEditor v-for="(condition, index) in modelValue.columns" :key="condition.id || index"
                                    :disabled="disabled" :metadata="metadata" :model-value="condition"
                                    @remove="update({columns: modelValue.columns.filter((_, position) => position !== index)})"
                                    @update:model-value="updateCondition(index, $event)"/>
  </div>
</template>

<style scoped>
.rule-editor {
  display: grid;
  gap: 15px;
}

p {
  margin: 0;
  color: #526579;
  font-size: 13px;
  line-height: 1.6;
}
</style>


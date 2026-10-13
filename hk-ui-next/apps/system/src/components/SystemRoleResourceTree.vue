<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {TreeNode} from '@hk/core'
import SystemIcon from './SystemIcon.vue'
import SystemTreeToggleButton from './SystemTreeToggleButton.vue'

type ResourceNodeType = 'BTN' | 'COLUMN'

interface ResourceGroup {
  type: ResourceNodeType
  label: string
  icon: string
  nodes: TreeNode[]
}

const props = withDefaults(
    defineProps<{
      nodes: TreeNode[]
      selectedKeys: string[]
      level?: number
      groupResources?: boolean
    }>(),
    {
      level: 0,
      groupResources: true
    }
)

const emit = defineEmits<{
  toggle: [node: TreeNode, checked: boolean]
}>()

const expandedKeys = reactive(new Set<string>())
const selectedKeySet = computed(() => new Set(props.selectedKeys))
const ordinaryNodes = computed(() => props.groupResources
    ? props.nodes.filter((node) => !isResourceNode(node))
    : props.nodes
)
const resourceGroups = computed<ResourceGroup[]>(() => {
  if (!props.groupResources) {
    return []
  }
  return [
    {
      type: 'BTN',
      label: '按钮权限',
      icon: 'btn',
      nodes: props.nodes.filter((node) => normalizedNodeType(node) === 'BTN')
    },
    {
      type: 'COLUMN',
      label: '列展示权限',
      icon: 'column',
      nodes: props.nodes.filter((node) => normalizedNodeType(node) === 'COLUMN')
    }
  ].filter((group) => group.nodes.length > 0)
})

watch(
    () => props.nodes,
    (nodes) => {
      nodes.forEach((node) => {
        if (node.children?.length) {
          expandedKeys.add(String(node.id))
        }
      })
      if (props.groupResources) {
        if (nodes.some((node) => normalizedNodeType(node) === 'BTN')) {
          expandedKeys.add(groupKey('BTN'))
        }
        if (nodes.some((node) => normalizedNodeType(node) === 'COLUMN')) {
          expandedKeys.add(groupKey('COLUMN'))
        }
      }
    },
    {immediate: true}
)

function normalizedNodeType(node: TreeNode) {
  return String(node.menuType || '').toUpperCase()
}

function resourceNodeClass(node: TreeNode) {
  const type = normalizedNodeType(node)
  return type === 'BTN' ? 'is-button-resource' : `is-${type.toLowerCase()}`
}

function isResourceNode(node: TreeNode) {
  const type = normalizedNodeType(node)
  return type === 'BTN' || type === 'COLUMN'
}

function groupKey(type: ResourceNodeType) {
  return `resource-group:${type}`
}

function isExpanded(node: TreeNode) {
  return expandedKeys.has(String(node.id))
}

function toggleExpanded(node: TreeNode) {
  const key = String(node.id)
  if (expandedKeys.has(key)) {
    expandedKeys.delete(key)
  }
  else {
    expandedKeys.add(key)
  }
}

function isGroupExpanded(group: ResourceGroup) {
  return expandedKeys.has(groupKey(group.type))
}

function toggleGroupExpanded(group: ResourceGroup) {
  const key = groupKey(group.type)
  if (expandedKeys.has(key)) {
    expandedKeys.delete(key)
  }
  else {
    expandedKeys.add(key)
  }
}

function selectedGroupCount(group: ResourceGroup) {
  return group.nodes.filter((node) => selectedKeySet.value.has(String(node.id))).length
}

function isGroupSelected(group: ResourceGroup) {
  return selectedGroupCount(group) === group.nodes.length
}

function isGroupPartiallySelected(group: ResourceGroup) {
  const selectedCount = selectedGroupCount(group)
  return selectedCount > 0 && selectedCount < group.nodes.length
}

function handleGroupCheckbox(group: ResourceGroup, event: Event) {
  const checked = (event.target as HTMLInputElement).checked
  group.nodes.forEach((node) => emit('toggle', node, checked))
}

function handleCheckbox(node: TreeNode, event: Event) {
  emit('toggle', node, (event.target as HTMLInputElement).checked)
}

function handleChildToggle(node: TreeNode, checked: boolean) {
  emit('toggle', node, checked)
}
</script>

<template>
  <ul
      :class="{
        'resource-tree--nested': level > 0,
        'resource-tree--resources': !groupResources
      }"
      class="resource-tree"
  >
    <li v-for="node in ordinaryNodes" :key="String(node.id)" class="resource-tree__item">
      <div :class="resourceNodeClass(node)" class="resource-tree__row">
        <SystemTreeToggleButton
            v-if="node.children?.length"
            :expanded="isExpanded(node)"
            :label="node.label"
            class="resource-tree__expand"
            @toggle="toggleExpanded(node)"
        />
        <span v-else class="resource-tree__spacer"></span>
        <label class="resource-tree__check">
          <input
              :checked="selectedKeySet.has(String(node.id))"
              :disabled="node.disabled"
              type="checkbox"
              @change="handleCheckbox(node, $event)"
          />
          <span>{{ node.label }}</span>
        </label>
      </div>

      <SystemRoleResourceTree
          v-if="node.children?.length && isExpanded(node)"
          :level="level + 1"
          :nodes="node.children"
          :selected-keys="selectedKeys"
          @toggle="handleChildToggle"
      />
    </li>

    <li
        v-for="group in resourceGroups"
        :key="groupKey(group.type)"
        :class="group.type === 'BTN' ? 'is-button-resource' : 'is-column'"
        class="resource-tree__item resource-tree__group"
    >
      <div class="resource-tree__group-header">
        <SystemTreeToggleButton
            :expanded="isGroupExpanded(group)"
            :label="group.label"
            class="resource-tree__expand"
            @toggle="toggleGroupExpanded(group)"
        />
        <label class="resource-tree__group-check">
          <input
              :checked="isGroupSelected(group)"
              :indeterminate.prop="isGroupPartiallySelected(group)"
              type="checkbox"
              @change="handleGroupCheckbox(group, $event)"
          />
          <SystemIcon :value="group.icon"/>
          <strong>{{ group.label }}</strong>
          <span>{{ selectedGroupCount(group) }}/{{ group.nodes.length }}</span>
        </label>
      </div>

      <SystemRoleResourceTree
          v-if="isGroupExpanded(group)"
          :group-resources="false"
          :level="level + 1"
          :nodes="group.nodes"
          :selected-keys="selectedKeys"
          @toggle="handleChildToggle"
      />
    </li>
  </ul>
</template>

<style scoped>
.resource-tree {
  --system-tree-node-line-height: 30px;
  --system-tree-toggle-size: 22px;
  display: grid;
  gap: 0;
  margin: 0;
  padding: 0;
  list-style: none;
}

/* 资源分组中的按钮、列权限使用同一套紧凑行布局。 */
.resource-tree--resources {
  --system-tree-node-line-height: 24px;
  grid-auto-rows: 24px;
}

.resource-tree--nested {
  margin-left: 22px;
  padding-left: 12px;
  border-left: 1px solid #dbe4ef;
}

.resource-tree__row {
  min-height: 30px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.resource-tree__expand,
.resource-tree__spacer {
  width: var(--system-tree-toggle-size) !important;
  min-width: var(--system-tree-toggle-size) !important;
}

.resource-tree__check {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #1e293b;
  font-size: 13px;
  font-weight: 500;
  line-height: var(--system-tree-node-line-height);
  cursor: pointer;
}

.resource-tree__check input {
  width: 13px;
  min-width: 13px;
  height: 13px;
  min-height: 13px;
  accent-color: #2563eb;
  cursor: pointer;
}

.resource-tree__check:has(input:disabled),
.resource-tree__check input:disabled {
  cursor: not-allowed;
}

.resource-tree__check:has(input:disabled) {
  color: #94a3b8;
}

.resource-tree__group {
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  margin: 1px 0;
  border: 1px solid #dbe7f1;
  border-radius: 6px;
  background: #fbfdff;
}

.resource-tree__group.is-button-resource {
  border-left: 3px solid #2563eb;
}

.resource-tree__group.is-column {
  border-left: 3px solid #0891b2;
}

.resource-tree__group-header {
  box-sizing: border-box;
  flex: 0 0 28px;
  min-height: 28px;
  padding: 1px 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.resource-tree__group-check {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  line-height: 26px;
  cursor: pointer;
}

.resource-tree__group-check input {
  width: 13px;
  min-width: 13px;
  height: 13px;
  min-height: 13px;
  margin: 0;
  accent-color: #2563eb;
  cursor: pointer;
}

.resource-tree__group-check strong {
  font-size: 13px;
  line-height: var(--system-tree-node-line-height);
}

.resource-tree__group-check > span:last-child {
  color: #64748b;
  font-size: 13px;
}

.resource-tree__group.is-column .resource-tree__group-check input {
  accent-color: #0891b2;
}

.resource-tree__group :deep(.system-icon) {
  background: #eaf2ff;
  color: #2563eb;
}

.resource-tree__group.is-column :deep(.system-icon) {
  background: #e6f8fb;
  color: #087f8c;
}

.resource-tree__group > .resource-tree--nested {
  box-sizing: border-box;
  flex: 0 0 auto;
  width: 100%;
  margin: 0;
  padding: 0 8px 4px;
  border-left: 0;
}

.resource-tree__row.is-button-resource .resource-tree__check {
  color: #1d4ed8;
}

.resource-tree__row.is-button-resource,
.resource-tree__row.is-column {
  min-height: 24px;
}

.resource-tree--resources > .resource-tree__item > .resource-tree__row,
.resource-tree__row.is-button-resource,
.resource-tree__row.is-column {
  display: grid;
  grid-template-columns: 24px minmax(0, 1fr);
  align-items: center;
  gap: 5px;
  min-height: 24px;
  height: 24px;
}

.resource-tree--resources > .resource-tree__item {
  height: 24px;
  min-height: 24px;
  margin: 0;
  padding: 0;
}

.resource-tree--resources > .resource-tree__item > .resource-tree__row .resource-tree__check,
.resource-tree__row.is-button-resource .resource-tree__check,
.resource-tree__row.is-column .resource-tree__check {
  min-width: 0;
  gap: 5px;
  font-size: 13px;
  font-weight: 500;
  line-height: 24px;
}

.resource-tree__row.is-column .resource-tree__check {
  color: #0e7490;
}
</style>

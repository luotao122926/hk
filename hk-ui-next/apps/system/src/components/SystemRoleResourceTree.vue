<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {TreeNode} from '@hk/core'
import SystemIcon from './SystemIcon.vue'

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
        if (node.children?.length) expandedKeys.add(String(node.id))
      })
      if (props.groupResources) {
        if (nodes.some((node) => normalizedNodeType(node) === 'BTN')) expandedKeys.add(groupKey('BTN'))
        if (nodes.some((node) => normalizedNodeType(node) === 'COLUMN')) expandedKeys.add(groupKey('COLUMN'))
      }
    },
    {immediate: true}
)

function normalizedNodeType(node: TreeNode) {
  return String(node.menuType || '').toUpperCase()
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
  if (expandedKeys.has(key)) expandedKeys.delete(key)
  else expandedKeys.add(key)
}

function isGroupExpanded(group: ResourceGroup) {
  return expandedKeys.has(groupKey(group.type))
}

function toggleGroupExpanded(group: ResourceGroup) {
  const key = groupKey(group.type)
  if (expandedKeys.has(key)) expandedKeys.delete(key)
  else expandedKeys.add(key)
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
  <ul :class="{ 'resource-tree--nested': level > 0 }" class="resource-tree">
    <li v-for="node in ordinaryNodes" :key="String(node.id)" class="resource-tree__item">
      <div :class="`is-${normalizedNodeType(node).toLowerCase()}`" class="resource-tree__row">
        <button
            v-if="node.children?.length"
            :aria-label="isExpanded(node) ? '收起' : '展开'"
            class="resource-tree__expand"
            type="button"
            @click="toggleExpanded(node)"
        >
          {{ isExpanded(node) ? '−' : '+' }}
        </button>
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
        :class="`is-${group.type.toLowerCase()}`"
        class="resource-tree__item resource-tree__group"
    >
      <div class="resource-tree__group-header">
        <button
            :aria-label="isGroupExpanded(group) ? `收起${group.label}` : `展开${group.label}`"
            class="resource-tree__expand"
            type="button"
            @click="toggleGroupExpanded(group)"
        >
          {{ isGroupExpanded(group) ? '−' : '+' }}
        </button>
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
  display: grid;
  gap: 4px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.resource-tree--nested {
  margin-left: 22px;
  padding-left: 12px;
  border-left: 1px solid #dbe4ef;
}

.resource-tree__row {
  min-height: 32px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.resource-tree__expand,
.resource-tree__spacer {
  width: 24px !important;
  min-width: 24px !important;
}

.resource-tree__expand {
  height: 24px !important;
  min-height: 24px !important;
  padding: 0 !important;
  border: 1px solid #cbd5e1;
  border-radius: 4px !important;
  background: #fff;
  color: #334155;
  cursor: pointer;
}

.resource-tree__check {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #1e293b;
  font-size: 13px;
  cursor: pointer;
}

.resource-tree__check input {
  width: 16px;
  height: 16px;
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
  margin: 4px 0;
  border: 1px solid #dbe7f1;
  border-radius: 6px;
  background: #fbfdff;
}

.resource-tree__group.is-btn {
  border-left: 3px solid #2563eb;
}

.resource-tree__group.is-column {
  border-left: 3px solid #0891b2;
}

.resource-tree__group-header {
  min-height: 36px;
  padding: 3px 8px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.resource-tree__group-check {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #334155;
  cursor: pointer;
}

.resource-tree__group-check input {
  width: 16px;
  height: 16px;
  margin: 0;
  accent-color: #2563eb;
  cursor: pointer;
}

.resource-tree__group-check strong {
  font-size: 13px;
}

.resource-tree__group-check > span:last-child {
  color: #64748b;
  font-size: 12px;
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
  margin: 0 8px 8px 35px;
  padding: 4px 0 2px 12px;
}

.resource-tree__row.is-btn .resource-tree__check {
  color: #1d4ed8;
}

.resource-tree__row.is-column .resource-tree__check {
  color: #0e7490;
}
</style>

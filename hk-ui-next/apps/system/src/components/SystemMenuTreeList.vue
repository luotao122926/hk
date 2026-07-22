<script lang="ts" setup>
import {reactive} from 'vue'
import type {TreeNode} from '@hk/core'

const props = withDefaults(
    defineProps<{
      nodes: TreeNode[]
      checkedKeys: Array<string | number>
      readonly?: boolean
      depth?: number
    }>(),
    {
      readonly: false,
      depth: 0
    }
)

const emit = defineEmits<{
  toggle: [node: TreeNode, checked: boolean]
}>()

const expandedIds = reactive(new Set<string>())

function nodeKey(nodeId: string | number) {
  return String(nodeId)
}

function hasChildren(node: TreeNode) {
  return Boolean(node.children?.length)
}

function isExpanded(nodeId: string | number) {
  return expandedIds.has(nodeKey(nodeId))
}

function toggleExpanded(nodeId: string | number) {
  const key = nodeKey(nodeId)
  if (expandedIds.has(key)) {
    expandedIds.delete(key)
  } else {
    expandedIds.add(key)
  }
}

function isChecked(nodeId: string | number) {
  return props.checkedKeys.some((checkedKey) => String(checkedKey) === String(nodeId))
}

function menuTypeLabel(menuType?: string) {
  if (menuType === 'M') return '菜单'
  if (menuType === 'C') return '页面'
  if (menuType === 'F') return '按钮'
  return '节点'
}

function handleChange(node: TreeNode, event: Event) {
  if (props.readonly) {
    return
  }
  emit('toggle', node, (event.target as HTMLInputElement).checked)
}

function forwardToggle(node: TreeNode, checked: boolean) {
  emit('toggle', node, checked)
}
</script>

<template>
  <div :class="{ 'is-nested': depth > 0 }" class="system-menu-tree">
    <template v-for="node in nodes" :key="node.id">
      <div :style="{ paddingLeft: `${depth * 22 + 10}px` }" class="system-menu-tree__row">
        <button
            v-if="hasChildren(node)"
            :aria-expanded="isExpanded(node.id)"
            :aria-label="`${isExpanded(node.id) ? '收起' : '展开'}${node.label}`"
            class="system-menu-tree__toggle"
            type="button"
            @click="toggleExpanded(node.id)"
        >
          {{ isExpanded(node.id) ? '-' : '+' }}
        </button>
        <span v-else aria-hidden="true" class="system-menu-tree__toggle-placeholder"></span>

        <span class="system-menu-tree__label">{{ node.label }}</span>
        <span :class="`is-${node.menuType || 'unknown'}`" class="system-menu-tree__type">
          {{ menuTypeLabel(node.menuType) }}
        </span>

        <label :class="{ 'is-disabled': node.disabled || readonly }" class="system-menu-tree__selection">
          <input
              :checked="isChecked(node.id)"
              :disabled="node.disabled || readonly"
              type="checkbox"
              @change="handleChange(node, $event)"
          />
          <span>{{ node.disabled ? '继承' : '关联' }}</span>
        </label>
      </div>

      <SystemMenuTreeList
          v-if="hasChildren(node) && isExpanded(node.id)"
          :checked-keys="checkedKeys"
          :depth="depth + 1"
          :nodes="node.children || []"
          :readonly="readonly"
          @toggle="forwardToggle"
      />
    </template>
  </div>
</template>

<style scoped>
.system-menu-tree {
  display: grid;
}

.system-menu-tree__row {
  min-height: 42px;
  display: grid;
  grid-template-columns: 28px minmax(180px, 1fr) 72px 82px;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
  background: #fff;
}

.system-menu-tree.is-nested > .system-menu-tree__row {
  background: #f8fafc;
}

.system-menu-tree__toggle {
  width: 24px !important;
  min-width: 24px !important;
  height: 24px !important;
  min-height: 24px !important;
  padding: 0 !important;
  border: 1px solid rgba(100, 116, 139, 0.35);
  border-radius: 4px !important;
  background: #fff;
  color: #334155;
  font-size: 17px !important;
  font-weight: 700;
  line-height: 1;
  cursor: pointer;
}

.system-menu-tree__toggle:hover {
  border-color: #2563eb;
  color: #1d4ed8;
}

.system-menu-tree__toggle-placeholder {
  width: 24px;
}

.system-menu-tree__label {
  min-width: 0;
  color: #1e293b;
  font-size: 13px;
  font-weight: 650;
  overflow-wrap: anywhere;
}

.system-menu-tree__type {
  justify-self: start;
  padding: 3px 7px;
  border-radius: 4px;
  background: #e2e8f0;
  color: #475569;
  font-size: 11px;
  font-weight: 700;
}

.system-menu-tree__type.is-M {
  background: #dbeafe;
  color: #1d4ed8;
}

.system-menu-tree__type.is-C {
  background: #dcfce7;
  color: #166534;
}

.system-menu-tree__type.is-F {
  background: #fef3c7;
  color: #92400e;
}

.system-menu-tree__selection {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  cursor: pointer;
}

.system-menu-tree__selection.is-disabled {
  color: #94a3b8;
  cursor: default;
}

.system-menu-tree__selection input {
  width: 15px;
  height: 15px;
  margin: 0;
}

@media (max-width: 640px) {
  .system-menu-tree__row {
    grid-template-columns: 24px minmax(120px, 1fr) 56px 58px;
    gap: 6px;
  }
}
</style>

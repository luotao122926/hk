<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {TreeNode} from '@hk/core'

const props = withDefaults(
    defineProps<{
      nodes: TreeNode[]
      selectedKeys: string[]
      level?: number
    }>(),
    {level: 0}
)

const emit = defineEmits<{
  toggle: [node: TreeNode, checked: boolean]
}>()

const expandedKeys = reactive(new Set<string>())
const selectedKeySet = computed(() => new Set(props.selectedKeys))

watch(
    () => props.nodes,
    (nodes) => {
      nodes.forEach((node) => {
        if (node.children?.length) expandedKeys.add(String(node.id))
      })
    },
    {immediate: true}
)

function isExpanded(node: TreeNode) {
  return expandedKeys.has(String(node.id))
}

function toggleExpanded(node: TreeNode) {
  const key = String(node.id)
  if (expandedKeys.has(key)) expandedKeys.delete(key)
  else expandedKeys.add(key)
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
    <li v-for="node in nodes" :key="String(node.id)" class="resource-tree__item">
      <div class="resource-tree__row">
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
</style>

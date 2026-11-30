<script setup lang="ts">
import type {ResourcePoolRow, ResourceRow} from 'core'
import type {ResourceCalendarPoolNode, ResourceCalendarTarget} from '../../composables/resourceCalendarViewTypes'
import {SystemButton} from 'ui'
import SystemMoreActions from '../../../../system/src/components/SystemMoreActions.vue'
import SystemPagination from '../../../../system/src/components/SystemPagination.vue'
import SystemTreeToggleButton from '../../../../system/src/components/SystemTreeToggleButton.vue'

const props = defineProps<{
  nodes: ResourceCalendarPoolNode[]
  loading: boolean
  total: number
  poolCode: string
  poolName: string
  pageNum: number
  pageSize: number
  selectedKey: string
  canViewCode: boolean
  canViewName: boolean
}>()

const emit = defineEmits<{
  'update:poolCode': [value: string]
  'update:poolName': [value: string]
  'update:pageNum': [value: number]
  'update:pageSize': [value: number]
  search: []
  reset: []
  select: [target: ResourceCalendarTarget]
  toggle: [poolId: number]
  loadMore: [poolId: number]
  pageChange: []
}>()

function selectPool(pool: ResourcePoolRow) {
  if (pool.id == null) {
    return
  }
  emit('select', {objectType: 'RESOURCE_POOL', objectId: pool.id, objectCode: pool.poolCode, objectName: pool.poolName})
}

function selectResource(resource: ResourceRow) {
  if (resource.id == null) {
    return
  }
  emit('select', {objectType: 'RESOURCE', objectId: resource.id, objectCode: resource.resourceCode, objectName: resource.resourceName})
}

function poolLabel(pool: ResourcePoolRow) {
  return (props.canViewName ? pool.poolName : '') || (props.canViewCode ? pool.poolCode : '') || '资源池'
}

function resourceLabel(resource: ResourceRow) {
  return (props.canViewName ? resource.resourceName : '') || (props.canViewCode ? resource.resourceCode : '') || '资源'
}
</script>

<template>
  <section class="resource-calendar-sidebar" :aria-busy="loading" aria-label="资源池与资源">
    <div class="resource-calendar-sidebar__heading">
      <h2 class="resource-calendar-sidebar__title">资源池与资源</h2>
    </div>
    <form class="resource-calendar-sidebar__filters" @submit.prevent="emit('search')">
      <label v-if="canViewCode" class="resource-calendar-sidebar__field">
        <span>资源池编码</span>
        <input :value="poolCode" placeholder="请输入资源池编码" autocomplete="off"
               @input="emit('update:poolCode', ($event.target as HTMLInputElement).value)"/>
      </label>
      <label v-if="canViewName" class="resource-calendar-sidebar__field">
        <span>资源池名称</span>
        <input :value="poolName" placeholder="请输入资源池名称" autocomplete="off"
               @input="emit('update:poolName', ($event.target as HTMLInputElement).value)"/>
      </label>
      <div class="resource-calendar-sidebar__actions">
        <SystemButton data-button-name="查询" variant="query" :disabled="loading" type="submit">查询</SystemButton>
        <SystemMoreActions>
          <SystemButton data-button-name="重置" variant="ghost" :disabled="loading" @click="emit('reset')">重置</SystemButton>
        </SystemMoreActions>
      </div>
    </form>
    <div class="resource-calendar-sidebar__tree" tabindex="0" aria-label="资源池列表">
      <p v-if="loading && !nodes.length" class="resource-calendar-sidebar__empty" role="status">正在加载资源池...</p>
      <p v-else-if="!nodes.length" class="resource-calendar-sidebar__empty">暂无资源池</p>
      <ul v-else class="resource-calendar-sidebar__pools">
        <li v-for="node in nodes" :key="node.pool.id" class="resource-calendar-sidebar__pool">
          <div class="resource-calendar-sidebar__pool-row">
            <SystemTreeToggleButton :expanded="node.expanded" :label="poolLabel(node.pool)"
                                    appearance="triangle"
                                    data-button-access-ignore="true" :disabled="node.pool.id == null"
                                    @toggle="node.pool.id != null && emit('toggle', node.pool.id)"/>
            <button class="resource-calendar-sidebar__node resource-calendar-sidebar__node--pool"
                    :class="{'is-selected': selectedKey === `RESOURCE_POOL:${node.pool.id}`}"
                    :aria-pressed="selectedKey === `RESOURCE_POOL:${node.pool.id}`"
                    :disabled="node.pool.id == null" data-button-access-ignore="true" type="button"
                    @click="selectPool(node.pool)">
              <span class="resource-calendar-sidebar__name">{{ poolLabel(node.pool) }}</span>
              <span v-if="canViewCode && canViewName" class="resource-calendar-sidebar__code">{{ node.pool.poolCode || '未设置编码' }}</span>
            </button>
          </div>
          <div v-if="node.expanded" class="resource-calendar-sidebar__resources">
            <ul class="resource-calendar-sidebar__resource-list">
              <li v-for="resource in node.resources" :key="resource.id">
                <button class="resource-calendar-sidebar__node resource-calendar-sidebar__node--resource"
                        :class="{'is-selected': selectedKey === `RESOURCE:${resource.id}`}"
                        :aria-pressed="selectedKey === `RESOURCE:${resource.id}`" :disabled="resource.id == null"
                        data-button-access-ignore="true" type="button" @click="selectResource(resource)">
                  <span class="resource-calendar-sidebar__name">{{ resourceLabel(resource) }}</span>
                  <span v-if="canViewCode && canViewName" class="resource-calendar-sidebar__code">{{ resource.resourceCode || '未设置编码' }}</span>
                </button>
              </li>
            </ul>
            <p v-if="node.loading" class="resource-calendar-sidebar__hint" role="status">正在加载资源...</p>
            <SystemButton v-else-if="node.failed || node.hasMore" data-button-access-ignore="true" variant="ghost"
                          class="resource-calendar-sidebar__more" @click="node.pool.id != null && emit('loadMore', node.pool.id)">
              {{ node.failed ? '重新加载资源' : '加载更多资源' }}
            </SystemButton>
            <p v-else-if="!node.resources.length" class="resource-calendar-sidebar__hint">暂无资源</p>
          </div>
        </li>
      </ul>
    </div>
    <SystemPagination :page-num="pageNum" :page-size="pageSize" :total="total"
                      @update:page-num="emit('update:pageNum', $event)"
                      @update:page-size="emit('update:pageSize', $event)" @change="emit('pageChange')"/>
  </section>
</template>

<style scoped>
.resource-calendar-sidebar {
  --system-tree-toggle-size: 18px;
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  min-width: 0;
  color: var(--hk-text, #16324a);
}

.resource-calendar-sidebar__heading {
  flex: none;
  margin-bottom: 14px;
}

.resource-calendar-sidebar__title {
  margin: 0;
  color: var(--hk-text, #16324a);
  font-size: 15px;
  font-weight: 700;
}

.resource-calendar-sidebar__filters {
  display: flex;
  flex: none;
  flex-direction: column;
  gap: 10px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--hk-panel-border, #dce6ee);
}

.resource-calendar-sidebar__field {
  display: flex;
  flex-direction: column;
  min-width: 0;
  gap: 6px;
  color: var(--hk-text, #16324a);
  font-size: 13px;
  font-weight: 600;
}

.resource-calendar-sidebar__field input {
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  border: 1px solid var(--hk-panel-border, #c9dbe9);
  border-radius: var(--hk-radius-md, 10px);
  padding: 9px 11px;
  background: var(--hk-panel-solid, #fbfdff);
  color: var(--hk-text, #16324a);
  font: inherit;
  font-weight: 500;
}

.resource-calendar-sidebar__field input:focus-visible {
  outline: 2px solid var(--hk-primary, #0099cc);
  outline-offset: 2px;
}

.resource-calendar-sidebar__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
}

.resource-calendar-sidebar__tree {
  flex: 1 1 0;
  min-height: 0;
  overflow-y: auto;
  overscroll-behavior: contain;
  padding-block: 12px;
  scrollbar-width: thin;
}

.resource-calendar-sidebar__pools,
.resource-calendar-sidebar__resource-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.resource-calendar-sidebar__pool + .resource-calendar-sidebar__pool {
  margin-top: 8px;
}

.resource-calendar-sidebar__pool-row {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
}

.resource-calendar-sidebar__node {
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  gap: 3px;
  padding: 10px;
  border: 1px solid transparent;
  border-radius: 8px;
  color: var(--hk-text, #16324a);
  background: transparent;
  font: inherit;
  text-align: left;
  cursor: pointer;
}

.resource-calendar-sidebar__node--pool {
  flex: 1 1 0;
  background: var(--hk-primary-soft, #f0f7fb);
}

.resource-calendar-sidebar__node:hover,
.resource-calendar-sidebar__node.is-selected {
  background: var(--hk-primary-soft, #e8f4fb);
  border-color: var(--hk-primary, #0099cc);
}

.resource-calendar-sidebar__node.is-selected .resource-calendar-sidebar__name {
  color: var(--hk-primary, #007da8);
}

.resource-calendar-sidebar__node:focus-visible {
  outline: 2px solid var(--hk-primary, #0099cc);
  outline-offset: 1px;
}

.resource-calendar-sidebar__node:disabled {
  opacity: .6;
  cursor: not-allowed;
}

.resource-calendar-sidebar__name,
.resource-calendar-sidebar__code {
  display: block;
  width: 100%;
  overflow-wrap: anywhere;
  line-height: 1.5;
}

.resource-calendar-sidebar__name {
  font-size: 13px;
  font-weight: 600;
}

.resource-calendar-sidebar__code {
  color: var(--hk-text-secondary, #536b7d);
  font-size: 12px;
  font-weight: 400;
}

.resource-calendar-sidebar__resources {
  margin-left: 25px;
  padding-left: 10px;
  border-left: 1px solid var(--hk-panel-border, #dce6ee);
}

.resource-calendar-sidebar__resource-list {
  padding-top: 4px;
}

.resource-calendar-sidebar__resource-list li + li {
  margin-top: 2px;
}

.resource-calendar-sidebar__hint,
.resource-calendar-sidebar__empty {
  margin: 0;
  padding: 12px 10px;
  color: var(--hk-text-secondary, #536b7d);
  font-size: 12px;
  line-height: 1.6;
}

.resource-calendar-sidebar__empty {
  padding-block: 28px;
  text-align: center;
}

.resource-calendar-sidebar__more {
  margin-block: 6px;
}

.resource-calendar-sidebar :deep(.system-pagination) {
  flex: none;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.resource-calendar-sidebar :deep(.system-pagination__controls) {
  width: 100%;
}
</style>

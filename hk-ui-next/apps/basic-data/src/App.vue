<script lang="ts" setup>
import {computed, provide} from 'vue'
import {SystemPromptHost} from '@hk/ui'
import {RouterLink, RouterView} from 'vue-router'
import {SYSTEM_PAGE_ACCESS_KEY} from '../../system/src/composables/systemPageAccess'
import {SYSTEM_BUTTON_ACCESS_KEY, vSystemButtonAccess} from '../../system/src/directives/systemButtonAccess'
import {vSystemColumnAccess} from '../../system/src/directives/systemColumnAccess'
import {vSystemTableLayout} from '../../system/src/directives/systemTableLayout'
import {vSystemTableSort} from '../../system/src/directives/systemTableSort'
import {vSystemTableTruncate} from '../../system/src/directives/systemTableTruncate'

const unrestrictedButtonAccess = computed(() => ({
  buttonIds: [],
  buttons: [],
  loaded: true,
  unrestricted: true
}))
const unrestrictedColumnAccess = computed(() => ({
  columns: [],
  loaded: true,
  unrestricted: true,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
}))

provide(SYSTEM_BUTTON_ACCESS_KEY, unrestrictedButtonAccess)
provide(SYSTEM_PAGE_ACCESS_KEY, computed(() => ({
  columns: [],
  columnCodes: [],
  loaded: true,
  unrestricted: true,
  showAssociationColumnsInTable: false,
  associationColumnCodes: []
})))

function handleTableSortChange(event: Event) {
  const table = event.target instanceof HTMLTableElement ? event.target : null
  const pageRoot = table?.closest<HTMLElement>('.basic-data-content')
  const searchButton = Array.from(
      pageRoot?.querySelectorAll<HTMLButtonElement>('[data-button-name="查询"]') || []
  ).find(button => !button.disabled && button.offsetParent !== null)
  searchButton?.click()
}
</script>

<template>
  <div class="item-app system-main">
    <nav aria-label="基础资料导航" class="item-navigation">
      <RouterLink to="/production-lines">产线管理</RouterLink>
      <RouterLink to="/organizations">组织管理</RouterLink>
      <RouterLink to="/warehouses">仓库管理</RouterLink>
      <RouterLink to="/customers">客户管理</RouterLink>
      <RouterLink to="/product-groups">产品组管理</RouterLink>
      <RouterLink to="/items">物料主数据</RouterLink>
      <RouterLink to="/item-substitutes">物料替代料</RouterLink>
      <RouterLink to="/item-specifications">物料规格</RouterLink>
      <RouterLink to="/product-group-specifications">产品组规格</RouterLink>
      <RouterLink to="/equipments">设备管理</RouterLink>
      <RouterLink to="/tools">工具管理</RouterLink>
      <RouterLink to="/ibp/standard-bom-data">标准BOM数据</RouterLink>
    </nav>
    <main v-system-button-access="unrestrictedButtonAccess" v-system-column-access="unrestrictedColumnAccess"
          v-system-table-layout v-system-table-sort v-system-table-truncate class="basic-data-content system-content"
          @system-table-sort-change="handleTableSortChange">
      <RouterView/>
    </main>
  </div>
  <SystemPromptHost/>
</template>

<style scoped>
.item-app {
  height: 100vh;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #f1f5f9;
}

.basic-data-content {
  padding: 20px 30px;
}

.basic-data-content :deep(.basic-data-page) {
  flex: 1 1 auto;
  min-height: 0;
  overflow: hidden;
}

.item-navigation {
  flex: 0 0 auto;
  display: flex;
  gap: 4px;
  padding: 10px 30px;
  border-bottom: 1px solid #dbe4ee;
  background: #fff;
}

.item-navigation a {
  min-height: 36px;
  display: inline-flex;
  align-items: center;
  padding: 0 14px;
  border-radius: 6px;
  color: #475569;
  font-size: 13px;
  font-weight: 700;
}

.item-navigation a:hover {
  background: #f0f9ff;
  color: #0369a1;
}

.item-navigation a.router-link-active {
  background: #e0f2fe;
  color: #0369a1;
}

@media (max-width: 720px) {
  .basic-data-content {
    padding: 14px 12px;
  }

  .item-navigation {
    padding-inline: 12px;
  }
}
</style>

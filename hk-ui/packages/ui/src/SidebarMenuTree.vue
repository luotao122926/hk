<script lang="ts" setup>
import type {PermissionMenu} from '@hk/core'
import type {PermissionSidebarMenuEntry} from './permission-sidebar'
import SidebarCollapse from './SidebarCollapse.vue'

defineProps<{
  entry: PermissionSidebarMenuEntry
  collapsed: boolean
  isMenuCollapsed: (menu: PermissionMenu) => boolean
}>()
</script>

<template>
  <section :style="{'--sidebar-menu-depth': entry.depth}" class="sidebar-menu">
    <slot :entry="entry" name="trigger"/>
    <SidebarCollapse :open="!collapsed && !isMenuCollapsed(entry.menu)">
      <slot :entry="entry" name="pages"/>
      <SidebarMenuTree v-for="child in entry.children" :key="child.menu.menuId" :collapsed="collapsed"
                       :entry="child" :is-menu-collapsed="isMenuCollapsed">
        <template #trigger="scope">
          <slot name="trigger" v-bind="scope"/>
        </template>
        <template #pages="scope">
          <slot name="pages" v-bind="scope"/>
        </template>
      </SidebarMenuTree>
    </SidebarCollapse>
  </section>
</template>

<style scoped>
.sidebar-menu {
  min-width: 0;
  margin-bottom: 10px;
}

.sidebar-menu > .sidebar-collapse :deep(.sidebar-collapse__content > .sidebar-menu) {
  margin-top: 6px;
}

.sidebar-menu > .sidebar-collapse :deep(.sidebar-collapse__content > .sidebar-menu:last-child) {
  margin-bottom: 0;
}
</style>

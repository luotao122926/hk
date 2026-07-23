<script lang="ts" setup>
import {onMounted} from 'vue'
import {RouterLink} from 'vue-router'
import {permissionPageLocation, usePermissionNavigation} from '../composables/usePermissionNavigation'

const navigation = usePermissionNavigation()
onMounted(() => navigation.load())
</script>

<template>
  <aside class="permission-sidebar">
    <div class="permission-sidebar__brand">
      <div class="permission-sidebar__logo">HK</div>
      <div>
        <strong>系统工作台</strong>
        <span>Permission workspace</span>
      </div>
    </div>

    <label class="permission-sidebar__system">
      <span>当前系统</span>
      <select v-model="navigation.selectedSystemId" @change="navigation.selectSystem(navigation.selectedSystemId)">
        <option v-for="system in navigation.systems" :key="system.systemId" :value="String(system.systemId)">
          {{ system.name }}
        </option>
      </select>
    </label>

    <nav aria-label="系统菜单" class="permission-sidebar__nav">
      <section v-for="menu in navigation.menus" :key="menu.menuId" class="permission-menu">
        <p class="permission-menu__title">{{ menu.name }}</p>
        <RouterLink
            v-for="page in menu.pages"
            :key="page.pageId"
            :class="{'permission-page--active': navigation.isActive(page)}"
            :to="permissionPageLocation({system: navigation.selectedSystem!, menu, page})"
            class="permission-page"
        >
          <span class="permission-page__icon">{{ page.icon || '•' }}</span>
          <span>{{ page.name }}</span>
        </RouterLink>
      </section>
      <p v-if="!navigation.menus.length" class="permission-sidebar__empty">暂无可访问页面</p>
    </nav>
  </aside>
</template>

<style scoped>
.permission-sidebar {
  width: 270px;
  min-height: 100vh;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  background: #0b1726;
  color: #dbeafe;
}

.permission-sidebar__brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 8px 8px 18px;
  border-bottom: 1px solid rgba(226, 232, 240, .12);
}

.permission-sidebar__logo {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  background: #22c55e;
  color: #052e16;
  font-weight: 900;
}

.permission-sidebar__brand strong,
.permission-sidebar__brand span {
  display: block;
}

.permission-sidebar__brand span {
  margin-top: 3px;
  color: rgba(219, 234, 254, .6);
  font-size: 11px;
}

.permission-sidebar__system {
  display: grid;
  gap: 6px;
  padding: 0 8px;
  color: #94a3b8;
  font-size: 12px;
}

.permission-sidebar__system select {
  min-height: 36px;
  padding: 0 10px;
  border: 1px solid rgba(148, 163, 184, .28);
  border-radius: 6px;
  background: #142337;
  color: #f8fafc;
}

.permission-sidebar__nav {
  display: grid;
  gap: 16px;
}

.permission-menu {
  display: grid;
  gap: 4px;
}

.permission-menu__title {
  margin: 0 8px 4px;
  color: #94a3b8;
  font-size: 11px;
  font-weight: 800;
}

.permission-page {
  display: flex;
  align-items: center;
  gap: 9px;
  min-height: 36px;
  padding: 0 10px;
  border-radius: 6px;
  color: #cbd5e1;
  font-size: 13px;
  text-decoration: none;
}

.permission-page:hover,
.permission-page--active {
  background: rgba(34, 197, 94, .15);
  color: #fff;
}

.permission-page__icon {
  width: 20px;
  color: #86efac;
  text-align: center;
}

.permission-sidebar__empty {
  margin: 8px;
  color: #94a3b8;
  font-size: 13px;
}

@media (max-width: 960px) {
  .permission-sidebar {
    width: 100%;
    min-height: auto;
  }
}
</style>

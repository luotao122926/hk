<script lang="ts" setup>
import {computed, reactive} from 'vue'
import {RouterLink, useRoute} from 'vue-router'

interface SystemMenuItem {
  title: string
  path: string
  icon: string
}

interface SystemMenuGroup {
  title: string
  icon: string
  children: SystemMenuItem[]
}

const route = useRoute()

const menuGroups: SystemMenuGroup[] = [
  {
    title: '系统管理',
    icon: 'HK',
    children: [
      {title: '用户管理', path: '/users', icon: 'U'},
      {title: '角色管理', path: '/roles', icon: 'R'},
      {title: '部门管理', path: '/depts', icon: 'D'},
      {title: '岗位管理', path: '/posts', icon: 'P'}
    ]
  },
  {
    title: '配置中心',
    icon: 'CF',
    children: [
      {title: '菜单管理', path: '/menus', icon: 'M'},
      {title: '页面管理', path: '/pages', icon: 'PG'},
      {title: '按钮管理', path: '/buttons', icon: 'B'},
      {title: '列管理', path: '/columns', icon: 'CL'},
      {title: '系统模块管理', path: '/systems', icon: 'S'},
      {title: '参数配置', path: '/configs', icon: 'C'},
      {title: '字典管理', path: '/dicts', icon: 'T'},
      {title: '通知公告', path: '/notices', icon: 'N'}
    ]
  },
  {
    title: '系统工具',
    icon: 'TL',
    children: [
      {title: '计算规则', path: '/calculation-rules', icon: 'FX'}
    ]
  },
  {
    title: '日志审计',
    icon: 'LG',
    children: [
      {title: '操作日志', path: '/operlogs', icon: 'O'},
      {title: '登录日志', path: '/logininfor', icon: 'L'}
    ]
  }
]

const activeGroupTitle = computed(() => {
  return menuGroups.find((group) => group.children.some((item) => isActive(item.path)))?.title || menuGroups[0]?.title
})

const expandedGroups = reactive<Record<string, boolean>>(
    Object.fromEntries(menuGroups.map((group) => [group.title, group.title === activeGroupTitle.value]))
)

function isActive(path: string) {
  return route.path === path || route.path.startsWith(`${path}/`)
}

function isGroupActive(group: SystemMenuGroup) {
  return group.children.some((item) => isActive(item.path))
}

function isExpanded(group: SystemMenuGroup) {
  return expandedGroups[group.title] || isGroupActive(group)
}

function toggleGroup(group: SystemMenuGroup) {
  expandedGroups[group.title] = !isExpanded(group)
}
</script>

<template>
  <aside class="system-sidebar">
    <div class="system-sidebar__brand">
      <div class="system-sidebar__logo">HK</div>
      <div>
        <strong>系统管理</strong>
        <span>Admin Console</span>
      </div>
    </div>

    <nav aria-label="系统菜单" class="system-sidebar__nav">
      <section v-for="group in menuGroups" :key="group.title" class="system-menu-group">
        <button
            :aria-expanded="isExpanded(group)"
            :class="{ 'system-menu-group__trigger--active': isGroupActive(group) }"
            class="system-menu-group__trigger"
            type="button"
            @click="toggleGroup(group)"
        >
          <span class="system-menu-group__icon">{{ group.icon }}</span>
          <strong>{{ group.title }}</strong>
          <span :class="{ 'is-open': isExpanded(group) }" class="system-menu-group__chevron">⌄</span>
        </button>

        <Transition name="system-submenu">
          <div v-show="isExpanded(group)" class="system-submenu">
            <RouterLink
                v-for="item in group.children"
                :key="item.path"
                :class="{ 'system-menu-item--active': isActive(item.path) }"
                :to="item.path"
                class="system-menu-item"
            >
              <span class="system-menu-item__icon">{{ item.icon }}</span>
              <span>{{ item.title }}</span>
            </RouterLink>
          </div>
        </Transition>
      </section>
    </nav>
  </aside>
</template>

<style scoped>
.system-sidebar {
  width: 278px;
  min-height: 100vh;
  padding: 22px 16px;
  display: flex;
  flex-direction: column;
  gap: 22px;
  background: radial-gradient(circle at 18% 8%, rgba(34, 197, 94, 0.16), transparent 34%),
  linear-gradient(180deg, #07111f 0%, #0b1726 62%, #111827 100%);
  color: #dbeafe;
  box-shadow: 18px 0 45px rgba(15, 23, 42, 0.16);
}

.system-sidebar__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 10px 18px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.1);
}

.system-sidebar__logo {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #22c55e, #38bdf8);
  color: #052e16;
  font-weight: 900;
}

.system-sidebar__brand strong,
.system-sidebar__brand span {
  display: block;
}

.system-sidebar__brand span {
  margin-top: 4px;
  color: rgba(219, 234, 254, 0.62);
  font-size: 12px;
}

.system-sidebar__nav {
  display: grid;
  gap: 10px;
}

.system-menu-group {
  display: grid;
  gap: 6px;
}

.system-menu-group__trigger {
  width: 100%;
  display: grid;
  grid-template-columns: 38px 1fr 18px;
  align-items: center;
  gap: 10px;
  border: 0;
  border-radius: 18px;
  padding: 11px 12px;
  background: transparent;
  color: rgba(219, 234, 254, 0.84);
  cursor: pointer;
  text-align: left;
}

.system-menu-group__trigger strong {
  font-size: 16px;
  font-weight: 900;
  letter-spacing: 0.02em;
}

.system-menu-group__trigger:hover,
.system-menu-group__trigger--active {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.system-menu-group__icon {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.1);
  font-size: 11px;
  font-weight: 900;
}

.system-menu-group__chevron {
  color: rgba(219, 234, 254, 0.62);
  font-size: 18px;
  transition: transform 0.2s ease;
}

.system-menu-group__chevron.is-open {
  transform: rotate(180deg);
}

.system-submenu {
  display: grid;
  gap: 4px;
  padding: 2px 0 4px 42px;
}

.system-menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 10px;
  border-radius: 14px;
  color: rgba(219, 234, 254, 0.74);
  font-size: 13px;
  font-weight: 700;
  text-decoration: none;
  transition: background 0.2s ease,
  color 0.2s ease,
  transform 0.2s ease;
}

.system-menu-item:hover,
.system-menu-item--active {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  transform: translateX(2px);
}

.system-menu-item--active {
  box-shadow: inset 3px 0 0 #22c55e;
}

.system-menu-item__icon {
  width: 26px;
  height: 26px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.08);
  font-size: 11px;
  font-weight: 900;
}

.system-submenu-enter-active,
.system-submenu-leave-active {
  transition: opacity 0.18s ease,
  transform 0.18s ease;
}

.system-submenu-enter-from,
.system-submenu-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

@media (max-width: 960px) {
  .system-sidebar {
    width: 100%;
    min-height: auto;
  }
}
</style>


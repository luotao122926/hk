<script setup lang="ts">
import { RouterLink, useRoute } from 'vue-router'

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
    icon: '⚙',
    children: [
      { title: '工作台', path: '/workspace', icon: '⌂' },
      { title: '用户管理', path: '/users', icon: '◎' },
      { title: '角色管理', path: '/roles', icon: '◍' },
      { title: '部门管理', path: '/depts', icon: '◇' },
      { title: '岗位管理', path: '/posts', icon: '□' }
    ]
  },
  {
    title: '配置中心',
    icon: '✦',
    children: [
      { title: '菜单管理', path: '/menus', icon: '☷' },
      { title: '参数配置', path: '/configs', icon: '◫' },
      { title: '字典管理', path: '/dicts', icon: '▤' },
      { title: '通知公告', path: '/notices', icon: '◌' }
    ]
  },
  {
    title: '日志审计',
    icon: '◷',
    children: [
      { title: '操作日志', path: '/operlogs', icon: '≡' },
      { title: '登录日志', path: '/logininfor', icon: '↗' }
    ]
  }
]

function isActive(path: string) {
  return route.path === path || route.path.startsWith(`${path}/`)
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

    <nav class="system-sidebar__nav" aria-label="系统菜单">
      <section v-for="group in menuGroups" :key="group.title" class="system-menu-group">
        <div class="system-menu-group__title">
          <span>{{ group.icon }}</span>
          <strong>{{ group.title }}</strong>
        </div>
        <RouterLink
          v-for="item in group.children"
          :key="item.path"
          class="system-menu-item"
          :class="{ 'system-menu-item--active': isActive(item.path) }"
          :to="item.path"
        >
          <span class="system-menu-item__icon">{{ item.icon }}</span>
          <span>{{ item.title }}</span>
        </RouterLink>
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
  background:
    radial-gradient(circle at 18% 8%, rgba(34, 197, 94, 0.16), transparent 34%),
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
  gap: 18px;
}

.system-menu-group {
  display: grid;
  gap: 6px;
}

.system-menu-group__title {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 12px 8px;
  color: rgba(219, 234, 254, 0.68);
  font-size: 13px;
}

.system-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 16px;
  color: rgba(219, 234, 254, 0.86);
  transition:
    background 0.2s ease,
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
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 13px;
  background: rgba(255, 255, 255, 0.1);
}

@media (max-width: 960px) {
  .system-sidebar {
    width: 100%;
    min-height: auto;
  }
}
</style>

<script setup lang="ts">
import type { PlatformMenuItem } from '../types'

defineProps<{
  menus: PlatformMenuItem[]
}>()

const emit = defineEmits<{
  select: [item: PlatformMenuItem]
}>()
</script>

<template>
  <aside class="platform-sidebar">
    <div class="platform-sidebar__brand">
      <div class="platform-sidebar__logo">HK</div>
      <div>
        <strong>华科平台</strong>
        <span>Cloud Portal</span>
      </div>
    </div>

    <nav class="platform-sidebar__nav" aria-label="平台菜单">
      <button
        v-for="item in menus"
        :key="item.key"
        type="button"
        class="platform-menu-item"
        :class="{ 'platform-menu-item--active': item.active }"
        @click="emit('select', item)"
      >
        <span class="platform-menu-item__icon" aria-hidden="true">{{ item.icon }}</span>
        <span class="platform-menu-item__content">
          <strong>{{ item.title }}</strong>
          <small>{{ item.description }}</small>
        </span>
      </button>
    </nav>

    <div class="platform-sidebar__status">
      <span class="platform-sidebar__status-dot" />
      <div>
        <strong>Gateway Online</strong>
        <small>统一网关转发中</small>
      </div>
    </div>
  </aside>
</template>

<style scoped>
.platform-sidebar {
  width: 276px;
  min-height: 100vh;
  padding: 22px 16px;
  display: flex;
  flex-direction: column;
  gap: 22px;
  background:
    radial-gradient(circle at 20% 10%, rgba(20, 184, 166, 0.18), transparent 32%),
    linear-gradient(180deg, #07111f 0%, #0c1727 58%, #111827 100%);
  color: #dbeafe;
  box-shadow: 18px 0 45px rgba(15, 23, 42, 0.16);
}

.platform-sidebar__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 10px 18px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.1);
}

.platform-sidebar__brand strong,
.platform-sidebar__status strong,
.platform-menu-item strong {
  display: block;
}

.platform-sidebar__brand span,
.platform-sidebar__status small,
.platform-menu-item small {
  display: block;
  margin-top: 4px;
  color: rgba(219, 234, 254, 0.62);
  font-size: 12px;
}

.platform-sidebar__logo {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 16px;
  background: linear-gradient(135deg, #14b8a6, #38bdf8);
  color: #022c22;
  font-weight: 900;
  letter-spacing: -0.04em;
}

.platform-sidebar__nav {
  display: grid;
  gap: 8px;
}

.platform-menu-item {
  width: 100%;
  border: 0;
  border-radius: 16px;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: transparent;
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
  transition:
    background 0.2s ease,
    transform 0.2s ease,
    color 0.2s ease;
}

.platform-menu-item:hover,
.platform-menu-item--active {
  background: rgba(255, 255, 255, 0.1);
  transform: translateX(2px);
}

.platform-menu-item--active {
  box-shadow: inset 3px 0 0 #2dd4bf;
}

.platform-menu-item__icon {
  width: 38px;
  height: 38px;
  flex: 0 0 38px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.1);
  font-size: 18px;
}

.platform-menu-item__content {
  min-width: 0;
}

.platform-sidebar__status {
  margin-top: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  border: 1px solid rgba(45, 212, 191, 0.18);
  border-radius: 18px;
  background: rgba(20, 184, 166, 0.08);
}

.platform-sidebar__status-dot {
  width: 10px;
  height: 10px;
  border-radius: 999px;
  background: #2dd4bf;
  box-shadow: 0 0 0 6px rgba(45, 212, 191, 0.12);
}

@media (max-width: 920px) {
  .platform-sidebar {
    width: 100%;
    min-height: auto;
  }
}
</style>

<script lang="ts" setup>
import {onBeforeUnmount, reactive, shallowRef, useTemplateRef, watch} from 'vue'
import {RouterLink} from 'vue-router'
import type {FavoritePage} from '@hk/core'
import SystemIcon from './SystemIcon.vue'
import {favoritePageLocation} from '../composables/useSystemFavorites'

const props = defineProps<{
  favorites: readonly FavoritePage[]
  collapsed: boolean
  loading?: boolean
}>()

const emit = defineEmits<{
  contextmenu: [event: MouseEvent, favorite: FavoritePage]
}>()

const expanded = shallowRef(true)
const root = useTemplateRef<HTMLElement>('root')
const collapsedPanel = reactive({open: false, left: 0, top: 0})
let closeTimer: ReturnType<typeof setTimeout> | undefined

function openCollapsedPanel() {
  if (!props.collapsed) {
    return
  }
  if (closeTimer) {
    clearTimeout(closeTimer)
  }
  const rect = root.value?.getBoundingClientRect()
  if (!rect) {
    return
  }
  collapsedPanel.left = Math.min(rect.right + 8, window.innerWidth - 230)
  collapsedPanel.top = Math.max(8, Math.min(rect.top, window.innerHeight - 260))
  collapsedPanel.open = true
}

function scheduleCloseCollapsedPanel() {
  if (closeTimer) {
    clearTimeout(closeTimer)
  }
  closeTimer = setTimeout(() => {
    collapsedPanel.open = false
  }, 120)
}

onBeforeUnmount(() => {
  if (closeTimer) {
    clearTimeout(closeTimer)
  }
})

watch(() => props.collapsed, (collapsed) => {
  if (!collapsed) {
    collapsedPanel.open = false
  }
})
</script>

<template>
  <section ref="root" class="system-favorites" @pointerenter="openCollapsedPanel"
           @pointerleave="scheduleCloseCollapsedPanel">
    <button
        :aria-expanded="expanded"
        :title="collapsed ? '我的收藏' : undefined"
        class="system-favorites__trigger"
        type="button"
        @click="expanded = !expanded"
    >
      <span aria-hidden="true" class="system-favorites__star">★</span>
      <span class="system-favorites__title">我的收藏</span>
      <span v-if="favorites.length" class="system-favorites__count">{{ favorites.length }}</span>
      <span :class="{'is-collapsed': !expanded}" aria-hidden="true" class="system-favorites__chevron">⌄</span>
    </button>

    <Transition name="permission-submenu">
      <div v-show="expanded" class="system-favorites__pages">
        <RouterLink
            v-for="favorite in favorites"
            :key="favorite.favoriteId"
            :title="collapsed ? favorite.pageName : undefined"
            :to="favoritePageLocation(favorite)"
            class="system-favorites__page"
            @contextmenu.prevent.stop="emit('contextmenu', $event, favorite)"
        >
          <SystemIcon :value="favorite.pageIcon || favorite.pagePath || favorite.pageName"
                      class="system-favorites__icon"/>
          <span class="system-favorites__text">{{ favorite.pageName }}</span>
          <span aria-hidden="true" class="system-favorites__saved">★</span>
        </RouterLink>
        <p v-if="loading" class="system-favorites__empty">正在加载...</p>
        <p v-else-if="!favorites.length" class="system-favorites__empty">暂无收藏页面</p>
      </div>
    </Transition>
  </section>

  <Teleport to="body">
    <div
        v-if="collapsed && collapsedPanel.open"
        :style="{left: `${collapsedPanel.left}px`, top: `${collapsedPanel.top}px`}"
        class="system-favorites-popover"
        @pointerenter="openCollapsedPanel"
        @pointerleave="scheduleCloseCollapsedPanel"
    >
      <p class="system-favorites-popover__title">我的收藏</p>
      <div class="system-favorites-popover__list">
        <RouterLink
            v-for="favorite in favorites"
            :key="favorite.favoriteId"
            :to="favoritePageLocation(favorite)"
            class="system-favorites-popover__page"
            @contextmenu.prevent.stop="emit('contextmenu', $event, favorite)"
        >
          <SystemIcon :value="favorite.pageIcon || favorite.pagePath || favorite.pageName"/>
          <span>{{ favorite.pageName }}</span>
        </RouterLink>
        <p v-if="loading" class="system-favorites-popover__empty">正在加载...</p>
        <p v-else-if="!favorites.length" class="system-favorites-popover__empty">暂无收藏页面</p>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.system-favorites {
  display: grid;
  gap: 5px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.1);
}

.system-favorites__trigger {
  width: 100%;
  min-height: 42px !important;
  height: auto !important;
  display: grid;
  grid-template-columns: 30px 1fr auto 18px;
  align-items: center;
  gap: 8px;
  padding: 0 10px !important;
  border: 0;
  border-radius: 12px !important;
  background: rgba(255, 255, 255, 0.05);
  color: rgba(219, 234, 254, 0.92);
  text-align: left;
  cursor: pointer;
}

.system-favorites__trigger:hover {
  background: rgba(255, 255, 255, 0.11);
  color: #ffffff;
}

.system-favorites__star,
.system-favorites__saved {
  color: #facc15;
  font-size: 15px;
  text-align: center;
}

.system-favorites__title {
  min-width: 0;
  overflow: hidden;
  font-size: 14px;
  font-weight: 900;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-favorites__count {
  min-width: 20px;
  color: rgba(219, 234, 254, 0.62);
  font-size: 12px;
  text-align: center;
}

.system-favorites__chevron {
  width: 18px;
  height: 18px;
  display: grid;
  place-items: center;
  justify-self: center;
  align-self: center;
  font-size: 0;
  line-height: 1;
  color: rgba(219, 234, 254, 0.62);
  transform-origin: center;
  transition: transform 0.18s ease;
}

.system-favorites__chevron::before {
  width: 6px;
  height: 6px;
  box-sizing: border-box;
  border-right: 1.5px solid currentColor;
  border-bottom: 1.5px solid currentColor;
  content: '';
  transform: translateY(-2px) rotate(45deg);
}

.system-favorites__chevron.is-collapsed {
  transform: rotate(-90deg);
}

.system-favorites__pages {
  display: grid;
  gap: 4px;
}

.system-favorites__page {
  min-width: 0;
  min-height: 36px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 10px 0 18px;
  border-radius: 11px;
  color: rgba(219, 234, 254, 0.76);
  font-size: 13px;
  font-weight: 700;
  text-decoration: none;
  transition: background 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

.system-favorites__page:hover,
.system-favorites__page.router-link-active {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
  transform: translateX(2px);
}

.system-favorites__icon {
  flex: 0 0 auto;
}

.system-favorites__text {
  min-width: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-favorites__saved {
  flex: 0 0 auto;
  font-size: 12px;
}

.system-favorites__empty {
  margin: 5px 10px 3px 18px;
  color: rgba(219, 234, 254, 0.56);
  font-size: 12px;
}

.system-favorites__trigger:focus-visible,
.system-favorites__page:focus-visible {
  outline: 2px solid #38bdf8;
  outline-offset: 2px;
}

.system-favorites-popover {
  position: fixed;
  z-index: 2100;
  width: 220px;
  max-height: 252px;
  padding: 8px;
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 10px;
  background: #ffffff;
  color: #334155;
  box-shadow: 0 16px 36px rgba(15, 23, 42, 0.2);
}

.system-favorites-popover__title {
  margin: 0;
  padding: 7px 9px 9px;
  border-bottom: 1px solid #e2e8f0;
  color: #0f172a;
  font-size: 13px;
  font-weight: 900;
}

.system-favorites-popover__list {
  max-height: 205px;
  padding-top: 5px;
  overflow-y: auto;
  scrollbar-width: thin;
}

.system-favorites-popover__page {
  min-height: 36px;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 9px;
  border-radius: 7px;
  color: #475569;
  font-size: 13px;
  font-weight: 700;
  text-decoration: none;
}

.system-favorites-popover__page:hover,
.system-favorites-popover__page.router-link-active {
  background: #f0fdf4;
  color: #15803d;
}

.system-favorites-popover__empty {
  margin: 12px 9px;
  color: #94a3b8;
  font-size: 12px;
}

@media (min-width: 961px) {
  :global(.permission-sidebar.is-collapsed) .system-favorites__trigger {
    grid-template-columns: 1fr;
    justify-items: center;
    padding-inline: 0 !important;
  }

  :global(.permission-sidebar.is-collapsed) .system-favorites__title,
  :global(.permission-sidebar.is-collapsed) .system-favorites__count,
  :global(.permission-sidebar.is-collapsed) .system-favorites__chevron,
  :global(.permission-sidebar.is-collapsed) .system-favorites__text,
  :global(.permission-sidebar.is-collapsed) .system-favorites__saved,
  :global(.permission-sidebar.is-collapsed) .system-favorites__empty {
    display: none;
  }

  :global(.permission-sidebar.is-collapsed) .system-favorites__pages {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .system-favorites__chevron,
  .system-favorites__page {
    transition: none;
  }

  .system-favorites__page:hover {
    transform: none;
  }
}
</style>

<script lang="ts" setup>
import {computed, onBeforeUnmount, reactive, shallowRef, useTemplateRef, watch} from 'vue'
import type {FavoritePage} from '@hk/core'
import PlatformIcon from './PlatformIcon.vue'

const props = defineProps<{
  favorites: readonly FavoritePage[]
  selectedSystemId: string
  collapsed: boolean
  loading?: boolean
}>()

const emit = defineEmits<{
  select: [favorite: FavoritePage]
  contextmenu: [event: MouseEvent, favorite: FavoritePage]
}>()

const expanded = shallowRef(true)
const root = useTemplateRef<HTMLElement>('root')
const popover = reactive({open: false, left: 0, top: 0})
let closeTimer: ReturnType<typeof setTimeout> | undefined
const visibleFavorites = computed(() => {
  return props.favorites.filter(item => String(item.systemId) === props.selectedSystemId)
})

function openPopover() {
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
  popover.left = Math.min(rect.right + 8, window.innerWidth - 230)
  popover.top = Math.max(8, Math.min(rect.top, window.innerHeight - 260))
  popover.open = true
}

function scheduleClose() {
  if (closeTimer) {
    clearTimeout(closeTimer)
  }
  closeTimer = setTimeout(() => {
    popover.open = false
  }, 120)
}

watch(() => props.collapsed, collapsed => {
  if (!collapsed) {
    popover.open = false
  }
})
onBeforeUnmount(() => {
  if (closeTimer) {
    clearTimeout(closeTimer)
  }
})
</script>

<template>
  <section ref="root" class="platform-favorites" @pointerenter="openPopover" @pointerleave="scheduleClose">
    <button :aria-expanded="expanded" :title="collapsed ? '我的收藏' : undefined" class="platform-favorites__trigger"
            type="button" @click="expanded = !expanded">
      <span aria-hidden="true">★</span><strong>我的收藏</strong><small>{{ visibleFavorites.length }}</small>
      <i :class="{'is-collapsed': !expanded}" aria-hidden="true"></i>
    </button>
    <div v-show="expanded" class="platform-favorites__pages">
      <button v-for="favorite in visibleFavorites" :key="favorite.favoriteId" type="button"
              @click="emit('select', favorite)" @contextmenu.prevent.stop="emit('contextmenu', $event, favorite)">
        <PlatformIcon :value="favorite.pageIcon || favorite.pagePath || favorite.pageName"/>
        <span>{{ favorite.pageName }}</span><b aria-hidden="true">★</b>
      </button>
      <p v-if="loading">正在加载...</p>
      <p v-else-if="!visibleFavorites.length">暂无收藏页面</p>
    </div>
  </section>
  <Teleport to="body">
    <div v-if="collapsed && popover.open" :style="{left: `${popover.left}px`, top: `${popover.top}px`}"
         class="platform-favorites-popover" @pointerenter="openPopover" @pointerleave="scheduleClose">
      <strong>我的收藏</strong>
      <button v-for="favorite in visibleFavorites" :key="favorite.favoriteId" type="button"
              @click="emit('select', favorite)" @contextmenu.prevent.stop="emit('contextmenu', $event, favorite)">
        <PlatformIcon :value="favorite.pageIcon || favorite.pagePath || favorite.pageName"/>
        <span>{{ favorite.pageName }}</span>
      </button>
      <p v-if="loading">正在加载...</p>
      <p v-else-if="!visibleFavorites.length">暂无收藏页面</p>
    </div>
  </Teleport>
</template>

<style scoped>
.platform-favorites {
  display: grid;
  gap: 5px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(226, 232, 240, .1);
}

.platform-favorites__trigger {
  width: 100%;
  min-height: 42px;
  display: grid;
  grid-template-columns: 30px 1fr auto 18px;
  align-items: center;
  gap: 8px;
  padding: 0 10px;
  border: 0;
  border-radius: 12px;
  background: rgba(255, 255, 255, .05);
  color: #dbeafe;
  text-align: left;
  cursor: pointer;
}

.platform-favorites__trigger > span, .platform-favorites__pages b {
  color: #facc15;
  text-align: center;
}

.platform-favorites__trigger strong {
  overflow: hidden;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.platform-favorites__trigger small {
  color: rgba(219, 234, 254, .62);
}

.platform-favorites__trigger i {
  width: 7px;
  height: 7px;
  border-right: 1.5px solid currentColor;
  border-bottom: 1.5px solid currentColor;
  transform: rotate(45deg);
  transition: transform .18s ease;
}

.platform-favorites__trigger i.is-collapsed {
  transform: rotate(-45deg);
}

.platform-favorites__pages {
  display: grid;
  gap: 4px;
}

.platform-favorites__pages button {
  min-height: 36px;
  display: grid;
  grid-template-columns: 20px 1fr 18px;
  align-items: center;
  gap: 9px;
  padding: 0 10px 0 18px;
  border: 0;
  border-radius: 11px;
  background: transparent;
  color: rgba(219, 234, 254, .76);
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
}

.platform-favorites__pages button:hover {
  background: rgba(255, 255, 255, .1);
  color: #fff;
}

.platform-favorites__pages button span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.platform-favorites p {
  margin: 5px 10px 3px 18px;
  color: rgba(219, 234, 254, .56);
  font-size: 12px;
}

.platform-favorites-popover {
  position: fixed;
  z-index: 2100;
  width: 220px;
  max-height: 252px;
  padding: 8px;
  overflow-y: auto;
  border: 1px solid #dbe5ec;
  border-radius: 10px;
  background: #fff;
  color: #334155;
  box-shadow: 0 16px 36px rgba(15, 23, 42, .2);
}

.platform-favorites-popover > strong {
  display: block;
  padding: 7px 9px 9px;
  border-bottom: 1px solid #e2e8f0;
  font-size: 13px;
}

.platform-favorites-popover button {
  width: 100%;
  min-height: 36px;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 9px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: #475569;
  font-weight: 700;
  cursor: pointer;
}

.platform-favorites-popover button:hover {
  background: #f0fdf4;
  color: #15803d;
}

.platform-favorites-popover p {
  margin: 12px 9px;
  color: #94a3b8;
  font-size: 12px;
}

@media (min-width: 961px) {
  :global(.platform-sidebar.is-collapsed) .platform-favorites__trigger {
    grid-template-columns: 1fr;
    justify-items: center;
    padding: 0;
  }

  :global(.platform-sidebar.is-collapsed) .platform-favorites__trigger strong,
  :global(.platform-sidebar.is-collapsed) .platform-favorites__trigger small,
  :global(.platform-sidebar.is-collapsed) .platform-favorites__trigger i,
  :global(.platform-sidebar.is-collapsed) .platform-favorites__pages {
    display: none;
  }
}
</style>

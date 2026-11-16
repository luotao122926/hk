<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch} from 'vue'
import type {HistoryTab, HistoryTabAction} from './history-tabs'

const props = withDefaults(defineProps<{
  tabs: readonly HistoryTab[]
  activeId?: string
  homeLabel?: string
}>(), {homeLabel: '返回首页'})

const emit = defineEmits<{
  select: [tab: HistoryTab]
  close: [tab: HistoryTab]
  action: [action: HistoryTabAction, tab?: HistoryTab]
  home: []
}>()

const list = useTemplateRef<HTMLElement>('list')
const menu = computed(() => context.value.open)
const context = shallowRef({open: false, x: 0, y: 0, tabId: ''})

function findTab() {
  return props.tabs.find(tab => tab.id === context.value.tabId)
}

function closeMenu() {
  context.value = {...context.value, open: false}
}

function openMenu(event: MouseEvent, tab: HistoryTab) {
  const width = 176
  context.value = {
    open: true,
    x: Math.max(8, Math.min(event.clientX, innerWidth - width - 8)),
    y: Math.max(8, Math.min(event.clientY, innerHeight - 170)),
    tabId: tab.id
  }
}

function run(action: HistoryTabAction) {
  const tab = findTab()
  closeMenu()
  emit('action', action, tab)
}

function scrollActive() {
  nextTick(() => Array.from(list.value?.querySelectorAll<HTMLElement>('[data-tab-id]') || [])
      .find(element => element.dataset.tabId === props.activeId)
      ?.scrollIntoView({block: 'nearest', inline: 'nearest'}))
}

function escape(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    closeMenu()
  }
}

watch(() => props.activeId, scrollActive, {immediate: true})
onMounted(() => {
  document.addEventListener('click', closeMenu)
  window.addEventListener('keydown', escape)
})
onBeforeUnmount(() => {
  document.removeEventListener('click', closeMenu)
  window.removeEventListener('keydown', escape)
})
</script>

<template>
  <nav aria-label="访问历史页面" class="hk-history-tabs">
    <button :aria-label="homeLabel" class="hk-history-tabs__home" type="button" @click="emit('home')">⌂</button>
    <div ref="list" class="hk-history-tabs__list" role="tablist">
      <div v-for="tab in tabs" :key="tab.id" :class="{'is-active': tab.id === activeId}" :data-tab-id="tab.id"
           class="hk-history-tabs__item" @contextmenu.prevent="openMenu($event, tab)">
        <button :aria-selected="tab.id === activeId" class="hk-history-tabs__tab" role="tab" type="button"
                @click="emit('select', tab)">
          <span class="hk-history-tabs__title">{{ tab.title }}</span>
        </button>
        <button :aria-label="`关闭${tab.title}`" class="hk-history-tabs__close" type="button"
                @click.stop="emit('close', tab)">×
        </button>
      </div>
    </div>
  </nav>
  <Teleport to="body">
    <div v-if="menu" :style="{left: `${context.x}px`, top: `${context.y}px`}" class="hk-history-tabs__menu" @click.stop
         @contextmenu.prevent>
      <button type="button" @click="run('refresh')">刷新</button>
      <button type="button" @click="run('close-current')">关闭当前页面</button>
      <button :disabled="tabs.length <= 1" type="button" @click="run('close-others')">关闭其他页面</button>
      <button type="button" @click="run('close-all')">关闭所有页面</button>
    </div>
  </Teleport>
</template>

<style scoped>
.hk-history-tabs {
  height: 40px;
  min-height: 40px;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  min-width: 0;
  background: #ffffff;
  border-bottom: 1px solid #cbd5e1;
}

.hk-history-tabs__home {
  width: 58px;
  height: 39px;
  flex: 0 0 58px;
  display: grid;
  place-items: center;
  box-sizing: border-box;
  border: 0;
  border-right: 1px solid #e2e8f0;
  background: transparent;
  color: #64748b;
  font-size: 25px;
  line-height: 1;
  cursor: pointer;
}

.hk-history-tabs__list {
  min-width: 0;
  flex: 1 1 auto;
  height: 100%;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  padding-left: 4px;
  overflow-x: auto;
  scrollbar-width: none;
}

.hk-history-tabs__list::-webkit-scrollbar {
  display: none;
}

.hk-history-tabs__item {
  height: 32px;
  min-width: max-content;
  display: flex;
  align-items: stretch;
  box-sizing: border-box;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #f1f5f9;
  color: #475569;
}

.hk-history-tabs__item + .hk-history-tabs__item {
  margin-left: 4px;
}

.hk-history-tabs__item.is-active {
  border-color: #d8bc58;
  background: #fff7d6;
  color: #765b13;
}

.hk-history-tabs__tab,
.hk-history-tabs__close {
  height: 30px;
  min-height: 30px;
  border: 0;
  background: transparent;
  color: inherit;
  cursor: pointer;
}

.hk-history-tabs__tab {
  min-width: max-content;
  padding: 0 10px;
  display: inline-flex;
  align-items: center;
  font-size: 13px;
  font-weight: 600;
}

.hk-history-tabs__title {
  max-width: 150px;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hk-history-tabs__close {
  width: 22px;
  min-width: 22px;
  padding: 0;
  display: inline-grid;
  place-items: center;
  color: #64748b;
  font-size: 14px;
  line-height: 1;
}

.hk-history-tabs__close:hover {
  border-radius: 3px;
  background: #e2e8f0;
  color: #334155;
}

.hk-history-tabs__item.is-active .hk-history-tabs__close:hover {
  background: #f4e7a8;
  color: #765b13;
}

.hk-history-tabs__home:focus-visible,
.hk-history-tabs__tab:focus-visible,
.hk-history-tabs__close:focus-visible {
  outline: 2px solid #0ea5c6;
  outline-offset: -2px;
}

.hk-history-tabs__menu {
  position: fixed;
  z-index: 3000;
  width: 176px;
  padding: 6px;
  border: 1px solid #c9dbe9;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 14px 32px #0f172a2e;
}

.hk-history-tabs__menu button {
  width: 100%;
  height: 36px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  text-align: left;
  padding: 0 10px;
  cursor: pointer;
}

.hk-history-tabs__menu button:hover:not(:disabled) {
  background: #ecfeff;
  color: #0e7490;
}

.hk-history-tabs__menu button:disabled {
  color: #cbd5e1;
  cursor: not-allowed;
}

@media (max-width: 760px) {
  .hk-history-tabs {
    height: 38px;
    min-height: 38px;
  }

  .hk-history-tabs__home {
    width: 48px;
    flex-basis: 48px;
    height: 37px;
    font-size: 22px;
  }

  .hk-history-tabs__item {
    height: 30px;
  }

  .hk-history-tabs__tab, .hk-history-tabs__close {
    height: 28px;
    min-height: 28px;
  }
}
</style>

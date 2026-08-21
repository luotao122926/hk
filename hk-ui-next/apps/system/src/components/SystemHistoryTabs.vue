<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, reactive, useTemplateRef, watch} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {getSystemHistoryTabId, type SystemHistoryTab, useSystemHistoryTabs} from '../composables/useSystemHistoryTabs'

type ContextAction = 'refresh' | 'close-current' | 'close-others' | 'close-all'

const emit = defineEmits<{
  invalidate: [tabIds: string[]]
}>()

const route = useRoute()
const router = useRouter()
const tabList = useTemplateRef<HTMLElement>('tabList')
const {tabs, rememberRoute, removeTab, retainTab, clearTabs} = useSystemHistoryTabs()
const contextMenu = reactive({
  open: false,
  x: 0,
  y: 0,
  tabId: ''
})

const activeTabId = computed(() => getSystemHistoryTabId(route))

function closeContextMenu() {
  contextMenu.open = false
}

function findTab(tabId: string) {
  return tabs.value.find((item) => item.id === tabId)
}

async function openTab(tab: SystemHistoryTab) {
  closeContextMenu()
  if (tab.fullPath !== route.fullPath) {
    await router.push(tab.fullPath)
  }
}

function openContextMenu(event: MouseEvent, tab: SystemHistoryTab) {
  const menuWidth = 176
  const menuHeight = 164
  contextMenu.tabId = tab.id
  contextMenu.x = Math.max(8, Math.min(event.clientX, window.innerWidth - menuWidth - 8))
  contextMenu.y = Math.max(8, Math.min(event.clientY, window.innerHeight - menuHeight - 8))
  contextMenu.open = true
}

async function navigateToBlankPage() {
  await router.push('/')
}

async function closeTab(tabId: string) {
  const currentTabs = [...tabs.value]
  const tabIndex = currentTabs.findIndex((item) => item.id === tabId)
  if (tabIndex < 0) return

  const isClosingActiveTab = activeTabId.value === tabId
  const replacementTab = currentTabs[tabIndex + 1] || currentTabs[tabIndex - 1]
  removeTab(tabId)
  closeContextMenu()

  if (!isClosingActiveTab) {
    emit('invalidate', [tabId])
    return
  }
  try {
    if (replacementTab) {
      await router.push(replacementTab.fullPath)
    } else {
      await navigateToBlankPage()
    }
  } finally {
    emit('invalidate', [tabId])
  }
}

async function runContextAction(action: ContextAction) {
  const targetTab = findTab(contextMenu.tabId)
  if (!targetTab && action !== 'close-all') return

  if (action === 'refresh' && targetTab) {
    await openTab(targetTab)
    emit('invalidate', [targetTab.id])
    return
  }
  if (action === 'close-current' && targetTab) {
    await closeTab(targetTab.id)
    return
  }
  if (action === 'close-others' && targetTab) {
    const invalidatedTabIds = tabs.value.filter((tab) => tab.id !== targetTab.id).map((tab) => tab.id)
    retainTab(targetTab.id)
    await openTab(targetTab)
    if (invalidatedTabIds.length) emit('invalidate', invalidatedTabIds)
    return
  }

  const invalidatedTabIds = tabs.value.map((tab) => tab.id)
  clearTabs()
  closeContextMenu()
  await navigateToBlankPage()
  if (invalidatedTabIds.length) emit('invalidate', invalidatedTabIds)
}

function scrollActiveTabIntoView() {
  nextTick(() => {
    const activeElement = Array.from(tabList.value?.querySelectorAll<HTMLElement>('[data-tab-id]') || [])
        .find((element) => element.dataset.tabId === activeTabId.value)
    activeElement?.scrollIntoView({block: 'nearest', inline: 'nearest'})
  })
}

function handleEscape(event: KeyboardEvent) {
  if (event.key === 'Escape') closeContextMenu()
}

watch(
    () => route.fullPath,
    () => {
      rememberRoute(route)
      scrollActiveTabIntoView()
    },
    {immediate: true}
)

onMounted(() => {
  document.addEventListener('click', closeContextMenu)
  window.addEventListener('resize', closeContextMenu)
  window.addEventListener('scroll', closeContextMenu, true)
  window.addEventListener('keydown', handleEscape)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', closeContextMenu)
  window.removeEventListener('resize', closeContextMenu)
  window.removeEventListener('scroll', closeContextMenu, true)
  window.removeEventListener('keydown', handleEscape)
})
</script>

<template>
  <nav aria-label="访问历史页面" class="system-history">
    <button aria-label="返回系统首页" class="system-history__home" type="button" @click="router.push('/')">
      <svg aria-hidden="true" class="system-history__home-icon" viewBox="0 0 24 24">
        <path d="M3 10.8 12 3l9 7.8v9.7a.5.5 0 0 1-.5.5H15v-6H9v6H3.5a.5.5 0 0 1-.5-.5v-9.7Z"/>
      </svg>
    </button>

    <div ref="tabList" class="system-history__list" role="tablist">
      <div
          v-for="tab in tabs"
          :key="tab.id"
          :class="{'system-history__item--active': tab.id === activeTabId}"
          :data-tab-id="tab.id"
          class="system-history__item"
          @contextmenu.prevent="openContextMenu($event, tab)"
      >
        <button
            :aria-selected="tab.id === activeTabId"
            class="system-history__tab"
            role="tab"
            type="button"
            @click="openTab(tab)"
        >
          <span aria-hidden="true" class="system-history__indicator"></span>
          <span class="system-history__title">{{ tab.title }}</span>
        </button>
        <button
            :aria-label="`关闭${tab.title}`"
            class="system-history__close"
            type="button"
            @click.stop="closeTab(tab.id)"
        >
          <span aria-hidden="true">×</span>
        </button>
      </div>
    </div>

  </nav>

  <Teleport to="body">
    <div
        v-if="contextMenu.open"
        :style="{left: `${contextMenu.x}px`, top: `${contextMenu.y}px`}"
        class="system-history-menu"
        role="menu"
        @click.stop
        @contextmenu.prevent
    >
      <button role="menuitem" type="button" @click="runContextAction('refresh')">刷新</button>
      <button role="menuitem" type="button" @click="runContextAction('close-current')">关闭当前页面</button>
      <button :disabled="tabs.length <= 1" role="menuitem" type="button" @click="runContextAction('close-others')">
        关闭其他页面
      </button>
      <button role="menuitem" type="button" @click="runContextAction('close-all')">关闭所有页面</button>
    </div>
  </Teleport>
</template>

<style scoped>
.system-history {
  --system-history-height: 46px;
  --system-history-home-width: 52px;
  position: relative;
  z-index: 5;
  flex: 0 0 var(--system-history-height);
  box-sizing: border-box;
  min-width: 0;
  height: var(--system-history-height);
  padding: 0 18px;
  display: flex;
  align-items: stretch;
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 0;
  box-shadow: inset 0 -1px rgba(148, 163, 184, 0.24), 0 5px 14px rgba(15, 23, 42, 0.05);
}

.system-history > .system-history__home {
  align-self: stretch;
  box-sizing: border-box;
  display: grid !important;
  place-items: center !important;
  flex: 0 0 var(--system-history-home-width);
  width: var(--system-history-home-width) !important;
  min-width: var(--system-history-home-width) !important;
  height: 100% !important;
  min-height: 100% !important;
  padding: 0 !important;
  border: 0;
  border-right: 1px solid rgba(148, 163, 184, 0.2);
  border-radius: 0 !important;
  background: transparent;
  color: #64748b;
  cursor: pointer;
}

.system-history__home-icon {
  display: block;
  width: 17px;
  height: 17px;
  fill: none;
  stroke: currentColor;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-width: 1.8;
  vector-effect: non-scaling-stroke;
}

.system-history__list {
  min-width: 0;
  flex: 1;
  display: flex;
  align-items: stretch;
  overflow-x: auto;
  overflow-y: hidden;
  scrollbar-width: none;
}

.system-history__list::-webkit-scrollbar {
  display: none;
}

.system-history__item {
  position: relative;
  min-width: max-content;
  height: var(--system-history-height);
  display: flex;
  align-items: center;
  border-right: 1px solid rgba(148, 163, 184, 0.18);
  color: #64748b;
}

.system-history__item--active {
  background: #f0fdf4;
  color: #15803d;
}

.system-history__item--active::after {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 3px;
  background: #16a34a;
  content: '';
}

.system-history .system-history__tab {
  width: auto !important;
  min-width: max-content !important;
  height: var(--system-history-height) !important;
  min-height: var(--system-history-height) !important;
  padding: 0 5px 0 14px !important;
  display: flex;
  align-items: center;
  gap: 8px;
  border: 0;
  border-radius: 0 !important;
  background: transparent;
  color: inherit;
  cursor: pointer;
}

.system-history__indicator {
  width: 6px;
  height: 6px;
  flex: 0 0 auto;
  border-radius: 50%;
  background: currentColor;
  opacity: 0;
}

.system-history__item--active .system-history__indicator {
  opacity: 1;
}

.system-history__title {
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-history .system-history__close {
  width: 28px !important;
  min-width: 28px !important;
  height: 28px !important;
  min-height: 28px !important;
  margin-right: 6px;
  padding: 0 !important;
  border: 0;
  border-radius: 6px !important;
  background: transparent;
  color: inherit;
  cursor: pointer;
}

.system-history__home:hover,
.system-history__tab:hover,
.system-history__close:hover {
  color: #15803d;
}

.system-history__close:hover {
  background: rgba(22, 163, 74, 0.1);
}

.system-history-menu {
  position: fixed;
  z-index: 2000;
  width: 176px;
  padding: 6px;
  border: 1px solid rgba(148, 163, 184, 0.3);
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.18);
}

.system-history-menu button {
  width: 100%;
  height: 36px;
  padding: 0 10px;
  display: flex;
  align-items: center;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: #334155;
  font-size: 13px;
  text-align: left;
  cursor: pointer;
}

.system-history-menu button:hover:not(:disabled) {
  background: #f0fdf4;
  color: #15803d;
}

.system-history-menu button:disabled {
  color: #cbd5e1;
  cursor: not-allowed;
}

@media (max-width: 760px) {
  .system-history {
    padding-inline: 10px;
  }

}
</style>

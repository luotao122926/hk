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

function findTab() { return props.tabs.find(tab => tab.id === context.value.tabId) }
function closeMenu() { context.value.open = false }
function openMenu(event: MouseEvent, tab: HistoryTab) {
    const width = 176
    context.value = {open: true, x: Math.max(8, Math.min(event.clientX, innerWidth - width - 8)), y: Math.max(8, Math.min(event.clientY, innerHeight - 170)), tabId: tab.id}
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
function escape(event: KeyboardEvent) { if (event.key === 'Escape') closeMenu() }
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
  <nav class="hk-history-tabs" aria-label="访问历史页面">
    <button class="hk-history-tabs__home" type="button" :aria-label="homeLabel" @click="emit('home')">⌂</button>
    <div ref="list" class="hk-history-tabs__list" role="tablist">
      <div v-for="tab in tabs" :key="tab.id" :data-tab-id="tab.id" class="hk-history-tabs__item"
           :class="{'is-active': tab.id === activeId}" @contextmenu.prevent="openMenu($event, tab)">
        <button class="hk-history-tabs__tab" role="tab" type="button" :aria-selected="tab.id === activeId" @click="emit('select', tab)">
          <span class="hk-history-tabs__title">{{ tab.title }}</span>
        </button>
        <button class="hk-history-tabs__close" type="button" :aria-label="`关闭${tab.title}`" @click.stop="emit('close', tab)">×</button>
      </div>
    </div>
  </nav>
  <Teleport to="body">
    <div v-if="menu" class="hk-history-tabs__menu" :style="{left: `${context.value.x}px`, top: `${context.value.y}px`}" @click.stop @contextmenu.prevent>
      <button type="button" @click="run('refresh')">刷新</button>
      <button type="button" @click="run('close-current')">关闭当前页面</button>
      <button type="button" :disabled="tabs.length <= 1" @click="run('close-others')">关闭其他页面</button>
      <button type="button" @click="run('close-all')">关闭所有页面</button>
    </div>
  </Teleport>
</template>

<style scoped>
.hk-history-tabs{height:46px;display:flex;align-items:stretch;background:#fff;border-bottom:1px solid #e2e8f0;min-width:0}
.hk-history-tabs__home{width:52px;flex:0 0 52px;border:0;border-right:1px solid #e2e8f0;background:transparent;color:#64748b;font-size:20px;cursor:pointer}
.hk-history-tabs__list{display:flex;min-width:0;overflow-x:auto;scrollbar-width:none}.hk-history-tabs__list::-webkit-scrollbar{display:none}
.hk-history-tabs__item{display:flex;align-items:center;min-width:max-content;border-right:1px solid #e2e8f0;color:#64748b}.hk-history-tabs__item.is-active{background:#ecfdf5;color:#15803d;box-shadow:inset 0 -3px #16a34a}
.hk-history-tabs__tab,.hk-history-tabs__close{height:100%;border:0;background:transparent;color:inherit;cursor:pointer}.hk-history-tabs__tab{padding:0 8px 0 14px}.hk-history-tabs__title{max-width:150px;display:block;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.hk-history-tabs__close{width:28px;font-size:16px}.hk-history-tabs__close:hover{background:#dcfce7;border-radius:6px}
.hk-history-tabs__menu{position:fixed;z-index:3000;width:176px;padding:6px;border:1px solid #c9dbe9;border-radius:10px;background:#fff;box-shadow:0 14px 32px #0f172a2e}.hk-history-tabs__menu button{width:100%;height:36px;border:0;border-radius:7px;background:transparent;text-align:left;padding:0 10px;cursor:pointer}.hk-history-tabs__menu button:hover:not(:disabled){background:#ecfeff;color:#0e7490}.hk-history-tabs__menu button:disabled{color:#cbd5e1;cursor:not-allowed}
</style>

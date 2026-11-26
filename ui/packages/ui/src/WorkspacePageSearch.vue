<script lang="ts" setup>
import {computed, nextTick, shallowRef, useId, useTemplateRef, watch} from 'vue'
import type {PermissionMenu, PermissionSystem} from 'core'
import {type PermissionSidebarSearchItem, usePermissionSidebarSearch} from './permission-sidebar'
import SystemDialog from './SystemDialog.vue'

const props = defineProps<{
  system?: PermissionSystem
  menus: PermissionMenu[]
}>()
const emit = defineEmits<{select: [item: PermissionSidebarSearchItem]}>()
const trigger = useTemplateRef<HTMLButtonElement>('trigger')
const input = useTemplateRef<HTMLInputElement>('input')
const panel = useTemplateRef<HTMLElement>('panel')
const open = shallowRef(false)
const activeIndex = shallowRef(0)
const listId = useId()
const {keyword, results, pageIndex, clear} = usePermissionSidebarSearch(
    () => props.system,
    () => props.menus
)
const visibleResults = computed(() => keyword.value.trim() ? results.value : pageIndex.value)

async function show() {
  clear()
  activeIndex.value = 0
  open.value = true
  await nextTick()
  input.value?.focus()
}

function close() {
  open.value = false
  clear()
  trigger.value?.focus()
}

function select(item: PermissionSidebarSearchItem) {
  close()
  emit('select', item)
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
    event.preventDefault()
    if (!visibleResults.value.length) {
      return
    }
    const offset = event.key === 'ArrowDown' ? 1 : -1
    activeIndex.value = (activeIndex.value + offset + visibleResults.value.length) % visibleResults.value.length
    void nextTick(() => panel.value?.querySelector<HTMLElement>('[aria-selected="true"]')?.scrollIntoView({block: 'nearest'}))
  } else if (event.key === 'Enter' && !event.isComposing && event.target === input.value) {
    event.preventDefault()
    const item = visibleResults.value[activeIndex.value]
    if (item) {
      select(item)
    }
  } else if (event.key === 'Tab') {
    // 弹框只有搜索框和关闭按钮参与 Tab 导航，结果通过上下方向键选择。
    event.preventDefault()
    const closeButton = input.value?.closest('[role="dialog"]')?.querySelector<HTMLButtonElement>('.system-dialog-close')
    if (document.activeElement === input.value) {
      closeButton?.focus()
    } else {
      input.value?.focus()
    }
  }
}

watch(keyword, () => {
  activeIndex.value = 0
  panel.value?.querySelector('.hk-page-search__results')?.scrollTo({top: 0})
})
watch(() => props.system?.systemId, () => {
  if (open.value) {
    close()
  }
})
</script>

<template>
  <button ref="trigger" :aria-expanded="open" aria-haspopup="dialog" aria-label="搜索页面"
          class="hk-page-search-trigger" type="button" @click="show">
    <svg aria-hidden="true" fill="none" viewBox="0 0 24 24"><circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 4.5 4.5"/></svg>
    <span>搜索页面...</span>
  </button>
  <SystemDialog :open="open" :hide-footer="true" :z-index="12000" close-label="关闭搜索" title="页面搜索"
                width="min(560px, 100%)" @close="close" @keydown="handleKeydown">
      <div ref="panel" class="hk-page-search">
        <div class="hk-page-search__field">
          <svg aria-hidden="true" fill="none" viewBox="0 0 24 24"><circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 4.5 4.5"/></svg>
          <input ref="input" v-model="keyword" :aria-activedescendant="visibleResults.length ? `${listId}-${activeIndex}` : undefined"
                 :aria-controls="listId" :aria-expanded="true" aria-autocomplete="list" aria-label="搜索页面名称"
                 autocomplete="off" placeholder="输入页面名称、拼音或首字母..." role="combobox" type="text"/>
        </div>
        <div :id="listId" aria-label="页面搜索结果" class="hk-page-search__results" role="listbox">
          <button v-for="(item, index) in visibleResults" :id="`${listId}-${index}`"
                  :key="`${item.menu.menuId}:${item.page.pageId}`" :aria-selected="index === activeIndex"
                  :class="{'is-active': index === activeIndex}" class="hk-page-search__result" role="option"
                  tabindex="-1" type="button" @click="select(item)" @pointerenter="activeIndex = index">
            <span class="hk-page-search__name">{{ item.page.name }}</span>
            <span :title="item.breadcrumb.slice(0, -1).join(' / ')" class="hk-page-search__path">{{ item.breadcrumb.slice(0, -1).join(' / ') }}</span>
          </button>
          <p v-if="!visibleResults.length" aria-live="polite" class="hk-page-search__empty">
            {{ keyword.trim() ? '未找到相关页面' : '暂无可访问的页面' }}
          </p>
        </div>
      </div>
  </SystemDialog>
</template>

<style scoped>
.hk-page-search-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 200px;
  height: 36px;
  padding: 0 12px;
  border: 1px solid var(--hk-panel-border, #d7e4ed);
  border-radius: 9px;
  background: var(--hk-panel-solid, #fff);
  color: var(--hk-text-soft, #7890a3);
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}
.hk-page-search-trigger svg, .hk-page-search__field svg {
  flex: 0 0 18px;
  width: 18px;
  height: 18px;
  stroke: currentColor;
  stroke-width: 1.7;
  stroke-linecap: round;
}
.hk-page-search-trigger:hover, .hk-page-search-trigger:focus-visible {
  border-color: var(--hk-primary, #0788b5);
  outline: 2px solid var(--hk-primary-soft, #eaf7fc);
}
.hk-page-search {
  display: flex;
  flex-direction: column;
  gap: 15px;
  color: var(--hk-text, #16324a);
}
.hk-page-search__field {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 10px;
  min-height: 42px;
  padding: 0 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  color: var(--hk-text-soft, #7890a3);
}
.hk-page-search__field:focus-within {
  border-color: var(--hk-primary, #0788b5);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--hk-primary, #0788b5) 11%, transparent);
}
.hk-page-search__field input {
  flex: 1;
  min-width: 0;
  width: 100%;
  height: 39px;
  padding: 0;
  border: 0;
  outline: 0;
  background: transparent;
  color: var(--hk-text, #16324a);
  font: inherit;
  font-size: 14px;
  font-weight: 600;
}
.hk-page-search__field input::placeholder {
  color: var(--hk-text-soft, #7890a3);
}
.hk-page-search__results {
  min-height: 0;
  max-height: 360px;
  padding: 0;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: #b9cfdd transparent;
}
.hk-page-search__result {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  width: 100%;
  min-height: 36px;
  padding: 8px 12px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: inherit;
  font: inherit;
  font-size: 13px;
  text-align: left;
  cursor: pointer;
}
.hk-page-search__result:hover, .hk-page-search__result.is-active {
  background: var(--hk-primary-soft, #eaf7fc);
  color: var(--hk-primary, #0788b5);
}
.hk-page-search__name, .hk-page-search__path {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.hk-page-search__name {
  flex: 1;
  min-width: 0;
}
.hk-page-search__path {
  max-width: 45%;
  color: var(--hk-text-soft, #7890a3);
  font-size: 11px;
}
.hk-page-search__empty {
  margin: 0;
  padding: 32px 12px;
  color: var(--hk-text-soft, #7890a3);
  font-size: 13px;
  text-align: center;
}
@media (max-width: 640px) {
  .hk-page-search-trigger {
    width: 36px;
    padding: 0;
    justify-content: center;
  }
  .hk-page-search-trigger span {
    display: none;
  }
}
</style>

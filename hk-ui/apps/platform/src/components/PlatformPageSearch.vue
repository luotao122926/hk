<script lang="ts" setup>
import {
  computed,
  type CSSProperties,
  nextTick,
  onBeforeUnmount,
  onMounted,
  shallowRef,
  useTemplateRef,
  watch
} from 'vue'
import type {PermissionMenu, PermissionSystem} from '@hk/core'
import {type PlatformPageSearchItem, usePlatformPageSearch} from '../composables/usePlatformPageSearch'

const props = defineProps<{
  collapsed: boolean
  system?: PermissionSystem
  menus: PermissionMenu[]
}>()

const emit = defineEmits<{
  select: [item: PlatformPageSearchItem]
}>()

const root = useTemplateRef<HTMLElement>('root')
const panel = useTemplateRef<HTMLElement>('panel')
const floatingInput = useTemplateRef<HTMLInputElement>('floatingInput')
const open = shallowRef(false)
const activeIndex = shallowRef(0)
const panelStyle = shallowRef<CSSProperties>({})
const {keyword, results} = usePlatformPageSearch(computed(() => props.system), computed(() => props.menus))

const summary = computed(() => keyword.value.trim() ? `找到 ${results.value.length} 个页面` : '输入页面名称进行检索')

async function positionPanel() {
  await nextTick()
  if (!open.value || !root.value) {
    return
  }
  const rect = root.value.getBoundingClientRect()
  const width = Math.min(props.collapsed ? 340 : rect.width, window.innerWidth - 16)
  panelStyle.value = {
    left: `${Math.max(8, Math.min(props.collapsed ? rect.right + 8 : rect.left, window.innerWidth - width - 8))}px`,
    top: `${Math.min(rect.bottom + 8, window.innerHeight - 180)}px`,
    width: `${width}px`,
    maxHeight: `${Math.max(160, window.innerHeight - rect.bottom - 16)}px`
  }
}

function showPanel(focusFloating = false) {
  open.value = true
  activeIndex.value = 0
  void positionPanel()
  if (focusFloating) {
    void nextTick(() => floatingInput.value?.focus())
  }
}

function updateKeyword(event: Event) {
  keyword.value = (event.target as HTMLInputElement).value
  showPanel()
}

function select(item: PlatformPageSearchItem) {
  emit('select', item)
  keyword.value = ''
  open.value = false
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    open.value = false
    return
  }
  if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
    event.preventDefault()
    if (!results.value.length) {
      return
    }
    const offset = event.key === 'ArrowDown' ? 1 : -1
    activeIndex.value = (activeIndex.value + offset + results.value.length) % results.value.length
    return
  }
  if (event.key === 'Enter' && results.value[activeIndex.value]) {
    event.preventDefault()
    select(results.value[activeIndex.value]!)
  }
}

function closeOutside(event: PointerEvent) {
  const target = event.target as Node
  if (root.value?.contains(target) || panel.value?.contains(target)) {
    return
  }
  open.value = false
}

function handleViewportChange() {
  if (open.value) {
    void positionPanel()
  }
}

watch(() => props.collapsed, () => {
  open.value = false
})

onMounted(() => {
  document.addEventListener('pointerdown', closeOutside)
  window.addEventListener('resize', handleViewportChange)
  window.addEventListener('scroll', handleViewportChange, true)
})

onBeforeUnmount(() => {
  document.removeEventListener('pointerdown', closeOutside)
  window.removeEventListener('resize', handleViewportChange)
  window.removeEventListener('scroll', handleViewportChange, true)
})
</script>

<template>
  <div ref="root" class="platform-page-search">
    <button v-if="collapsed" aria-label="搜索页面" class="platform-page-search__compact" title="搜索页面"
            type="button" @click="showPanel(true)">
      <span aria-hidden="true" class="platform-page-search__icon"></span>
    </button>
    <div v-else class="platform-page-search__field">
      <span aria-hidden="true" class="platform-page-search__icon"></span>
      <input :value="keyword" aria-label="搜索页面" autocomplete="off" placeholder="搜索页面名称..." type="search"
             @focus="showPanel()" @input="updateKeyword" @keydown="handleKeydown"/>
      <button v-if="keyword" aria-label="清空页面搜索" type="button" @click="keyword = ''">×</button>
    </div>
  </div>

  <Teleport to="body">
    <section v-if="open" ref="panel" :style="panelStyle" aria-label="页面搜索结果" class="platform-search-panel">
      <div v-if="collapsed" class="platform-search-panel__field">
        <span aria-hidden="true" class="platform-page-search__icon"></span>
        <input ref="floatingInput" :value="keyword" aria-label="搜索页面" autocomplete="off"
               placeholder="搜索页面名称..." type="search" @input="updateKeyword" @keydown="handleKeydown"/>
      </div>
      <p class="platform-search-panel__summary">{{ summary }}</p>
      <div v-if="results.length" class="platform-search-panel__results" role="listbox">
        <button v-for="(item, index) in results" :key="`${item.menu.menuId}:${item.page.pageId}`"
                :aria-selected="index === activeIndex" :class="{'is-active': index === activeIndex}" role="option"
                type="button" @click="select(item)" @pointerenter="activeIndex = index">
          <strong>{{ item.page.name }}</strong>
          <span>{{ item.breadcrumb.join(' / ') }}</span>
        </button>
      </div>
      <p v-else-if="keyword.trim()" class="platform-search-panel__empty">未找到相关页面</p>
    </section>
  </Teleport>
</template>

<style scoped>
.platform-page-search {
  width: 100%;
  flex: 0 0 auto;
}

.platform-page-search__field, .platform-search-panel__field {
  min-height: 40px;
  display: grid;
  grid-template-columns: 18px minmax(0, 1fr) 24px;
  align-items: center;
  gap: 8px;
  padding: 0 10px;
  border: 1px solid rgba(148, 163, 184, .28);
  border-radius: 10px;
  background: rgba(255, 255, 255, .08);
}

.platform-page-search__field:focus-within {
  border-color: rgba(56, 189, 248, .7);
  box-shadow: 0 0 0 3px rgba(56, 189, 248, .12);
}

.platform-page-search input, .platform-search-panel input {
  min-width: 0;
  height: 38px;
  border: 0;
  outline: 0;
  background: transparent;
  color: inherit;
  font: inherit;
  font-size: 13px;
  font-weight: 600;
}

.platform-page-search__field input {
  color: #f8fafc;
}

.platform-page-search__field input::placeholder {
  color: rgba(219, 234, 254, .54);
}

.platform-page-search__field button {
  border: 0;
  background: transparent;
  color: #bfdbfe;
  font-size: 17px;
  cursor: pointer;
}

.platform-page-search__icon {
  position: relative;
  width: 14px;
  height: 14px;
  border: 2px solid currentColor;
  border-radius: 50%;
  color: #93c5fd;
  box-sizing: border-box;
}

.platform-page-search__icon::after {
  content: '';
  position: absolute;
  right: -5px;
  bottom: -3px;
  width: 6px;
  height: 2px;
  background: currentColor;
  transform: rotate(45deg);
}

.platform-page-search__compact {
  width: 42px;
  height: 42px;
  margin: auto;
  display: grid;
  place-items: center;
  border: 1px solid rgba(148, 163, 184, .24);
  border-radius: 11px;
  background: rgba(255, 255, 255, .06);
  cursor: pointer;
}

.platform-search-panel {
  position: fixed;
  z-index: 2400;
  display: flex;
  flex-direction: column;
  padding: 8px;
  overflow: hidden;
  border: 1px solid #b8dced;
  border-radius: 12px;
  background: #fff;
  color: #16324a;
  box-shadow: 0 18px 42px rgba(15, 23, 42, .24);
  box-sizing: border-box;
}

.platform-search-panel__field {
  flex: 0 0 auto;
  border-color: #c9dbe9;
  background: #f7fbfe;
}

.platform-search-panel__summary, .platform-search-panel__empty {
  margin: 0;
  padding: 8px;
  color: #7890a3;
  font-size: 12px;
  font-weight: 600;
}

.platform-search-panel__results {
  min-height: 0;
  overflow-y: auto;
}

.platform-search-panel__results button {
  width: 100%;
  min-height: 54px;
  display: grid;
  gap: 3px;
  padding: 8px 10px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: #38566d;
  text-align: left;
  cursor: pointer;
}

.platform-search-panel__results button:hover, .platform-search-panel__results button.is-active {
  background: #eaf7fc;
  color: #026f96;
}

.platform-search-panel__results strong {
  font-size: 14px;
}

.platform-search-panel__results span {
  overflow: hidden;
  color: #7890a3;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

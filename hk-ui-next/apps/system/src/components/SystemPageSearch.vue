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
import {type SystemPageSearchItem, useSystemPageSearch} from '../composables/useSystemPageSearch'

const props = defineProps<{
  collapsed: boolean
  system?: PermissionSystem
  menus: PermissionMenu[]
}>()

const emit = defineEmits<{
  select: [item: SystemPageSearchItem]
}>()

const root = useTemplateRef<HTMLElement>('root')
const panel = useTemplateRef<HTMLElement>('panel')
const floatingInput = useTemplateRef<HTMLInputElement>('floatingInput')
const open = shallowRef(false)
const activeIndex = shallowRef(0)
const panelStyle = shallowRef<CSSProperties>({})
const {keyword, results, clear} = useSystemPageSearch(
    computed(() => props.system),
    computed(() => props.menus)
)
let positionFrame: number | null = null

const resultSummary = computed(() => keyword.value.trim()
    ? `找到 ${results.value.length} 个页面`
    : '输入页面名称进行检索')

function highlightParts(value: string) {
  const normalizedValue = value.toLocaleLowerCase()
  const normalizedKeyword = keyword.value.trim().toLocaleLowerCase()
  if (!normalizedKeyword) {
    return [{text: value, highlighted: false}]
  }
  const parts: Array<{ text: string; highlighted: boolean }> = []
  let start = 0
  let matchIndex = normalizedValue.indexOf(normalizedKeyword)
  while (matchIndex >= 0) {
    if (matchIndex > start) {
      parts.push({text: value.slice(start, matchIndex), highlighted: false})
    }
    const end = matchIndex + normalizedKeyword.length
    parts.push({text: value.slice(matchIndex, end), highlighted: true})
    start = end
    matchIndex = normalizedValue.indexOf(normalizedKeyword, start)
  }
  if (start < value.length) {
    parts.push({text: value.slice(start), highlighted: false})
  }
  return parts.length ? parts : [{text: value, highlighted: false}]
}

const displayResults = computed(() => results.value.map(item => ({
  item,
  nameParts: highlightParts(item.page.name),
  pathParts: highlightParts(item.breadcrumb.join(' / '))
})))

function schedulePosition() {
  if (positionFrame !== null) {
    cancelAnimationFrame(positionFrame)
  }
  positionFrame = requestAnimationFrame(() => {
    positionFrame = null
    void adjustPosition()
  })
}

async function adjustPosition() {
  await nextTick()
  if (!open.value || !root.value || !panel.value) {
    return
  }
  const rect = root.value.getBoundingClientRect()
  const viewportMargin = 8
  const gap = 8
  const preferredWidth = props.collapsed ? 340 : rect.width
  const width = Math.min(preferredWidth, window.innerWidth - viewportMargin * 2)
  const left = props.collapsed
      ? Math.min(rect.right + gap, window.innerWidth - width - viewportMargin)
      : Math.min(Math.max(viewportMargin, rect.left), window.innerWidth - width - viewportMargin)
  const availableBelow = window.innerHeight - rect.bottom - gap - viewportMargin
  const availableAbove = rect.top - gap - viewportMargin
  const useAbove = availableBelow < 220 && availableAbove > availableBelow
  panelStyle.value = {
    left: `${Math.max(viewportMargin, left)}px`,
    width: `${width}px`,
    maxHeight: `${Math.max(160, useAbove ? availableAbove : availableBelow)}px`,
    visibility: 'visible',
    ...(useAbove
        ? {bottom: `${window.innerHeight - rect.top + gap}px`}
        : {top: `${rect.bottom + gap}px`})
  }
}

function showPanel() {
  if (!open.value) {
    panelStyle.value = {left: '0', top: '0', visibility: 'hidden'}
  }
  open.value = true
  activeIndex.value = 0
  schedulePosition()
}

function openCollapsedSearch() {
  showPanel()
  void nextTick(() => floatingInput.value?.focus())
}

function closePanel() {
  open.value = false
}

function clearSearch() {
  clear()
  activeIndex.value = 0
}

function updateKeyword(event: Event) {
  keyword.value = (event.target as HTMLInputElement).value
  activeIndex.value = 0
  showPanel()
}

function selectResult(item: SystemPageSearchItem) {
  emit('select', item)
  closePanel()
  clearSearch()
}

function handleInputKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    closePanel()
    return
  }
  if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
    event.preventDefault()
    if (!results.value.length) {
      return
    }
    const offset = event.key === 'ArrowDown' ? 1 : -1
    activeIndex.value = (activeIndex.value + offset + results.value.length) % results.value.length
    void nextTick(() => panel.value?.querySelector<HTMLElement>('[aria-selected="true"]')?.scrollIntoView({block: 'nearest'}))
    return
  }
  if (event.key === 'Enter' && results.value[activeIndex.value]) {
    event.preventDefault()
    selectResult(results.value[activeIndex.value]!)
  }
}

function handleOutsidePointer(event: PointerEvent) {
  const target = event.target as Node
  if (!open.value || root.value?.contains(target) || panel.value?.contains(target)) {
    return
  }
  closePanel()
}

function handleViewportChange() {
  if (open.value) {
    schedulePosition()
  }
}

watch(results, () => {
  if (activeIndex.value >= results.value.length) {
    activeIndex.value = 0
  }
  if (open.value) {
    schedulePosition()
  }
})

watch(() => props.collapsed, closePanel)

onMounted(() => {
  document.addEventListener('pointerdown', handleOutsidePointer)
  window.addEventListener('resize', handleViewportChange)
  window.addEventListener('scroll', handleViewportChange, true)
})

onBeforeUnmount(() => {
  if (positionFrame !== null) {
    cancelAnimationFrame(positionFrame)
  }
  document.removeEventListener('pointerdown', handleOutsidePointer)
  window.removeEventListener('resize', handleViewportChange)
  window.removeEventListener('scroll', handleViewportChange, true)
})
</script>

<template>
  <div ref="root" :class="{'is-collapsed': collapsed}" class="system-page-search">
    <button
        v-if="collapsed"
        aria-label="搜索页面"
        class="system-page-search__compact"
        title="搜索页面"
        type="button"
        @click="openCollapsedSearch"
    >
      <span aria-hidden="true" class="system-page-search__icon"></span>
    </button>
    <div v-else :class="{'is-open': open}" class="system-page-search__field">
      <span aria-hidden="true" class="system-page-search__icon"></span>
      <input
          :value="keyword"
          aria-label="搜索页面"
          autocomplete="off"
          placeholder="搜索页面名称..."
          type="search"
          @focus="showPanel"
          @input="updateKeyword"
          @keydown="handleInputKeydown"
      />
      <button v-if="keyword" aria-label="清空页面搜索" class="system-page-search__clear" type="button"
              @click="clearSearch">×
      </button>
    </div>
  </div>

  <Teleport to="body">
    <section v-if="open" ref="panel" :style="panelStyle" aria-label="页面搜索结果" class="system-page-search-panel">
      <div v-if="collapsed" class="system-page-search-panel__field">
        <span aria-hidden="true" class="system-page-search__icon"></span>
        <input
            ref="floatingInput"
            :value="keyword"
            aria-label="搜索页面"
            autocomplete="off"
            placeholder="搜索页面名称..."
            type="search"
            @input="updateKeyword"
            @keydown="handleInputKeydown"
        />
        <button v-if="keyword" aria-label="清空页面搜索" class="system-page-search__clear" type="button"
                @click="clearSearch">×
        </button>
      </div>
      <p class="system-page-search-panel__summary">{{ resultSummary }}</p>
      <div v-if="displayResults.length" class="system-page-search-panel__results" role="listbox">
        <button
            v-for="(result, index) in displayResults"
            :key="`${result.item.menu.menuId}:${result.item.page.pageId}`"
            :aria-selected="index === activeIndex"
            :class="{'is-active': index === activeIndex}"
            class="system-page-search-result"
            role="option"
            type="button"
            @click="selectResult(result.item)"
            @pointerenter="activeIndex = index"
        >
          <span class="system-page-search-result__name">
            <template v-for="(part, partIndex) in result.nameParts" :key="partIndex">
              <mark v-if="part.highlighted">{{ part.text }}</mark><template v-else>{{ part.text }}</template>
            </template>
          </span>
          <span class="system-page-search-result__path">
            <template v-for="(part, partIndex) in result.pathParts" :key="partIndex">
              <mark v-if="part.highlighted">{{ part.text }}</mark><template v-else>{{ part.text }}</template>
            </template>
          </span>
        </button>
      </div>
      <p v-else-if="keyword.trim()" class="system-page-search-panel__empty">未找到相关页面</p>
    </section>
  </Teleport>
</template>

<style scoped>
.system-page-search {
  flex: 0 0 auto;
  width: 100%;
}

.system-page-search__field,
.system-page-search-panel__field {
  min-height: 40px;
  display: grid;
  grid-template-columns: 18px minmax(0, 1fr) 24px;
  align-items: center;
  gap: 6px;
  padding: 0 10px;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.08);
  transition: border-color 0.16s ease, background 0.16s ease, box-shadow 0.16s ease;
}

.system-page-search__field:focus-within,
.system-page-search__field.is-open {
  border-color: rgba(56, 189, 248, 0.7);
  background: rgba(255, 255, 255, 0.12);
  box-shadow: 0 0 0 3px rgba(56, 189, 248, 0.12);
}

.system-page-search__field input,
.system-page-search-panel__field input {
  min-width: 0;
  height: 38px;
  padding: 0;
  border: 0;
  outline: 0;
  background: transparent;
  color: #f8fafc;
  font: inherit;
  font-size: 13px;
  font-weight: 600;
}

.system-page-search__field input::placeholder {
  color: rgba(219, 234, 254, 0.54);
}

.system-page-search__field input::-webkit-search-cancel-button,
.system-page-search-panel__field input::-webkit-search-cancel-button {
  display: none;
}

.system-page-search__icon {
  position: relative;
  width: 14px;
  height: 14px;
  display: inline-block;
  box-sizing: border-box;
  border: 2px solid currentColor;
  border-radius: 50%;
  color: rgba(219, 234, 254, 0.7);
}

.system-page-search__icon::after {
  content: '';
  position: absolute;
  right: -5px;
  bottom: -3px;
  width: 6px;
  height: 2px;
  border-radius: 1px;
  background: currentColor;
  transform: rotate(45deg);
}

.system-page-search__clear {
  width: 24px;
  height: 24px;
  display: grid;
  place-items: center;
  padding: 0;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: rgba(219, 234, 254, 0.68);
  font-size: 17px;
  line-height: 1;
  cursor: pointer;
}

.system-page-search__clear:hover {
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
}

.system-page-search__compact {
  width: 42px;
  height: 42px;
  margin-inline: auto;
  display: grid;
  place-items: center;
  padding: 0;
  border: 1px solid rgba(148, 163, 184, 0.24);
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.06);
  color: #dbeafe;
  cursor: pointer;
}

.system-page-search__compact:hover,
.system-page-search__compact:focus-visible {
  border-color: rgba(56, 189, 248, 0.66);
  background: rgba(255, 255, 255, 0.12);
  outline: none;
}

.system-page-search-panel {
  position: fixed;
  z-index: 2400;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  padding: 8px;
  overflow: hidden;
  border: 1px solid #b8dced;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 18px 42px rgba(15, 23, 42, 0.24);
  color: #16324a;
}

.system-page-search-panel__field {
  flex: 0 0 auto;
  border-color: #c9dbe9;
  background: #f7fbfe;
}

.system-page-search-panel__field:focus-within {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, 0.1);
}

.system-page-search-panel__field input {
  color: #16324a;
}

.system-page-search-panel__field input::placeholder {
  color: #8aa3b5;
}

.system-page-search-panel__field .system-page-search__icon,
.system-page-search-panel__field .system-page-search__clear {
  color: #6f8799;
}

.system-page-search-panel__summary {
  flex: 0 0 auto;
  margin: 0;
  padding: 7px 8px 6px;
  color: #7890a3;
  font-size: 12px;
  font-weight: 600;
}

.system-page-search-panel__results {
  min-height: 0;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: #a9c8dc transparent;
}

.system-page-search-result {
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

.system-page-search-result:hover,
.system-page-search-result.is-active {
  background: #eaf7fc;
  color: #026f96;
}

.system-page-search-result__name {
  overflow: hidden;
  font-size: 13px;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-page-search-result__path {
  overflow: hidden;
  color: #7890a3;
  font-size: 12px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-page-search-result mark {
  padding: 0;
  background: transparent;
  color: #0099cc;
  font-weight: 800;
}

.system-page-search-panel__empty {
  margin: 0;
  padding: 24px 12px;
  color: #7890a3;
  font-size: 13px;
  font-weight: 600;
  text-align: center;
}

@media (prefers-reduced-motion: reduce) {
  .system-page-search__field {
    transition: none;
  }
}
</style>

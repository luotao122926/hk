<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, ref, shallowRef, useTemplateRef, watch} from 'vue'

export interface SystemSelectOption {
  value?: string | number
  label?: string
  id?: string | number
  name?: string
  disabled?: boolean
}

const props = withDefaults(defineProps<{
  modelValue?: string | number | Array<string | number> | null
  options?: SystemSelectOption[] | Array<string | number>
  placeholder?: string
  disabled?: boolean
  multiple?: boolean
  clearable?: boolean
  size?: 'default' | 'small'
  optionValue?: string
  optionLabel?: string
  loadingMore?: boolean
  hasMore?: boolean
  searchable?: boolean
}>(), {
  modelValue: undefined,
  options: () => [],
  placeholder: '请选择',
  disabled: false,
  multiple: false,
  clearable: true,
  size: 'default',
  optionValue: '',
  optionLabel: '',
  loadingMore: false,
  hasMore: false,
  searchable: false
})

const emit = defineEmits<{
  'update:modelValue': [value: string | number | Array<string | number> | null]
  change: [value: string | number | Array<string | number> | null]
  'load-more': []
}>()

const rootRef = ref<HTMLElement | null>(null)
const triggerRef = ref<HTMLElement | null>(null)
const panelRef = ref<HTMLDivElement | null>(null)
const searchInput = useTemplateRef<HTMLInputElement>('searchInput')
const searchText = shallowRef('')
const open = ref(false)
const panelStyle = ref<Record<string, string>>({})
let positionFrame: number | null = null

const normalizedOptions = computed<Array<{ value: string | number; label: string; disabled?: boolean }>>(() =>
    props.options.map((option) => {
      if (typeof option !== 'object' || option === null) {
        return {value: option as string | number, label: String(option ?? ''), disabled: false}
      }
      const rawValue = option as unknown as Record<string, unknown>
      const rawLabel = option as unknown as Record<string, unknown>
      const value = props.optionValue ? rawValue[props.optionValue] : option.value ?? option.id
      const label = props.optionLabel ? rawLabel[props.optionLabel] : option.label ?? option.name
      return {
        value: (value as string | number) ?? '',
        label: String(label ?? ''),
        disabled: Boolean(option.disabled)
      }
    })
)

const filteredOptions = computed(() => {
  const keyword = props.searchable ? searchText.value.trim().toLocaleLowerCase() : ''
  return keyword
      ? normalizedOptions.value.filter(option => option.label.toLocaleLowerCase().includes(keyword))
      : normalizedOptions.value
})

function selectedValues(): Array<string | number> {
  const value = props.modelValue
  if (value == null || value === '') {
    return []
  }
  return Array.isArray(value) ? value : [value]
}

function findLabel(value: string | number) {
  return normalizedOptions.value.find((option) => option.value === value)?.label || String(value)
}

const displayText = computed(() => {
  const values = selectedValues()
  if (values.length === 0) {
    return ''
  }
  if (props.multiple) {
    return values.map(findLabel).join('、')
  }
  return findLabel(values[0] ?? '')
})

const isSelected = (value: string | number) => selectedValues().includes(value)

async function adjustPosition(hideUntilPositioned = false) {
  await nextTick()
  const trigger = triggerRef.value
  const panel = panelRef.value
  if (!trigger || !panel) {
    return
  }
  const rect = trigger.getBoundingClientRect()
  const style: Record<string, string> = {
    position: 'fixed',
    left: `${rect.left}px`,
    width: `${rect.width}px`,
    zIndex: '300'
  }
  if (hideUntilPositioned) {
    panelStyle.value = {
      ...style,
      top: '0',
      visibility: 'hidden'
    }
    await nextTick()
  }

  const panelHeight = panel.clientHeight || 220
  const margin = 6
  if (rect.bottom + panelHeight + margin <= window.innerHeight) {
    style.top = `${rect.bottom + margin}px`
  } else {
    style.bottom = `${window.innerHeight - rect.top + margin}px`
  }
  panelStyle.value = style
}

function schedulePosition() {
  if (positionFrame !== null) {
    cancelAnimationFrame(positionFrame)
  }
  positionFrame = requestAnimationFrame(() => {
    positionFrame = null
    if (open.value) {
      void adjustPosition()
    }
  })
}

function toggleOpen() {
  if (props.disabled) {
    return
  }
  const nextOpen = !open.value
  if (nextOpen) {
    panelStyle.value = {
      position: 'fixed',
      left: '0',
      top: '0',
      visibility: 'hidden',
      zIndex: '300'
    }
    open.value = true
    void adjustPosition(true).then(() => {
      schedulePosition()
      if (open.value && props.searchable) {
        searchInput.value?.focus({preventScroll: true})
      }
    })
  } else {
    close()
  }
}

function close() {
  open.value = false
  searchText.value = ''
  if (positionFrame !== null) {
    cancelAnimationFrame(positionFrame)
    positionFrame = null
  }
}

function selectOption(option: { value: string | number; label: string; disabled?: boolean }) {
  if (option.disabled) {
    return
  }
  if (props.multiple) {
    const current = selectedValues()
    const next = current.includes(option.value)
        ? current.filter((value) => value !== option.value)
        : [...current, option.value]
    emit('update:modelValue', next)
    emit('change', next)
    return
  }
  emit('update:modelValue', option.value)
  emit('change', option.value)
  close()
}

function clearValue(event: MouseEvent) {
  event.stopPropagation()
  if (props.disabled) {
    return
  }
  const empty: string | number | Array<string | number> | null = props.multiple ? [] : null
  emit('update:modelValue', empty)
  emit('change', empty)
  close()
}

function handleTriggerKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && open.value) {
    event.preventDefault()
    close()
    triggerRef.value?.focus()
  }
  if (props.searchable && (event.key === 'Enter' || event.key === 'ArrowDown' || event.key === 'ArrowUp')) {
    if (event.isComposing) {
      return
    }
    event.preventDefault()
    if (!open.value) {
      toggleOpen()
    } else {
      handlePanelKeydown(event)
    }
  }
}

function handleSearchInput(event: Event) {
  searchText.value = (event.target as HTMLInputElement).value
  if (!open.value) {
    toggleOpen()
  }
}

function focusSearch() {
  if (!open.value) {
    toggleOpen()
  }
  searchInput.value?.focus({preventScroll: true})
}

function handleDocumentClick(event: MouseEvent) {
  const root = rootRef.value
  const panel = panelRef.value
  const path = event.composedPath()
  if (root && panel && !path.includes(root) && !path.includes(panel)) {
    close()
  }
}

function handleViewportChange() {
  if (open.value) {
    schedulePosition()
  }
}

function handlePanelKeydown(event: KeyboardEvent) {
  if (props.searchable && event.isComposing) {
    return
  }
  if (event.key === 'Escape') {
    event.preventDefault()
    close()
    triggerRef.value?.focus()
    return
  }
  if (props.searchable && event.key === 'Enter' && event.target === searchInput.value && !event.isComposing) {
    event.preventDefault()
    const option = filteredOptions.value.find(option => !option.disabled)
    if (option) {
      selectOption(option)
    }
    return
  }
  if (event.key !== 'ArrowDown' && event.key !== 'ArrowUp') {
    return
  }
  event.preventDefault()
  const items = Array.from(panelRef.value?.querySelectorAll<HTMLElement>('[role="option"]') || [])
  if (items.length === 0) {
    return
  }
  const currentIndex = items.indexOf(document.activeElement as HTMLElement)
  const nextIndex = event.key === 'ArrowDown'
      ? (currentIndex + 1) % items.length
      : (currentIndex - 1 + items.length) % items.length
  items[nextIndex]?.focus()
}

function handlePanelScroll(event: Event) {
  if (!props.hasMore || props.loadingMore) {
    return
  }
  const panel = event.currentTarget as HTMLElement
  if (props.searchable && panel.scrollTop === 0) {
    return
  }
  if (panel.scrollHeight - panel.scrollTop - panel.clientHeight <= 24) {
    emit('load-more')
  }
}

watch(normalizedOptions, () => {
  if (open.value) {
    schedulePosition()
  }
})

watch(searchText, () => {
  if (open.value) {
    if (panelRef.value) {
      panelRef.value.scrollTop = 0
    }
    schedulePosition()
  }
})

onMounted(() => {
  document.addEventListener('click', handleDocumentClick)
  window.addEventListener('resize', handleViewportChange)
  window.addEventListener('scroll', handleViewportChange, true)
})
onBeforeUnmount(() => {
  if (positionFrame !== null) {
    cancelAnimationFrame(positionFrame)
  }
  document.removeEventListener('click', handleDocumentClick)
  window.removeEventListener('resize', handleViewportChange)
  window.removeEventListener('scroll', handleViewportChange, true)
})
</script>

<template>
  <div ref="rootRef" :class="[`system-select--${size}`, { 'is-open': open, 'is-disabled': disabled }]"
       class="system-select">
    <div v-if="searchable" ref="triggerRef" class="system-select__trigger" tabindex="-1" @click="focusSearch">
      <input ref="searchInput" :value="open ? searchText : displayText" :disabled="disabled"
             :placeholder="displayText || placeholder" :aria-expanded="open" aria-label="筛选选项"
             aria-autocomplete="list" aria-haspopup="listbox" autocomplete="off" role="combobox" type="search"
             class="system-select__trigger-input" @focus="focusSearch" @input="handleSearchInput"
             @keydown="handleTriggerKeydown"/>
      <button v-if="clearable && selectedValues().length > 0" aria-label="清除" :disabled="disabled"
              class="system-select__clear system-select__icon-button" type="button" @click="clearValue">×</button>
      <button aria-label="展开或收起选项" :disabled="disabled" :aria-expanded="open"
              class="system-select__caret system-select__icon-button" type="button" @click.stop="toggleOpen">
        <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
             stroke-width="2.2" viewBox="0 0 24 24" width="16"><path d="m6 9 6 6 6-6"/></svg>
      </button>
    </div>
    <button
        v-else
        ref="triggerRef"
        :aria-expanded="open"
        :disabled="disabled"
        aria-haspopup="listbox"
        class="system-select__trigger"
        type="button"
        @click="toggleOpen"
        @keydown="handleTriggerKeydown"
    >
      <span :class="{ 'is-placeholder': !displayText }" :title="displayText || placeholder"
            class="system-select__value">{{
          displayText || placeholder
        }}</span>
      <span v-if="clearable && selectedValues().length > 0" aria-label="清除" class="system-select__clear" role="button"
            @click="clearValue">×</span>
      <span aria-hidden="true" class="system-select__caret">
        <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
             stroke-width="2.2"
             viewBox="0 0 24 24" width="16"><path d="m6 9 6 6 6-6"/></svg>
      </span>
    </button>

    <Teleport to="body">
      <div v-if="open" ref="panelRef" :role="searchable ? undefined : 'listbox'" :style="panelStyle" class="system-select__panel"
           @keydown="handlePanelKeydown" @scroll.stop="handlePanelScroll">
        <div :role="searchable ? 'listbox' : undefined">
          <div
              v-for="option in filteredOptions"
              :key="String(option.value)"
              :aria-disabled="option.disabled || undefined"
              :aria-selected="isSelected(option.value)"
              :class="{ 'is-selected': isSelected(option.value), 'is-disabled': option.disabled }"
              class="system-select__option"
              role="option"
              tabindex="0"
              @click="selectOption(option)"
          >
            <span :title="option.label" class="system-select__option-label">{{ option.label }}</span>
            <span v-if="isSelected(option.value)" aria-hidden="true" class="system-select__check">
              <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                   stroke-width="2.4"
                   viewBox="0 0 24 24" width="16"><path d="M20 6 9 17l-5-5"/></svg>
            </span>
          </div>
          <div v-if="searchable && !filteredOptions.length && !loadingMore" class="system-select__loading" role="status">
            {{ hasMore ? '已加载选项中无匹配项' : '暂无匹配选项' }}
          </div>
        </div>
        <div v-if="loadingMore" class="system-select__loading">加载中...</div>
        <button v-if="searchable && hasMore" :disabled="loadingMore" class="system-select__load-more" type="button"
                @click="emit('load-more')">{{ loadingMore ? '加载中...' : '加载更多' }}</button>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.system-select {
  position: relative;
  width: 100%;
  min-width: 0;
  max-width: 100%;
  font-family: "Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", sans-serif;
}

.system-select__trigger {
  width: 100%;
  min-width: 0;
  max-width: 100%;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  color: #16324a;
  min-height: 42px;
  padding: 8px 13px;
  outline: none;
  cursor: pointer;
  font: inherit;
  font-size: 13px;
  font-weight: 600;
  text-align: left;
}

.system-select__trigger:focus-visible,
.system-select.is-open .system-select__trigger {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.system-select__trigger:disabled {
  cursor: not-allowed;
  opacity: .62;
}

.system-select__value {
  flex: 1 1 auto;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-select__value.is-placeholder {
  color: #9db3c3;
  font-weight: 500;
}

.system-select__clear {
  flex: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  color: #7b95a9;
  font-size: 13px;
  line-height: 1;
  cursor: pointer;
}

.system-select__clear:hover {
  background: #e6f5fd;
  color: #0099cc;
}

.system-select__caret {
  flex: none;
  display: inline-flex;
  color: #7b95a9;
  transition: transform .16s ease;
}

.system-select.is-open .system-select__caret {
  transform: rotate(180deg);
  color: #0099cc;
}

.system-select__panel {
  border: 1.5px solid #0099cc;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 18px 38px rgba(24, 72, 108, .18);
  padding: 7px;
  max-height: 218px;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: #a9c8dc transparent;
}

.system-select__panel::-webkit-scrollbar {
  width: 8px;
}

.system-select__panel::-webkit-scrollbar-track {
  background: transparent;
}

.system-select__panel::-webkit-scrollbar-thumb {
  background: #a9c8dc;
  border-radius: 8px;
  border: 2px solid #ffffff;
}

.system-select .system-select__trigger > .system-select__trigger-input {
  box-sizing: border-box;
  flex: 1 1 auto;
  width: 100%;
  min-width: 0;
  min-height: 0;
  height: auto;
  padding: 0;
  border: 0;
  border-radius: 0;
  background: transparent;
  color: inherit;
  font: inherit;
  outline: none;
  box-shadow: none;
}

.system-select__trigger-input::placeholder {
  color: #9db3c3;
  font-weight: 500;
}

.system-select__trigger-input::-webkit-search-cancel-button {
  display: none;
}

.system-select .system-select__icon-button {
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
}

.system-select.is-disabled .system-select__trigger {
  cursor: not-allowed;
  opacity: .62;
}

.system-select__load-more {
  display: block;
  width: 100%;
  min-height: 30px;
  margin-top: 4px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: var(--hk-primary, #0099cc);
  font: inherit;
  font-size: 12px;
  cursor: pointer;
}

.system-select__load-more:hover,
.system-select__load-more:focus-visible {
  background: var(--hk-primary-soft, #eef7fd);
}

.system-select__load-more:disabled {
  cursor: not-allowed;
  opacity: .62;
}

.system-select__option {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 40px;
  padding: 9px 12px;
  border-radius: 9px;
  color: #38566d;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  outline: none;
}

.system-select__option:hover,
.system-select__option:focus-visible {
  background: #eef7fd;
  color: #16324a;
}

.system-select__option.is-selected {
  background: #e6f5fd;
  color: #026f96;
}

.system-select__option.is-disabled {
  cursor: not-allowed;
  opacity: .55;
}

.system-select__option-label {
  flex: 1 1 auto;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.system-select__check {
  flex: none;
  display: inline-flex;
  color: #0099cc;
}

.system-select__loading {
  padding: 9px 12px;
  color: #6f8799;
  font-size: 12px;
  text-align: center;
}

.system-select--small {
  width: auto;
}

.system-select--small .system-select__trigger {
  width: auto;
  min-width: 110px;
  min-height: 30px;
  padding: 4px 10px;
  border-radius: 8px;
  font-size: 13px;
}

.system-select--small .system-select__option {
  min-height: 32px;
  padding: 6px 10px;
  font-size: 13px;
  border-radius: 8px;
}
</style>

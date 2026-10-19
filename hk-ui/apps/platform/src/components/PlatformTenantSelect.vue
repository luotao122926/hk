<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, ref, shallowRef} from 'vue'
import type {TenantOption} from '@hk/core'

const props = defineProps<{
  tenants: TenantOption[]
  modelValue: string | number | null
  loading: boolean
  errorMessage?: string
}>()

const emit = defineEmits<{
  change: [tenantId: string | number]
}>()

const rootRef = ref<HTMLElement | null>(null)
const triggerRef = ref<HTMLButtonElement | null>(null)
const panelRef = ref<HTMLDivElement | null>(null)
const open = shallowRef(false)
const panelStyle = ref<Record<string, string>>({})
let positionFrame: number | null = null

const options = computed(() => props.tenants.map((tenant) => ({
  value: tenant.tenantId,
  label: `${tenant.tenantName} (${tenant.tenantCode})`
})))
const selectedOption = computed(() => options.value.find(
    (option) => String(option.value) === String(props.modelValue ?? '')
))
const placeholder = computed(() => props.loading ? '租户加载中...' : '暂无可访问租户')
const disabled = computed(() => props.loading || options.value.length === 0)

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
    panelStyle.value = {...style, top: '0', visibility: 'hidden'}
    await nextTick()
  }

  const margin = 6
  if (rect.bottom + panel.clientHeight + margin <= window.innerHeight) {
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

function close() {
  open.value = false
  if (positionFrame !== null) {
    cancelAnimationFrame(positionFrame)
    positionFrame = null
  }
}

function toggleOpen() {
  if (disabled.value) {
    return
  }
  if (open.value) {
    close()
    return
  }
  panelStyle.value = {position: 'fixed', left: '0', top: '0', visibility: 'hidden', zIndex: '300'}
  open.value = true
  void adjustPosition(true).then(schedulePosition)
}

function selectOption(option: { value: string | number }) {
  if (String(option.value) !== String(props.modelValue ?? '')) {
    emit('change', option.value)
  }
  close()
}

function handleDocumentClick(event: MouseEvent) {
  const target = event.target as Node
  if (!rootRef.value?.contains(target) && !panelRef.value?.contains(target)) {
    close()
  }
}

function handleViewportChange() {
  if (open.value) {
    schedulePosition()
  }
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key !== 'Escape') {
    return
  }
  close()
  triggerRef.value?.focus()
}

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
  <div ref="rootRef" class="platform-tenant-select">
    <span class="platform-tenant-select__label">当前租户</span>
    <div :class="{'is-open': open, 'is-disabled': disabled}" class="platform-tenant-select__control">
      <button
          ref="triggerRef"
          :aria-expanded="open"
          :disabled="disabled"
          aria-haspopup="listbox"
          class="platform-tenant-select__trigger"
          type="button"
          @click="toggleOpen"
          @keydown="handleKeydown"
      >
        <span :class="{'is-placeholder': !selectedOption}" class="platform-tenant-select__value">
          {{ selectedOption?.label || placeholder }}
        </span>
        <span aria-hidden="true" class="platform-tenant-select__caret">
          <svg viewBox="0 0 24 24">
            <path d="m6 9 6 6 6-6"/>
          </svg>
        </span>
      </button>
    </div>
    <span v-if="errorMessage" class="platform-tenant-select__error">{{ errorMessage }}</span>

    <Teleport to="body">
      <div
          v-if="open"
          ref="panelRef"
          :style="panelStyle"
          class="platform-tenant-select__panel"
          role="listbox"
          @keydown="handleKeydown"
      >
        <button
            v-for="option in options"
            :key="String(option.value)"
            :aria-selected="String(option.value) === String(modelValue ?? '')"
            :class="{'is-selected': String(option.value) === String(modelValue ?? '')}"
            class="platform-tenant-select__option"
            role="option"
            type="button"
            @click="selectOption(option)"
        >
          <span>{{ option.label }}</span>
          <span v-if="String(option.value) === String(modelValue ?? '')" aria-hidden="true">{{ '\u2713' }}</span>
        </button>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.platform-tenant-select {
  width: 300px;
  max-width: 100%;
  min-width: 0;
  flex: 0 1 300px;
  display: flex;
  align-items: center;
  gap: 9px;
  font-family: "Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", sans-serif;
}

.platform-tenant-select__label {
  flex: none;
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.platform-tenant-select__control {
  min-width: 0;
  flex: 1;
}

.platform-tenant-select__trigger {
  box-sizing: border-box;
  width: 100%;
  height: 42px;
  min-height: 42px;
  padding: 8px 13px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  color: #16324a;
  font: inherit;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  outline: none;
  text-align: left;
}

.platform-tenant-select__trigger:focus-visible,
.platform-tenant-select__control.is-open .platform-tenant-select__trigger {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, 0.11);
}

.platform-tenant-select__trigger:disabled {
  cursor: not-allowed;
  opacity: 0.62;
}

.platform-tenant-select__value {
  min-width: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.platform-tenant-select__value.is-placeholder {
  color: #71889a;
  font-weight: 500;
}

.platform-tenant-select__caret {
  width: 18px;
  height: 18px;
  flex: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #7b95a9;
  line-height: 0;
  transition: transform 0.16s ease;
}

.platform-tenant-select__caret svg {
  display: block;
  width: 16px;
  height: 16px;
  fill: none;
  stroke: currentColor;
  stroke-linecap: round;
  stroke-linejoin: round;
  stroke-width: 2.2;
}

.platform-tenant-select__control.is-open .platform-tenant-select__caret {
  color: #0099cc;
  transform: rotate(180deg);
}

.platform-tenant-select__error {
  max-width: 150px;
  color: #b91c1c;
  font-size: 12px;
  line-height: 1.35;
}

.platform-tenant-select__panel {
  max-height: 218px;
  padding: 7px;
  overflow-y: auto;
  border: 1.5px solid #0099cc;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(24, 72, 108, 0.18);
  scrollbar-width: thin;
  scrollbar-color: #a9c8dc transparent;
}

.platform-tenant-select__option {
  width: 100%;
  min-height: 40px;
  padding: 9px 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: #38566d;
  font-family: "Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", sans-serif;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  outline: none;
  text-align: left;
}

.platform-tenant-select__option:hover,
.platform-tenant-select__option:focus-visible {
  background: #eef7fd;
  color: #16324a;
}

.platform-tenant-select__option.is-selected {
  background: #e6f5fd;
  color: #026f96;
}

@media (prefers-reduced-motion: reduce) {
  .platform-tenant-select__caret {
    transition: none;
  }
}

@media (max-width: 760px) {
  .platform-tenant-select {
    width: auto;
    flex: 1 1 auto;
  }
}
</style>

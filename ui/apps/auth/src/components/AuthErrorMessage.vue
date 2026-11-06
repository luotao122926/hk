<script lang="ts" setup>
import {computed, nextTick, onUnmounted, reactive, shallowRef, useTemplateRef, watch} from 'vue'

const props = withDefaults(defineProps<{
  message: string
  maxLength?: number
}>(), {
  maxLength: 200
})

const triggerRef = useTemplateRef<HTMLElement>('trigger')
const open = shallowRef(false)
const position = reactive({left: 12, top: 12})
let closeTimer: ReturnType<typeof setTimeout> | undefined

const characters = computed(() => Array.from(props.message || ''))
const overflowed = computed(() => characters.value.length > props.maxLength)
const displayMessage = computed(() => overflowed.value
    ? `${characters.value.slice(0, props.maxLength).join('')}...`
    : props.message)

function clearCloseTimer() {
  if (closeTimer !== undefined) {
    clearTimeout(closeTimer)
    closeTimer = undefined
  }
}

function updatePosition() {
  const trigger = triggerRef.value
  if (!trigger) {
    return
  }

  const rect = trigger.getBoundingClientRect()
  const gap = 8
  const margin = 12
  const panelWidth = Math.min(520, window.innerWidth - margin * 2)
  const panelHeight = Math.min(320, window.innerHeight - margin * 2)
  const left = Math.min(Math.max(margin, rect.left), window.innerWidth - panelWidth - margin)
  const belowTop = rect.bottom + gap
  const top = belowTop + panelHeight <= window.innerHeight - margin
      ? belowTop
      : Math.max(margin, rect.top - panelHeight - gap)

  position.left = left
  position.top = top
}

async function showFullMessage() {
  clearCloseTimer()
  if (!overflowed.value) {
    return
  }
  open.value = true
  await nextTick()
  updatePosition()
  window.addEventListener('resize', updatePosition)
  window.addEventListener('scroll', updatePosition, true)
}

function hideFullMessage() {
  clearCloseTimer()
  open.value = false
  window.removeEventListener('resize', updatePosition)
  window.removeEventListener('scroll', updatePosition, true)
}

function scheduleHide() {
  clearCloseTimer()
  closeTimer = setTimeout(hideFullMessage, 120)
}

watch(() => props.message, hideFullMessage)
onUnmounted(hideFullMessage)
</script>

<template>
  <div
      ref="trigger"
      :class="{'auth-error-message--overflowed': overflowed}"
      class="auth-error-message"
      role="alert"
      tabindex="0"
      @blur="scheduleHide"
      @focus="showFullMessage"
      @mouseenter="showFullMessage"
      @mouseleave="scheduleHide"
  >
    {{ displayMessage }}
  </div>

  <Teleport to="body">
    <div
        v-if="open"
        :style="{left: `${position.left}px`, top: `${position.top}px`}"
        class="auth-error-tooltip"
        role="tooltip"
        @mouseenter="clearCloseTimer"
        @mouseleave="scheduleHide"
    >
      {{ message }}
    </div>
  </Teleport>
</template>

<style scoped>
.auth-error-message {
  min-width: 0;
  max-width: 100%;
  margin: 0;
  padding: 12px 14px;
  border-radius: 12px;
  background: #fef2f2;
  color: #b42318;
  font-size: 14px;
  line-height: 1.55;
  overflow-wrap: anywhere;
  word-break: break-word;
  white-space: pre-wrap;
}

.auth-error-message--overflowed {
  cursor: help;
}

.auth-error-message:focus-visible {
  outline: 2px solid #dc2626;
  outline-offset: 2px;
}

.auth-error-tooltip {
  position: fixed;
  z-index: 80;
  width: min(520px, calc(100vw - 24px));
  height: min(320px, calc(100vh - 24px));
  overflow: auto;
  box-sizing: border-box;
  padding: 16px;
  border: 1px solid #fecaca;
  border-radius: 12px;
  background: #fffafa;
  color: #991b1b;
  box-shadow: 0 8px 18px rgba(127, 29, 29, 0.16);
  font-family: inherit;
  font-size: 13px;
  line-height: 1.6;
  overflow-wrap: anywhere;
  word-break: break-word;
  white-space: pre-wrap;
  user-select: text;
}

@media (prefers-reduced-motion: reduce) {
  .auth-error-message,
  .auth-error-tooltip {
    scroll-behavior: auto;
  }
}
</style>

<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch} from 'vue'
import {type PromptRequest, resolvePrompt, subscribePrompt} from '@hk/core/prompt'

const activePrompt = shallowRef<PromptRequest | null>(null)
const confirmButton = useTemplateRef<HTMLButtonElement>('confirmButton')
let unsubscribe: (() => void) | undefined
let previousFocus: HTMLElement | null = null
let previousBodyOverflow = ''

const iconText = computed(() => {
  if (activePrompt.value?.type === 'notice') return 'i'
  if (activePrompt.value?.type === 'error') return 'x'
  return '!'
})

function settle(confirmed: boolean) {
  if (activePrompt.value) {
    resolvePrompt(activePrompt.value.id, confirmed)
  }
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && activePrompt.value?.showCancel) {
    event.preventDefault()
    settle(false)
  }
}

watch(activePrompt, async (request, previousRequest) => {
  if (request) {
    if (!previousRequest) {
      previousFocus = document.activeElement instanceof HTMLElement ? document.activeElement : null
      previousBodyOverflow = document.body.style.overflow
      document.body.style.overflow = 'hidden'
    }
    await nextTick()
    confirmButton.value?.focus()
    return
  }

  document.body.style.overflow = previousBodyOverflow
  previousFocus?.focus()
  previousFocus = null
})

onMounted(() => {
  unsubscribe = subscribePrompt((request) => {
    activePrompt.value = request
  })
  document.addEventListener('keydown', handleKeydown)
})

onBeforeUnmount(() => {
  unsubscribe?.()
  document.removeEventListener('keydown', handleKeydown)
  document.body.style.overflow = previousBodyOverflow
})
</script>

<template>
  <Teleport to="body">
    <Transition name="system-prompt">
      <div v-if="activePrompt" class="system-prompt-mask">
        <section
            :class="`system-prompt--${activePrompt.type}`"
            aria-describedby="system-prompt-message"
            aria-labelledby="system-prompt-title"
            aria-modal="true"
            class="system-prompt"
            role="alertdialog"
        >
          <div class="system-prompt__heading">
            <span aria-hidden="true" class="system-prompt__icon">{{ iconText }}</span>
            <h2 id="system-prompt-title">{{ activePrompt.title }}</h2>
          </div>

          <p id="system-prompt-message" class="system-prompt__message">{{ activePrompt.message }}</p>

          <footer class="system-prompt__actions">
            <button
                v-if="activePrompt.showCancel"
                class="system-prompt__button system-prompt__button--cancel"
                type="button"
                @click="settle(false)"
            >
              {{ activePrompt.cancelText }}
            </button>
            <button
                ref="confirmButton"
                class="system-prompt__button system-prompt__button--confirm"
                type="button"
                @click="settle(true)"
            >
              {{ activePrompt.confirmText }}
            </button>
          </footer>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.system-prompt-mask {
  position: fixed;
  inset: 0;
  z-index: 10000;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, 0.48);
  backdrop-filter: blur(3px);
}

.system-prompt {
  width: min(440px, 100%);
  max-height: min(520px, calc(100vh - 40px));
  overflow: hidden;
  border: 1px solid #d8dee8;
  border-top: 4px solid var(--prompt-color);
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 24px 64px rgba(15, 23, 42, 0.22);
}

.system-prompt--warn {
  --prompt-color: #d97706;
  --prompt-soft: #fff7ed;
}

.system-prompt--notice {
  --prompt-color: #2563eb;
  --prompt-soft: #eff6ff;
}

.system-prompt--error {
  --prompt-color: #dc2626;
  --prompt-soft: #fef2f2;
}

.system-prompt__heading {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 22px 12px;
}

.system-prompt__heading h2 {
  margin: 0;
  color: #172033;
  font-size: 18px;
  line-height: 1.4;
}

.system-prompt__icon {
  flex: 0 0 30px;
  width: 30px;
  height: 30px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: var(--prompt-soft);
  color: var(--prompt-color);
  font-size: 18px;
  font-weight: 800;
  text-transform: uppercase;
}

.system-prompt__message {
  max-height: 300px;
  margin: 0;
  padding: 4px 22px 22px 64px;
  overflow: auto;
  color: #475569;
  font-size: 14px;
  line-height: 1.75;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.system-prompt__actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 14px 22px;
  border-top: 1px solid #e5e9f0;
  background: #f8fafc;
}

.system-prompt__button {
  min-width: max-content;
  height: 36px;
  border: 1px solid transparent;
  border-radius: 6px;
  padding: 0 18px;
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
  cursor: pointer;
}

.system-prompt__button--cancel {
  border-color: #cbd5e1;
  background: #ffffff;
  color: #334155;
}

.system-prompt__button--confirm {
  background: var(--prompt-color);
  color: #ffffff;
}

.system-prompt__button:hover {
  filter: brightness(0.96);
}

.system-prompt__button:active {
  transform: translateY(1px);
}

.system-prompt__button:focus-visible {
  outline: 3px solid color-mix(in srgb, var(--prompt-color) 28%, transparent);
  outline-offset: 2px;
}

.system-prompt-enter-active,
.system-prompt-leave-active {
  transition: opacity 0.16s ease;
}

.system-prompt-enter-active .system-prompt,
.system-prompt-leave-active .system-prompt {
  transition: opacity 0.16s ease, transform 0.16s ease;
}

.system-prompt-enter-from,
.system-prompt-leave-to {
  opacity: 0;
}

.system-prompt-enter-from .system-prompt,
.system-prompt-leave-to .system-prompt {
  opacity: 0;
  transform: translateY(8px) scale(0.98);
}

@media (max-width: 520px) {
  .system-prompt__heading {
    padding: 18px 18px 10px;
  }

  .system-prompt__message {
    padding: 4px 18px 20px;
  }

  .system-prompt__actions {
    padding: 12px 18px;
  }
}
</style>

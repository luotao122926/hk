<script lang="ts" setup>
import SystemButton from './SystemButton.vue'

defineProps<{
  open: boolean
  title: string
  eyebrow?: string
  width?: string
  loading?: boolean
  confirmDisabled?: boolean
  statusText?: string
  confirmText?: string
  cancelText?: string
  hideFooter?: boolean
  closeLabel?: string
  zIndex?: number
}>()

const emit = defineEmits<{
  close: []
  submit: []
  keydown: [event: KeyboardEvent]
}>()

function close() {
  emit('close')
}

function submit() {
  emit('submit')
}
</script>

<template>
  <Teleport to="body">
    <div v-if="open" :style="{zIndex}" class="system-dialog-mask">
      <section :style="{width: width || 'min(720px, 100%)'}" :aria-label="title" aria-modal="true"
               class="system-dialog-panel" role="dialog" @keydown="emit('keydown', $event)">
        <header class="system-dialog-header">
          <div>
            <p v-if="eyebrow" class="system-dialog-eyebrow">{{ eyebrow }}</p>
            <h2 class="system-dialog-title">{{ title }}</h2>
          </div>
          <button :aria-label="closeLabel || '关闭'" class="system-dialog-close" type="button" @click="close">关闭</button>
        </header>

        <div class="system-dialog-body">
          <slot/>
        </div>

        <footer v-if="!hideFooter" class="system-dialog-footer">
          <span v-if="statusText" class="system-dialog-status">{{ statusText }}</span>
          <div class="system-dialog-actions">
            <slot :close="close" :submit="submit" name="footer">
              <SystemButton size="dialog" variant="ghost" @click="close">{{
                  cancelText || '取消'
                }}
              </SystemButton>
              <SystemButton :disabled="loading || confirmDisabled" size="dialog" variant="primary" @click="submit">
                {{ loading ? '保存中...' : confirmText || '保存' }}
              </SystemButton>
            </slot>
          </div>
        </footer>
      </section>
    </div>
  </Teleport>
</template>

<style scoped>
.system-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 80;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(23, 46, 66, .34);
}

.system-dialog-panel {
  position: relative;
  border: 1px solid #cde3f2;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 22px 50px rgba(24, 72, 108, .16), 0 0 0 1px rgba(0, 153, 204, .05);
  max-height: calc(100vh - 48px);
  display: flex;
  flex-direction: column;
}

.system-dialog-panel::before,
.system-dialog-panel::after {
  content: "";
  position: absolute;
  width: 26px;
  height: 26px;
  border-color: #0099cc;
  opacity: .65;
  pointer-events: none;
}

.system-dialog-panel::before {
  top: -1px;
  left: -1px;
  border-top: 3px solid;
  border-left: 3px solid;
  border-top-left-radius: 16px;
}

.system-dialog-panel::after {
  right: -1px;
  bottom: -1px;
  border-right: 3px solid;
  border-bottom: 3px solid;
  border-bottom-right-radius: 16px;
}

.system-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 20px 26px 17px;
  border-bottom: 1px solid #dbe7f1;
  border-radius: 15px 15px 0 0;
  background: linear-gradient(90deg, #f3faff 0%, #ffffff 55%, #eaf7fc 100%);
}

.system-dialog-eyebrow {
  margin: 0 0 6px;
  color: #0099cc;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.system-dialog-title {
  margin: 0;
  color: #16324a;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: .01em;
}

.system-dialog-close {
  border: 1px solid #cde3f2;
  border-radius: 9px;
  background: #ffffff;
  color: #6b8399;
  min-height: 34px;
  padding: 0 14px;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.system-dialog-close:hover {
  background: #eef7fc;
  color: #0099cc;
}

.system-dialog-body {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  padding: 22px 26px 20px;
  scrollbar-width: thin;
  scrollbar-color: #a9c8dc transparent;
}

.system-dialog-body::-webkit-scrollbar {
  width: 8px;
}

.system-dialog-body::-webkit-scrollbar-track {
  background: transparent;
}

.system-dialog-body::-webkit-scrollbar-thumb {
  background: #a9c8dc;
  border-radius: 8px;
  border: 2px solid #ffffff;
}

.system-dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 26px;
  border-top: 1px solid #dbe7f1;
  border-radius: 0 0 15px 15px;
  background: #f7fbfe;
}

.system-dialog-status {
  color: #6b8399;
  font-size: 12px;
  font-weight: 500;
}

.system-dialog-actions {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

.system-dialog-actions :deep(> button) {
  min-height: 40px !important;
  padding-inline: 19px !important;
  border-radius: 10px !important;
  font-family: inherit;
  font-size: 14px !important;
  font-weight: 600 !important;
  white-space: nowrap;
}

@media (max-width: 760px) {
  .system-dialog-mask {
    padding: 12px;
  }

  .system-dialog-header,
  .system-dialog-body,
  .system-dialog-footer {
    padding-left: 17px;
    padding-right: 17px;
  }
}
</style>

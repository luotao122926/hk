<script lang="ts" setup>
import {ref, type Ref, shallowRef, useTemplateRef, watch} from 'vue'
import {useWorkspaceTheme, type WorkspaceTheme} from './workspace-theme'
import {useWorkspaceFloatingMenu} from './useWorkspaceFloatingMenu'

const props = defineProps<{
  userId?: string | number | null
}>()

const userIdRef = ref(props.userId)
const triggerRef = useTemplateRef<HTMLElement>('trigger')
const panelRef = useTemplateRef<HTMLElement>('panel')
const {open, panelStyle, close, toggle} = useWorkspaceFloatingMenu(triggerRef, panelRef, 350)
const {theme, themes, changed, loading, saving, previewTheme, resetPreview, saveTheme} = useWorkspaceTheme(
    userIdRef as Ref<string | number | null | undefined>
)
const saveFailed = shallowRef(false)

watch(() => props.userId, (value) => {
  userIdRef.value = value
})

function chooseTheme(next: WorkspaceTheme) {
  previewTheme(next)
}

async function save() {
  saveFailed.value = false
  try {
    await saveTheme()
    close()
  } catch {
    saveFailed.value = true
  }
}

watch(open, (visible) => {
  if (!visible) {
    resetPreview()
  }
})
</script>

<template>
  <div class="hk-appearance-menu">
    <button
        ref="trigger"
        :aria-expanded="open"
        aria-haspopup="dialog"
        class="hk-header-tool"
        type="button"
        @click="toggle"
    >
      <span aria-hidden="true" class="hk-header-tool__icon">⚙</span>
      <span>设置</span>
    </button>
    <Teleport to="body">
      <div v-if="open" ref="panel" :style="panelStyle" aria-label="个性化设置" class="hk-appearance-panel"
           role="dialog">
        <div class="hk-appearance-panel__header">
          <div>
            <p class="hk-appearance-panel__eyebrow">Appearance</p>
            <h2>个性化设置</h2>
          </div>
          <button aria-label="关闭个性化设置" class="hk-appearance-panel__close" type="button" @click="close">×</button>
        </div>
        <p class="hk-appearance-panel__hint">选择后立即预览当前平台的页面颜色。</p>
        <div class="hk-appearance-panel__section">
          <p class="hk-appearance-panel__label">背景样式</p>
          <button
              v-for="item in themes"
              :key="item.id"
              :class="{'is-selected': item.id === theme.id}"
              :disabled="loading || saving"
              class="hk-theme-option"
              type="button"
              @click="chooseTheme(item)"
          >
            <span class="hk-theme-option__preview">
              <i :style="{background: item.menuBackground}"/>
              <i :style="{background: item.pageBackground}"/>
              <i :style="{background: item.buttonBackground}"/>
            </span>
            <span class="hk-theme-option__name">{{ item.name }}</span>
            <span v-if="item.id === theme.id" aria-hidden="true" class="hk-theme-option__check">✓</span>
          </button>
        </div>
        <div class="hk-appearance-panel__section hk-appearance-panel__tokens">
          <p class="hk-appearance-panel__label">当前配色</p>
          <div class="hk-theme-token"><span>页面背景</span><code>{{ theme.pageBackground }}</code></div>
          <div class="hk-theme-token"><span>菜单背景</span><code>{{ theme.menuBackground }}</code></div>
          <div class="hk-theme-token"><span>按钮背景</span><code
              :style="{backgroundColor: theme.buttonBackground, color: theme.buttonText}">{{
              theme.buttonBackground
            }}</code></div>
        </div>
        <div class="hk-appearance-panel__footer">
          <span v-if="saveFailed">保存失败，请重试</span>
          <span v-else-if="loading">正在读取设置...</span>
          <span v-else>{{ changed ? '当前修改尚未保存' : '当前设置已保存' }}</span>
          <button :disabled="!changed || loading || saving" class="hk-appearance-panel__save" type="button"
                  @click="save">
            {{ saving ? '保存中...' : '保存设置' }}
          </button>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.hk-appearance-menu {
  position: relative;
}

.hk-header-tool {
  height: 34px;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 0 12px;
  border: 1px solid var(--hk-panel-border);
  border-radius: var(--system-control-radius, 10px);
  background: rgba(255, 255, 255, .76);
  color: var(--hk-text);
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  transition: border-color .16s ease, background .16s ease, color .16s ease;
}

.hk-header-tool:hover, .hk-header-tool:focus-visible {
  border-color: var(--hk-primary);
  background: var(--hk-primary-soft);
  color: var(--hk-primary);
  outline: none;
}

.hk-header-tool__icon {
  font-size: 15px;
  line-height: 1;
}

.hk-appearance-panel {
  position: fixed;
  z-index: 11000;
  padding: 18px;
  border: 1px solid var(--hk-panel-border);
  border-radius: 14px;
  background: var(--hk-panel-solid, #fff);
  box-shadow: 0 18px 42px rgba(24, 72, 108, .18);
}

.hk-appearance-panel__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.hk-appearance-panel__eyebrow {
  margin: 0 0 4px;
  color: var(--hk-primary);
  font-size: 10px;
  font-weight: 800;
  letter-spacing: .14em;
  text-transform: uppercase;
}

.hk-appearance-panel h2 {
  margin: 0;
  color: var(--hk-text);
  font-size: 18px;
  font-weight: 800;
}

.hk-appearance-panel__close {
  width: 28px;
  height: 28px;
  border: 1px solid var(--hk-panel-border);
  border-radius: 8px;
  background: transparent;
  color: var(--hk-text-soft);
  font-size: 20px;
  line-height: 1;
  cursor: pointer;
}

.hk-appearance-panel__close:hover {
  background: var(--hk-primary-soft);
  color: var(--hk-primary);
}

.hk-appearance-panel__hint {
  margin: 9px 0 16px;
  color: var(--hk-text-soft);
  font-size: 12px;
  line-height: 1.5;
}

.hk-appearance-panel__section {
  display: grid;
  gap: 8px;
}

.hk-appearance-panel__section + .hk-appearance-panel__section {
  margin-top: 18px;
}

.hk-appearance-panel__label {
  margin: 0 0 2px;
  color: var(--hk-text);
  font-size: 13px;
  font-weight: 800;
}

.hk-theme-option {
  min-height: 48px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 7px 9px;
  border: 1px solid var(--hk-panel-border);
  border-radius: 9px;
  background: transparent;
  color: var(--hk-text);
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
}

.hk-theme-option:hover, .hk-theme-option.is-selected {
  border-color: var(--hk-primary);
  background: var(--hk-primary-soft);
}

.hk-theme-option:disabled {
  opacity: .66;
  cursor: wait;
}

.hk-theme-option__preview {
  width: 54px;
  display: inline-flex;
  gap: 4px;
  flex: 0 0 auto;
}

.hk-theme-option__preview i {
  width: 15px;
  height: 25px;
  display: block;
  border-radius: 4px;
  border: 1px solid rgba(80, 110, 130, .16);
}

.hk-theme-option__name {
  flex: 1;
}

.hk-theme-option__check {
  color: var(--hk-primary);
  font-size: 16px;
  font-weight: 900;
}

.hk-theme-token {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: var(--hk-text-soft);
  font-size: 12px;
}

.hk-theme-token code {
  min-width: 82px;
  padding: 4px 7px;
  border: 1px solid var(--hk-panel-border);
  border-radius: 5px;
  background: var(--hk-primary-soft);
  color: var(--hk-text);
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 11px;
  text-align: center;
}

.hk-appearance-panel__footer {
  margin-top: 18px;
  padding-top: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  border-top: 1px solid var(--hk-panel-border);
}

.hk-appearance-panel__footer > span {
  color: var(--hk-text-soft);
  font-size: 12px;
}

.hk-appearance-panel__save {
  min-width: 88px;
  height: 34px;
  padding: 0 14px;
  border: 1px solid var(--hk-primary);
  border-radius: 8px;
  background: var(--hk-primary);
  color: var(--hk-primary-text, #fff);
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
}

.hk-appearance-panel__save:hover:not(:disabled) {
  filter: brightness(.94);
}

.hk-appearance-panel__save:focus-visible {
  outline: 2px solid var(--hk-primary);
  outline-offset: 2px;
}

.hk-appearance-panel__save:disabled {
  border-color: #cbd5e1;
  background: #e2e8f0;
  color: #94a3b8;
  cursor: not-allowed;
}
</style>

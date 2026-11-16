<script lang="ts" setup>
import {shallowRef, useTemplateRef, watch} from 'vue'
import {useWorkspaceFloatingMenu} from './useWorkspaceFloatingMenu'

const props = defineProps<{
  userAvatar?: string
  userLabel?: string
  userHref?: string
}>()

const emit = defineEmits<{
  logout: []
}>()

const triggerRef = useTemplateRef<HTMLElement>('trigger')
const panelRef = useTemplateRef<HTMLElement>('panel')
const {open, panelStyle, close, toggle} = useWorkspaceFloatingMenu(triggerRef, panelRef, 180)
const avatarFailed = shallowRef(false)

watch(() => props.userAvatar, () => {
  avatarFailed.value = false
})

function handleLogout() {
  close()
  emit('logout')
}
</script>

<template>
  <div class="hk-user-menu">
    <button
        ref="trigger"
        :aria-expanded="open"
        :aria-label="`${props.userLabel || '当前用户'}，打开用户功能`"
        :title="props.userLabel || '当前用户'"
        aria-haspopup="menu"
        class="hk-header-user"
        type="button"
        @click="toggle"
    >
      <img
          v-if="props.userAvatar && !avatarFailed"
          :src="props.userAvatar"
          alt=""
          class="hk-header-user__avatar-image"
          @error="avatarFailed = true"
      >
      <span v-else aria-hidden="true" class="hk-header-user__avatar-fallback">
        <span class="hk-header-user__avatar-head"></span>
        <span class="hk-header-user__avatar-body"></span>
      </span>
    </button>

    <Teleport to="body">
      <div
          v-if="open"
          ref="panel"
          :style="panelStyle"
          aria-label="用户功能"
          class="hk-user-panel"
          role="menu"
      >
        <a v-if="props.userHref" :href="props.userHref" class="hk-user-panel__item" role="menuitem" @click="close">
          <span aria-hidden="true" class="hk-user-panel__icon">◎</span>
          <span>个人中心</span>
        </a>
        <button class="hk-user-panel__item hk-user-panel__item--danger" role="menuitem" type="button"
                @click="handleLogout">
          <span aria-hidden="true" class="hk-user-panel__icon">↪</span>
          <span>退出登录</span>
        </button>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.hk-user-menu {
  position: relative;
}

.hk-header-user {
  width: 38px;
  height: 38px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 1px solid var(--hk-panel-border);
  border-radius: 50%;
  background: rgba(255, 255, 255, .76);
  cursor: pointer;
  transition: border-color .16s ease, background .16s ease, color .16s ease;
}

.hk-header-user:hover,
.hk-header-user:focus-visible,
.hk-header-user[aria-expanded="true"] {
  border-color: var(--hk-primary);
  background: var(--hk-primary-soft);
  color: var(--hk-primary);
  outline: none;
}

.hk-header-user__avatar-image,
.hk-header-user__avatar-fallback {
  width: 30px;
  height: 30px;
  display: block;
  border-radius: 50%;
}

.hk-header-user__avatar-image {
  object-fit: cover;
}

.hk-header-user__avatar-fallback {
  position: relative;
  overflow: hidden;
  background: var(--hk-primary-soft);
  color: var(--hk-primary);
}

.hk-header-user__avatar-head,
.hk-header-user__avatar-body {
  position: absolute;
  left: 50%;
  display: block;
  background: currentColor;
  transform: translateX(-50%);
}

.hk-header-user__avatar-head {
  top: 6px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.hk-header-user__avatar-body {
  bottom: 5px;
  width: 17px;
  height: 9px;
  border-radius: 9px 9px 4px 4px;
}

.hk-user-panel {
  position: fixed;
  z-index: 11000;
  display: grid;
  gap: 4px;
  padding: 7px;
  border: 1px solid var(--hk-panel-border);
  border-radius: 10px;
  background: var(--hk-panel-solid, #fff);
  box-shadow: 0 16px 38px rgba(24, 72, 108, .18);
}

.hk-user-panel__item {
  width: 100%;
  min-height: 34px;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 10px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: var(--hk-text);
  font: inherit;
  font-size: 13px;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
}

.hk-user-panel__item:hover,
.hk-user-panel__item:focus-visible {
  background: var(--hk-primary-soft);
  color: var(--hk-primary);
  outline: none;
}

.hk-user-panel__item--danger:hover,
.hk-user-panel__item--danger:focus-visible {
  background: #fff1f2;
  color: #be123c;
}

.hk-user-panel__icon {
  width: 18px;
  flex: 0 0 18px;
  font-size: 15px;
  line-height: 1;
  text-align: center;
}
</style>

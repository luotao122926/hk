<script lang="ts" setup>
import type {PermissionMenu, PermissionPage, PermissionSystem} from '@hk/core'

defineProps<{
  systems: PermissionSystem[]
  selectedSystemId: string
  selectedPageId: string
  menus: PermissionMenu[]
}>()

const emit = defineEmits<{
  selectSystem: [systemId: string | number]
  selectPage: [menu: PermissionMenu, page: PermissionPage]
}>()
</script>

<template>
  <aside class="platform-sidebar">
    <div class="platform-sidebar__brand">
      <span class="platform-sidebar__logo">HK</span>
      <div><strong>{{ systems.find(item => String(item.systemId) === selectedSystemId)?.name || '业务平台' }}</strong><small>Business workspace</small></div>
    </div>

    <nav aria-label="业务菜单" class="platform-sidebar__nav">
      <section v-for="menu in menus" :key="menu.menuId" class="platform-menu">
        <p>{{ menu.name }}</p>
        <button
            v-for="page in menu.pages"
            :key="page.pageId"
            :class="{'is-active': String(page.pageId) === selectedPageId}"
            type="button"
            @click="emit('selectPage', menu, page)"
        >
          <span aria-hidden="true">{{ page.icon || menu.icon || '·' }}</span>
          {{ page.name }}
        </button>
      </section>
      <p v-if="!menus.length" class="platform-sidebar__empty">暂无可访问页面</p>
    </nav>

    <div class="platform-systems" aria-label="可访问系统">
      <button
          v-for="system in systems"
          :key="system.systemId"
          :class="{'is-active': String(system.systemId) === selectedSystemId}"
          :title="system.name"
          type="button"
          @click="emit('selectSystem', system.systemId)"
      >
        <span>{{ system.icon || system.code.slice(0, 2) }}</span>
        <small>{{ system.code }}</small>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.platform-sidebar{width:260px;min-height:100vh;padding:18px 14px;display:flex;flex-direction:column;gap:18px;background:#101820;color:#e5edf5}.platform-sidebar__brand{display:flex;align-items:center;gap:11px;padding:6px 8px 16px;border-bottom:1px solid rgba(255,255,255,.1)}.platform-sidebar__logo{width:40px;height:40px;display:grid;place-items:center;border-radius:6px;background:#2f855a;color:#fff;font-weight:800}.platform-sidebar__brand strong,.platform-sidebar__brand small{display:block}.platform-sidebar__brand small{margin-top:3px;color:#8da0b3;font-size:11px}.platform-sidebar__nav{display:grid;gap:15px}.platform-menu{display:grid;gap:4px}.platform-menu p{margin:0 8px 3px;color:#8da0b3;font-size:11px;font-weight:700}.platform-menu button{min-height:36px;padding:0 10px;display:flex;align-items:center;gap:9px;border:0;border-radius:5px;background:transparent;color:#cbd5df;text-align:left;cursor:pointer}.platform-menu button:hover,.platform-menu button.is-active{background:#263746;color:#fff}.platform-menu button.is-active{box-shadow:inset 3px 0 #4ade80}.platform-sidebar__empty{margin:8px;color:#8da0b3;font-size:13px}.platform-systems{margin-top:auto;padding-top:14px;display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:7px;border-top:1px solid rgba(255,255,255,.1)}.platform-systems button{min-width:0;height:52px;padding:5px 3px;display:grid;place-items:center;border:1px solid transparent;border-radius:6px;background:#1a2835;color:#b8c6d3;cursor:pointer}.platform-systems button.is-active{border-color:#4ade80;background:#254536;color:#fff}.platform-systems span{font-size:13px;font-weight:800}.platform-systems small{max-width:100%;overflow:hidden;font-size:9px;text-overflow:ellipsis}.platform-systems button:focus-visible,.platform-menu button:focus-visible{outline:2px solid #4ade80;outline-offset:2px}@media(max-width:900px){.platform-sidebar{width:100%;min-height:auto}.platform-systems{grid-template-columns:repeat(auto-fit,minmax(56px,1fr))}}
</style>

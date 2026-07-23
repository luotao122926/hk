<script lang="ts" setup>
import {computed, toRef} from 'vue'
import type {PermissionResource, UserProfile} from '@hk/core'
import PlatformSidebar from './PlatformSidebar.vue'
import {usePlatformNavigation} from '../composables/usePlatformNavigation'

const props = defineProps<{
  loading: boolean
  errorMessage: string
  profile: UserProfile | null
  permissionResource: PermissionResource | null
}>()

const emit = defineEmits<{ logout: [] }>()
const navigation = usePlatformNavigation(toRef(props, 'permissionResource'))
const displayName = computed(() => props.profile?.nickName || props.profile?.userName || '平台用户')
</script>

<template>
  <div class="platform-layout">
    <PlatformSidebar
        :menus="navigation.menus.value"
        :selected-page-id="navigation.selectedPageId.value"
        :selected-system-id="navigation.selectedSystemId.value"
        :systems="navigation.systems.value"
        @select-page="navigation.selectPage"
        @select-system="navigation.selectSystem"
    />

    <section class="platform-main">
      <header class="platform-header">
        <div>
          <p>{{ navigation.selectedSystem.value?.code || 'BUSINESS' }}</p>
          <h1>{{ navigation.selectedItem.value?.page.name || navigation.selectedSystem.value?.name || '业务平台' }}</h1>
        </div>
        <div class="platform-account">
          <span>{{ displayName }}</span>
          <button type="button" @click="emit('logout')">退出登录</button>
        </div>
      </header>

      <main class="platform-content">
        <p v-if="loading" class="platform-state">正在加载用户权限...</p>
        <p v-else-if="errorMessage" class="platform-state is-error">{{ errorMessage }}</p>
        <section v-else-if="navigation.selectedItem.value" class="platform-page">
          <header>
            <div>
              <p>{{ navigation.selectedItem.value.menu.name }}</p>
              <h2>{{ navigation.selectedItem.value.page.name }}</h2>
            </div>
            <span>{{ navigation.selectedSystem.value?.name }}</span>
          </header>
          <div class="platform-page__body">
            <p>暂无页面数据</p>
          </div>
        </section>
        <p v-else class="platform-state">当前账号没有可访问的业务页面</p>
      </main>
    </section>
  </div>
</template>

<style scoped>
.platform-layout{min-height:100vh;display:flex;background:#eef2f4}.platform-main{flex:1;min-width:0;display:flex;flex-direction:column}.platform-header{min-height:76px;padding:16px 26px;display:flex;align-items:center;justify-content:space-between;gap:18px;border-bottom:1px solid #dbe3e8;background:#fff}.platform-header p,.platform-page header p{margin:0 0 5px;color:#64748b;font-size:11px;font-weight:700}.platform-header h1,.platform-page h2{margin:0;color:#17212b;letter-spacing:0}.platform-header h1{font-size:22px}.platform-account{display:flex;align-items:center;gap:12px;color:#475569;font-size:13px}.platform-account button{height:34px;padding:0 13px;border:0;border-radius:5px;background:#17212b;color:#fff;cursor:pointer}.platform-content{flex:1;padding:24px}.platform-page{min-height:calc(100vh - 124px);border:1px solid #dbe3e8;border-radius:6px;background:#fff}.platform-page>header{padding:20px 22px;display:flex;align-items:center;justify-content:space-between;border-bottom:1px solid #e6ecef}.platform-page h2{font-size:20px}.platform-page>header>span{color:#64748b;font-size:12px}.platform-page__body{padding:24px;color:#475569}.platform-page__body>p{margin:0 0 20px}.platform-page dl{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:1px;background:#dbe3e8;border:1px solid #dbe3e8}.platform-page dl div{padding:14px;background:#fff}.platform-page dt{color:#64748b;font-size:11px}.platform-page dd{margin:5px 0 0;color:#17212b;font-size:13px}.platform-state{margin:0;padding:18px;border:1px solid #dbe3e8;border-radius:6px;background:#fff;color:#64748b}.platform-state.is-error{border-color:#fecaca;color:#b91c1c}@media(max-width:900px){.platform-layout,.platform-header{flex-direction:column}.platform-header{align-items:stretch}.platform-content{padding:14px}.platform-page dl{grid-template-columns:1fr}}
</style>

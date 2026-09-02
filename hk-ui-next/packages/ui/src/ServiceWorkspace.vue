<script lang="ts" setup>
import AppShell from './AppShell.vue'

defineProps<{
  title: string
  description: string
  accent: string
  gatewayUrl: string
  gatewayPrefix: string
  envLabel: string
}>()
</script>

<template>
  <AppShell :accent="accent" :description="description" :env-label="envLabel" :title="title">
    <template #hero-extra>
      <div
          style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-top: 24px;">
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">Gateway Prefix</span>
            <strong class="hk-stat-value" style="font-size: 24px;">{{ gatewayPrefix }}</strong>
          </div>
        </div>
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">Gateway URL</span>
            <strong class="hk-stat-value" style="font-size: 20px; word-break: break-all;">{{ gatewayUrl }}</strong>
          </div>
        </div>
      </div>
    </template>

    <div class="hk-grid">
      <article class="hk-panel">
        <h2 class="hk-card-title">Service Boundary</h2>
        <p class="hk-card-desc">This app is isolated around one business domain and should own its own routes, screens
          and API composition.</p>
      </article>
      <article class="hk-panel">
        <h2 class="hk-card-title">Gateway Access</h2>
        <p class="hk-card-desc">All backend traffic still flows through the gateway. Service ownership is expressed with
          path prefixes instead of dedicated ports.</p>
      </article>
      <article class="hk-panel">
        <h2 class="hk-card-title">Migration Target</h2>
        <p class="hk-card-desc">Existing pages from the legacy `hk-ui` can be moved here module by module without
          blocking the current system.</p>
      </article>
    </div>
  </AppShell>
</template>


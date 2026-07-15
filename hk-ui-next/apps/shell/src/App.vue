<script setup lang="ts">
import { AppShell } from '@hk/ui'
import { resolveGatewayUrl, runtimeEnv, services } from '@hk/config'
</script>

<template>
  <AppShell
    :title="runtimeEnv.appTitle"
    description="Vue 3 + Vite host shell for the HK platform. This app becomes the new service hub and migration landing page."
    accent="#0f766e"
    :env-label="runtimeEnv.appEnv"
  >
    <template #hero-extra>
      <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-top: 24px;">
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">Gateway Origin</span>
            <strong class="hk-stat-value" style="font-size: 20px; word-break: break-all;">{{ runtimeEnv.gatewayOrigin }}</strong>
          </div>
        </div>
        <div class="hk-panel">
          <div class="hk-stat">
            <span class="hk-stat-label">Service Count</span>
            <strong class="hk-stat-value">{{ services.length }}</strong>
          </div>
        </div>
      </div>
    </template>

    <div class="hk-grid">
      <article
        v-for="service in services"
        :key="service.key"
        class="hk-panel"
        :style="{ borderTop: `5px solid ${service.accent}` }"
      >
        <p class="hk-eyebrow">{{ service.key }}</p>
        <h2 class="hk-card-title">{{ service.title }}</h2>
        <p class="hk-card-desc">{{ service.description }}</p>
        <p class="hk-card-desc">Gateway prefix: {{ service.prefix }}</p>
        <p class="hk-card-desc">Gateway URL: {{ resolveGatewayUrl(service.prefix) }}</p>
      </article>
    </div>
  </AppShell>
</template>

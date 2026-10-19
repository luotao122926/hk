<script lang="ts" setup>
defineProps<{
  title: string
  description: string
  accent: string
  envLabel: string
}>()
</script>

<template>
  <div class="hk-page">
    <main class="hk-shell">
      <section :style="{ borderTop: `6px solid ${accent}` }" class="hk-hero">
        <p class="hk-eyebrow">HK Frontend Workspace</p>
        <h1 class="hk-title">{{ title }}</h1>
        <p class="hk-desc">{{ description }}</p>
        <div style="margin-top: 18px;">
          <span :style="{ backgroundColor: accent }" class="hk-pill">{{ envLabel }}</span>
        </div>
        <slot name="hero-extra"/>
      </section>
      <section style="margin-top: 24px;">
        <slot/>
      </section>
    </main>
  </div>
</template>


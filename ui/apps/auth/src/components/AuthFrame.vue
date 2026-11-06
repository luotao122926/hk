<script lang="ts" setup>
defineProps<{
  title: string
}>()
</script>

<template>
  <div class="auth-page">
    <div class="auth-page__glow auth-page__glow--left"></div>
    <div class="auth-page__glow auth-page__glow--right"></div>
    <section class="auth-card">
      <h1 class="auth-card__title">{{ title }}</h1>
      <slot/>
    </section>
  </div>
</template>

<style scoped>
.auth-page {
  position: relative;
  box-sizing: border-box;
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  overflow-x: hidden;
  overflow-y: auto;
  background: radial-gradient(circle at top left, rgba(37, 99, 235, 0.18), transparent 28%),
  radial-gradient(circle at bottom right, rgba(14, 116, 144, 0.2), transparent 30%),
  linear-gradient(180deg, #f8fbff 0%, #eef4fb 100%);
}

.auth-page__glow {
  position: absolute;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.45;
}

.auth-page__glow--left {
  top: -80px;
  left: -80px;
  background: rgba(37, 99, 235, 0.35);
}

.auth-page__glow--right {
  right: -120px;
  bottom: -100px;
  background: rgba(8, 145, 178, 0.28);
}

.auth-card {
  position: relative;
  z-index: 1;
  box-sizing: border-box;
  min-width: 0;
  max-width: 100%;
  width: min(100%, 440px);
  padding: 32px;
  border-radius: 28px;
  border: 1px solid rgba(148, 163, 184, 0.18);
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(14px);
}

.auth-card > * {
  min-width: 0;
  max-width: 100%;
}

.auth-card__eyebrow {
  margin: 0 0 10px;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.18em;
  color: #475569;
}

.auth-card__title {
  margin: 0;
  font-size: 32px;
  line-height: 1.08;
  color: #0f172a;
}

.auth-card__subtitle {
  margin: 12px 0 0;
  color: #64748b;
  line-height: 1.7;
}

@media (max-width: 520px) {
  .auth-page {
    padding: 16px;
  }

  .auth-card {
    padding: 26px 22px;
    border-radius: 22px;
  }

  .auth-card__title {
    font-size: 28px;
  }
}
</style>

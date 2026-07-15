<template>
  <div class="app-container micro-hub-page">
    <section class="micro-hero">
      <div>
        <p class="micro-hero__eyebrow">Micro Frontend Workspace</p>
        <h1 class="micro-hero__title">按服务拆分的前端主应用</h1>
        <p class="micro-hero__desc">
          当前将单体前端重构为主壳应用 + 服务注册中心，先按 auth、demand、item、job、system
          五个服务建立独立边界，后续可继续拆成独立构建与独立部署子应用。
        </p>
      </div>
      <div class="micro-hero__meta">
        <div class="micro-stat">
          <span class="micro-stat__label">服务数</span>
          <strong class="micro-stat__value">{{ microApps.length }}</strong>
        </div>
        <div class="micro-stat">
          <span class="micro-stat__label">已接入</span>
          <strong class="micro-stat__value">{{ integratedCount }}</strong>
        </div>
      </div>
    </section>

    <section class="service-grid">
      <article
        v-for="app in microApps"
        :key="app.id"
        class="service-card"
        :style="{ '--service-color': app.color }"
      >
        <div class="service-card__header">
          <div>
            <p class="service-card__code">{{ app.shortName }}</p>
            <h2 class="service-card__title">{{ app.name }}</h2>
          </div>
          <span class="service-card__status" :class="`is-${app.status}`">
            {{ app.status === 'integrated' ? '已接入' : '待扩展' }}
          </span>
        </div>
        <p class="service-card__desc">{{ app.description }}</p>
        <p class="service-card__prefix">访问前缀：`{{ app.routePrefix }}`</p>
        <div class="service-card__actions">
          <el-button type="primary" size="mini" @click="$router.push(app.route)">进入服务</el-button>
          <el-button plain size="mini" @click="openFirstLink(app)">快速入口</el-button>
        </div>
      </article>
    </section>
  </div>
</template>

<script>
import { microApps } from '@/micro/registry'

export default {
  name: 'ServiceHub',
  data() {
    return {
      microApps
    }
  },
  computed: {
    integratedCount() {
      return this.microApps.filter(item => item.status === 'integrated').length
    }
  },
  methods: {
    openFirstLink(app) {
      const firstLink = app.links && app.links.length ? app.links[0] : null
      this.$router.push(firstLink ? firstLink.to : app.route)
    }
  }
}
</script>

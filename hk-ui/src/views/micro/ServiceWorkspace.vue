<template>
  <div class="app-container service-workspace" v-if="app">
    <section class="service-banner" :style="{ '--service-color': app.color }">
      <div>
        <p class="service-banner__code">{{ app.shortName }}</p>
        <h1 class="service-banner__title">{{ app.name }}</h1>
        <p class="service-banner__desc">{{ app.description }}</p>
      </div>
      <div class="service-banner__tag">
        {{ app.status === 'integrated' ? '当前已纳入主壳应用' : '当前为预留骨架服务' }}
      </div>
    </section>

    <section class="workspace-panel">
      <div class="workspace-panel__header">
        <h2>服务入口</h2>
        <span>前缀：`{{ app.routePrefix }}`</span>
      </div>
      <div class="workspace-links">
        <el-button
          v-for="link in app.links"
          :key="link.to"
          size="mini"
          plain
          @click="$router.push(link.to)"
        >
          {{ link.label }}
        </el-button>
      </div>
    </section>

    <section class="workspace-panel">
      <div class="workspace-panel__header">
        <h2>拆分建议</h2>
        <span>微前端第一阶段</span>
      </div>
      <ul class="workspace-list">
        <li>服务路由独立注册，避免继续把新页面堆进单体 `views/` 根目录。</li>
        <li>服务访问前缀和网关转发前缀统一，便于后续独立部署。</li>
        <li>共享布局、权限、请求层仍由主壳维护，降低第一阶段重构风险。</li>
      </ul>
    </section>
  </div>
</template>

<script>
import { getMicroAppById } from '@/micro/registry'

export default {
  name: 'ServiceWorkspace',
  computed: {
    app() {
      return getMicroAppById(this.$route.meta.serviceId)
    }
  }
}
</script>

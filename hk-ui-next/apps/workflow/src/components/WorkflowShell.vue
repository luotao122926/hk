<script setup lang="ts">
import {RouterLink, RouterView} from 'vue-router'

const navigation = [
  {to: '/tasks', label: '任务中心'},
  {to: '/applications', label: '我的申请'},
  {to: '/notifications', label: '通知'},
  {to: '/business-types', label: '流程定义'},
  {to: '/forms', label: '表单设计'},
  {to: '/processes', label: '流程设计'},
  {to: '/outbox', label: '事件投递'}
]
</script>

<template>
  <div class="workflow-app">
    <header class="workflow-topbar">
      <a class="workflow-brand" href="/hk">HK <strong>Workflow</strong></a>
      <nav aria-label="工作流导航">
        <RouterLink v-for="item in navigation" :key="item.to" :to="item.to">{{ item.label }}</RouterLink>
      </nav>
    </header>
    <main class="workflow-main"><RouterView/></main>
  </div>
</template>

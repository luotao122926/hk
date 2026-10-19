<script lang="ts" setup>
import {type HistoryTab, HistoryTabs} from '@hk/ui'
import {useRoute, useRouter} from 'vue-router'
import {computed, onMounted, watch} from 'vue'
import {getSystemHistoryTabId, useSystemHistoryTabs} from '../composables/useSystemHistoryTabs'

const emit = defineEmits<{ invalidate: [tabIds: string[]] }>()
const route = useRoute();
const router = useRouter();
const history = useSystemHistoryTabs()
const activeId = computed(() => getSystemHistoryTabId(route))

function isBrowserReload() {
  const entry = performance.getEntriesByType('navigation')[0] as PerformanceNavigationTiming | undefined
  return entry?.type === 'reload'
}

onMounted(() => {
  if (isBrowserReload() && route.path !== '/') {
    history.clearTabs()
    void router.replace('/')
    return
  }
  history.rememberRoute(route)
})
watch(() => route.fullPath, () => history.rememberRoute(route))

function toTab(tab: { id: string; title: string; fullPath: string }): HistoryTab {
  return {id: tab.id, title: tab.title, path: tab.fullPath}
}

async function select(tab: HistoryTab) {
  if (tab.path && tab.path !== route.fullPath) {
    await router.push(tab.path)
  }
}

async function close(tab: HistoryTab) {
  const current = [...history.tabs.value];
  const index = current.findIndex(item => item.id === tab.id);
  const active = activeId.value === tab.id
  history.removeTab(tab.id)
  if (active) {
    const replacement = current[index + 1] || current[index - 1];
    await router.push(replacement?.fullPath || '/')
  }
  emit('invalidate', [tab.id])
}

async function action(name: 'refresh' | 'close-current' | 'close-others' | 'close-all', tab?: HistoryTab) {
  if (name === 'refresh' && tab) {
    emit('invalidate', [tab.id]);
    return
  }
  if (name === 'close-current' && tab) {
    await close(tab);
    return
  }
  if (name === 'close-others' && tab) {
    const removed = history.tabs.value.filter(item => item.id !== tab.id).map(item => item.id);
    history.retainTab(tab.id);
    if (removed.length) {
      emit('invalidate', removed);
    }
    return
  }
  const removed = history.tabs.value.map(item => item.id);
  history.clearTabs();
  await router.push('/');
  if (removed.length) {
    emit('invalidate', removed)
  }
}
</script>
<template>
  <HistoryTabs :active-id="activeId" :tabs="history.tabs.value.map(toTab)" @action="action" @close="close"
               @home="router.push('/')" @select="select"/>
</template>

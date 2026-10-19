<script lang="ts" setup>
import {computed} from 'vue'

const props = withDefaults(defineProps<{
  value?: string | number
  fallback?: string
}>(), {
  fallback: '\u2022'
})

const iconMap: Record<string, string> = {
  system: '\u2699',
  hk: 'HK',
  user: '\u263A',
  users: '\u263A',
  role: '\u26E8',
  roles: '\u26E8',
  dept: '\u25B3',
  depts: '\u25B3',
  post: '\u25A3',
  posts: '\u25A3',
  menu: '\u2630',
  menus: '\u2630',
  page: '\u25A4',
  pages: '\u25A4',
  button: '\u25CF',
  btn: '\u25CF',
  column: '\u25A5',
  columns: '\u25A5',
  config: '\u2699',
  configs: '\u2699',
  dict: '\u2637',
  dicts: '\u2637',
  notice: '\u2709',
  notices: '\u2709',
  log: '\u25CE',
  logs: '\u25CE',
  operlog: '\u25CE',
  logininfor: '\u21AA',
  platform: '\u25C6',
  business: '\u25C7'
}

const displayIcon = computed(() => {
  const key = String(props.value || '').trim().toLowerCase()
  if (!key || key === '#' || key === '-') {
    return props.fallback
  }
  return iconMap[key] || key.slice(0, 2).toUpperCase()
})
</script>

<template>
  <span aria-hidden="true" class="system-icon">{{ displayIcon }}</span>
</template>

<style scoped>
.system-icon {
  width: 1.8em;
  height: 1.8em;
  display: inline-grid;
  place-items: center;
  border-radius: 0.7em;
  background: rgba(255, 255, 255, 0.08);
  color: currentColor;
  font-size: 0.82em;
  font-weight: 900;
  line-height: 1;
}
</style>


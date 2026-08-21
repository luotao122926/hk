<script lang="ts" setup>
import type {BinaryFlag} from '@hk/core'

const model = defineModel<BinaryFlag>({required: true})
withDefaults(defineProps<{ enabledText?: string; disabledText?: string }>(), {
  enabledText: '是',
  disabledText: '否'
})

function toggle() {
  model.value = model.value === '1' ? '0' : '1'
}
</script>

<template>
  <span class="item-switch-row">
    <button :aria-checked="model === '1'" class="item-switch" role="switch" type="button" @click="toggle">
      <span class="item-switch__thumb"></span>
    </button>
    <strong>{{ model === '1' ? enabledText : disabledText }}</strong>
  </span>
</template>

<style scoped>
.item-switch-row {
  min-height: 42px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.item-switch-row strong {
  color: #475569;
  font-size: 13px;
}

.item-switch {
  position: relative;
  width: 44px;
  height: 24px;
  border: 0;
  border-radius: 999px;
  padding: 2px;
  background: #cbd5e1;
  cursor: pointer;
  transition: background .18s ease;
}

.item-switch[aria-checked="true"] {
  background: #0284c7;
}

.item-switch__thumb {
  display: block;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 1px 3px rgba(15, 23, 42, .25);
  transition: transform .18s ease;
}

.item-switch[aria-checked="true"] .item-switch__thumb {
  transform: translateX(20px);
}
</style>

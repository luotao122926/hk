<script lang="ts" setup>
import {computed} from 'vue'

type SwitchValue = string | number | boolean | null | undefined

const props = withDefaults(
    defineProps<{
      modelValue: SwitchValue
      activeValue: string | number | boolean
      inactiveValue: string | number | boolean
      activeLabel?: string
      inactiveLabel?: string
      disabled?: boolean
      ariaLabel?: string
    }>(),
    {
      activeLabel: '是',
      inactiveLabel: '否',
      disabled: false,
      ariaLabel: '是否开启'
    }
)

const emit = defineEmits<{
  'update:modelValue': [value: string | number | boolean]
  change: [value: string | number | boolean]
}>()

const active = computed(() => String(props.modelValue) === String(props.activeValue))
const currentLabel = computed(() => active.value ? props.activeLabel : props.inactiveLabel)

function toggle() {
  if (props.disabled) {
    return
  }
  const value = active.value ? props.inactiveValue : props.activeValue
  emit('update:modelValue', value)
  emit('change', value)
}
</script>

<template>
  <button
      :aria-checked="active"
      :aria-label="`${ariaLabel}，当前${currentLabel}`"
      :class="{'is-active': active}"
      :disabled="disabled"
      class="system-boolean-switch"
      role="switch"
      type="button"
      @click="toggle"
  >
    <span class="system-boolean-switch__label">{{ currentLabel }}</span>
    <span aria-hidden="true" class="system-boolean-switch__thumb"></span>
  </button>
</template>

<style scoped>
.system-boolean-switch.system-boolean-switch {
  position: relative;
  box-sizing: border-box;
  width: 86px !important;
  min-width: 86px !important;
  height: 36px !important;
  min-height: 36px !important;
  padding: 0 !important;
  overflow: hidden;
  border: 1px solid #c7d8e5;
  border-radius: 18px !important;
  background: #e9f0f5;
  box-shadow: inset 0 1px 2px rgba(40, 72, 96, .08);
  color: #60778a;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px !important;
  font-weight: 600;
  letter-spacing: 0;
  transition: background-color .18s ease, border-color .18s ease, box-shadow .18s ease;
}

.system-boolean-switch.system-boolean-switch:hover:not(:disabled) {
  border-color: #8ebfd4;
  background: #e2edf3;
}

.system-boolean-switch.system-boolean-switch.is-active {
  border-color: #0099cc;
  background: #0099cc;
  box-shadow: 0 4px 10px rgba(0, 153, 204, .18);
  color: #fff;
}

.system-boolean-switch.system-boolean-switch.is-active:hover:not(:disabled) {
  border-color: #078bb7;
  background: #078fbd;
}

.system-boolean-switch.system-boolean-switch:focus-visible {
  outline: 2px solid #2563eb !important;
  outline-offset: 2px !important;
}

.system-boolean-switch.system-boolean-switch:disabled {
  opacity: .55;
  cursor: not-allowed;
}

.system-boolean-switch__label {
  position: absolute;
  top: 50%;
  right: 10px;
  max-width: 44px;
  overflow: hidden;
  line-height: 18px;
  text-overflow: ellipsis;
  transform: translateY(-50%);
  white-space: nowrap;
}

.is-active .system-boolean-switch__label {
  right: auto;
  left: 10px;
}

.system-boolean-switch__thumb {
  position: absolute;
  top: 3px;
  left: 3px;
  width: 28px;
  height: 28px;
  border: 1px solid rgba(92, 122, 145, .14);
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 2px 6px rgba(35, 66, 90, .2);
  transition: transform .18s ease;
}

.is-active .system-boolean-switch__thumb {
  transform: translateX(50px);
}

@media (prefers-reduced-motion: reduce) {
  .system-boolean-switch.system-boolean-switch,
  .system-boolean-switch__thumb {
    transition: none;
  }
}
</style>

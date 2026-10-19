<script lang="ts" setup>
import {computed} from 'vue'

const props = defineProps<{
  modelValue: string
  scheduleType: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const numericValue = computed({
  get: () => props.modelValue ? Number(props.modelValue) : null,
  set: (value: number | null) => emit('update:modelValue', value == null ? '' : String(value))
})
</script>

<template>
  <input
      v-if="scheduleType === 'CRON'"
      :value="modelValue"
      autocomplete="off"
      placeholder="例如：0 * * * * ?"
      type="text"
      @input="emit('update:modelValue', ($event.target as HTMLInputElement).value)"
  />
  <div v-else-if="scheduleType === 'FIX_RATE'" class="job-schedule-config__number">
    <input v-model="numericValue" min="1" placeholder="请输入执行间隔" step="1" type="number"/>
    <span>秒</span>
  </div>
  <input v-else disabled type="text" value="无需配置"/>
</template>

<style scoped>
.job-schedule-config__number {
  position: relative;
}

.job-schedule-config__number input {
  padding-right: 42px;
}

.job-schedule-config__number span {
  position: absolute;
  top: 50%;
  right: 13px;
  color: #64748b;
  font-size: 13px;
  font-weight: 600;
  pointer-events: none;
  transform: translateY(-50%);
}
</style>

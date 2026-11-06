<script lang="ts" setup>
import SystemDatePicker from './SystemDatePicker.vue'

type DateInputType = 'date' | 'datetime-local'

withDefaults(
    defineProps<{
      label?: string
      type?: DateInputType
    }>(),
    {
      label: '时间范围',
      type: 'date'
    }
)

const start = defineModel<string>('start', {required: true})
const end = defineModel<string>('end', {required: true})
</script>

<template>
  <label class="system-date-range-field">
    <span class="system-date-range-field__label">{{ label }}</span>
    <span class="system-date-range-field__control">
      <SystemDatePicker v-model="start" :type="type" placeholder="开始日期"/>
      <span class="system-date-range-field__separator">至</span>
      <SystemDatePicker v-model="end" :type="type" placeholder="结束日期"/>
    </span>
  </label>
</template>

<style scoped>
.system-date-range-field {
  display: grid;
  gap: 6px;
  min-width: 0;
}

.system-date-range-field__label {
  color: #3f5c74;
  font-size: 13px;
  font-weight: 700;
}

.system-date-range-field__control {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.system-date-range-field__control .system-date-picker {
  flex: 1 1 0;
  min-width: 0;
}

.system-date-range-field__separator {
  flex: 0 0 auto;
  color: #7b95a9;
  font-size: 13px;
  font-weight: 600;
}

@media (max-width: 560px) {
  .system-date-range-field__control {
    align-items: stretch;
    flex-direction: column;
  }

  .system-date-range-field__separator {
    padding-left: 10px;
  }
}
</style>

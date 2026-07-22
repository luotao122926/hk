<script lang="ts" setup>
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
      <input v-model="start" :class="{ 'has-value': start }" :type="type" aria-label="开始时间"/>
      <span class="system-date-range-field__separator">至</span>
      <input v-model="end" :class="{ 'has-value': end }" :type="type" aria-label="结束时间"/>
    </span>
  </label>
</template>

<style scoped>
.system-date-range-field {
  display: grid;
  gap: 6px;
}

.system-date-range-field__label {
  color: #334155;
  font-size: 12px;
  font-weight: 700;
}

.system-date-range-field__control {
  min-height: var(--system-control-height);
  display: flex;
  align-items: center;
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: var(--system-control-radius);
  background: #fff;
}

.system-date-range-field__control:focus-within {
  border-color: #2563eb;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.12);
}

.system-date-range-field__control input {
  min-width: 0;
  flex: 1 1 0;
  border: 0 !important;
  outline: 0;
  background: transparent;
  color: #64748b;
  font-family: inherit;
  font-size: var(--system-control-font-size);
}

.system-date-range-field__control input.has-value {
  color: #0f172a;
}

.system-date-range-field__separator {
  flex: 0 0 auto;
  color: #64748b;
  font-size: var(--system-control-font-size);
}

@media (max-width: 560px) {
  .system-date-range-field__control {
    align-items: stretch;
    flex-direction: column;
    padding: 6px;
  }

  .system-date-range-field__separator {
    padding-left: 10px;
  }
}
</style>

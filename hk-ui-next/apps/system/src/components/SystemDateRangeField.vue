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
  color: #3f5c74;
  font-size: 13px;
  font-weight: 700;
}

.system-date-range-field__control {
  min-height: 42px;
  display: flex;
  align-items: center;
  overflow: hidden;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  box-sizing: border-box;
}

.system-date-range-field__control:focus-within {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.system-date-range-field__control input {
  min-width: 0;
  flex: 1 1 0;
  border: 0 !important;
  outline: 0;
  background: transparent;
  color: #16324a;
  font-family: inherit;
  font-size: 14px;
  font-weight: 500;
}

.system-date-range-field__control input.has-value {
  color: #16324a;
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
    padding: 6px;
  }

  .system-date-range-field__separator {
    padding-left: 10px;
  }
}
</style>

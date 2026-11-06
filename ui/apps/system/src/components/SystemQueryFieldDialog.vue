<script lang="ts" setup>
import {computed, ref, watch} from 'vue'
import SystemDialog from './SystemDialog.vue'
import type {SystemQueryFieldDefinition} from '../types/systemDynamicQuery'

const props = defineProps<{
  open: boolean
  fields: SystemQueryFieldDefinition[]
  selectedCodes: string[]
}>()

const emit = defineEmits<{
  close: []
  confirm: [codes: string[]]
}>()

const keyword = ref('')
const draftCodes = ref<string[]>([])

const visibleFields = computed(() => {
  const value = keyword.value.trim().toLowerCase()
  if (!value) {
    return props.fields
  }
  return props.fields.filter(field =>
      field.label.toLowerCase().includes(value) || field.code.toLowerCase().includes(value)
  )
})

watch(() => props.open, (open) => {
  if (!open) {
    return
  }
  keyword.value = ''
  draftCodes.value = [...props.selectedCodes]
}, {immediate: true})

function toggle(code: string) {
  draftCodes.value = draftCodes.value.includes(code)
      ? draftCodes.value.filter(item => item !== code)
      : [...draftCodes.value, code]
}
</script>

<template>
  <SystemDialog
      :open="open"
      confirm-text="确定"
      title="查询字段设置"
      width="min(620px, 100%)"
      @close="emit('close')"
      @submit="emit('confirm', draftCodes)"
  >
    <div class="query-field-dialog">
      <label class="query-field-dialog__search">
        <span>查找字段</span>
        <input v-model="keyword" placeholder="输入字段名称或编码" type="search"/>
      </label>
      <div v-if="visibleFields.length" class="query-field-dialog__list">
        <button
            v-for="field in visibleFields"
            :key="field.code"
            :aria-pressed="draftCodes.includes(field.code)"
            class="query-field-dialog__item"
            type="button"
            @click="toggle(field.code)"
        >
          <span aria-hidden="true" class="query-field-dialog__check">{{
              draftCodes.includes(field.code) ? '✓' : ''
            }}</span>
          <span>
            <strong>{{ field.label }}</strong>
            <small>{{ field.code }}</small>
          </span>
        </button>
      </div>
      <p v-else class="query-field-dialog__empty">当前页面没有可配置的查询字段</p>
    </div>
  </SystemDialog>
</template>

<style scoped>
.query-field-dialog {
  display: grid;
  gap: 14px;
}

.query-field-dialog__search {
  display: grid;
  gap: 7px;
  color: #334155;
  font-size: 12px;
  font-weight: 700;
}

.query-field-dialog__search input {
  min-height: 42px;
  padding: 0 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  outline: none;
  color: #16324a;
  font: inherit;
  font-weight: 600;
}

.query-field-dialog__search input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.query-field-dialog__list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  max-height: 340px;
  overflow-y: auto;
}

.query-field-dialog__item {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 52px;
  padding: 9px 11px;
  border: 1px solid #d8e5ee;
  border-radius: 10px;
  background: #fbfdff;
  color: #334155;
  text-align: left;
  cursor: pointer;
}

.query-field-dialog__item[aria-pressed='true'] {
  border-color: #38a9cf;
  background: #eef8fc;
}

.query-field-dialog__check {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 20px;
  width: 20px;
  height: 20px;
  padding: 0;
  border: 1.5px solid #9eb7c9;
  border-radius: 5px;
  color: #fff;
  font-family: Arial, sans-serif;
  font-size: 14px;
  font-weight: 800;
  line-height: 1;
  text-align: center;
  box-sizing: border-box;
}

.query-field-dialog__item[aria-pressed='true'] .query-field-dialog__check {
  border-color: #0099cc;
  background: #0099cc;
}

.query-field-dialog__item strong, .query-field-dialog__item small {
  display: block;
}

.query-field-dialog__item small {
  margin-top: 3px;
  color: #7890a2;
  font-size: 11px;
}

.query-field-dialog__empty {
  margin: 0;
  padding: 28px 0;
  color: #64748b;
  text-align: center;
}

@media (max-width: 640px) {
  .query-field-dialog__list {
    grid-template-columns: 1fr;
  }
}
</style>

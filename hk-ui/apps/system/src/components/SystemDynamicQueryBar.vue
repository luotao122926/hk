<script lang="ts" setup>
import {DataType} from '@hk/core'
import {ref} from 'vue'
import SystemButton from './SystemButton.vue'
import SystemMoreActions from './SystemMoreActions.vue'
import SystemQueryFieldDialog from './SystemQueryFieldDialog.vue'
import SystemDatePicker from './SystemDatePicker.vue'
import SystemPagedSelectField from './SystemPagedSelectField.vue'
import {useSystemDynamicQuery} from '../composables/useSystemDynamicQuery'

const props = withDefaults(defineProps<{
  query: Record<string, unknown>
  enumServicePrefix: string
  loading?: boolean
  formValues?: Record<string, unknown>
  contextValues?: Record<string, unknown>
}>(), {loading: false})

const emit = defineEmits<{
  search: [body: Record<string, unknown>]
  reset: []
}>()

defineSlots<{
  actions(): unknown
  moreActions(): unknown
}>()

const dialogOpen = ref(false)
const valueScopes = {
  get form() {
    return props.formValues
  },
  get context() {
    return props.contextValues
  }
}
const dynamicQuery = useSystemDynamicQuery(props.query, props.enumServicePrefix, valueScopes)

function search() {
  emit('search', dynamicQuery.prepareSearch() as Record<string, unknown>)
}

function confirmFields(codes: string[]) {
  dynamicQuery.setSelectedCodes(codes)
  dialogOpen.value = false
}

function setValue(code: string, value: unknown) {
  if (/^(createTime|updateTime)(Start|End)$/.test(code)
      && typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
    value = `${value} ${code.endsWith('Start') ? '00:00:00' : '23:59:59'}`
  }
  props.query[code] = value
}

function setInputValue(code: string, event: Event) {
  setValue(code, (event.target as HTMLInputElement).value)
}

function intervalKey(code: string, boundary: 'start' | 'end') {
  return `${code}${boundary === 'start' ? 'Start' : 'End'}`
}

function reset() {
  dynamicQuery.clearAvailableValues()
  emit('reset')
}
</script>

<template>
  <div class="system-dynamic-query-bar">
    <div class="system-dynamic-query-bar__fields">
      <label v-for="field in dynamicQuery.selectedFields.value" :key="field.code"
             :class="{'is-date-range': field.type === 'date-range'}"
             class="system-dynamic-query-bar__field">
        <span class="system-dynamic-query-bar__label">{{ field.label }}</span>
        <SystemPagedSelectField
            v-if="field.dataType === DataType.BOOLEAN || field.type === 'select'"
            :clearable="true"
            :disabled="field.optionsLoading"
            :has-more="field.optionsHasMore"
            :loading-more="field.optionsLoadingMore"
            :model-value="query[field.code] as string | number | null"
            :options="field.options || []"
            :searchable="field.dataType === DataType.API"
            :placeholder="field.optionsLoading ? '枚举加载中...' : field.placeholder || `请选择${field.label}`"
            @update:model-value="setValue(field.code, $event)"
            @load-more="dynamicQuery.loadMoreOptions(field)"
        />
        <SystemDatePicker
            v-else-if="field.type === 'date' || field.type === 'datetime-local'"
            :model-value="String(query[field.code] ?? '')"
            :placeholder="field.placeholder || `请选择${field.label}`"
            :type="field.type"
            @update:model-value="setValue(field.code, $event)"
        />
        <span v-else-if="field.type === 'date-range'" class="system-dynamic-query-bar__date-range">
          <SystemDatePicker
              :model-value="String(query[intervalKey(field.code, 'start')] ?? '')"
              placeholder="开始日期"
              type="date"
              @update:model-value="setValue(intervalKey(field.code, 'start'), $event)"
          />
          <span class="system-dynamic-query-bar__date-separator">至</span>
          <SystemDatePicker
              :model-value="String(query[intervalKey(field.code, 'end')] ?? '')"
              placeholder="结束日期"
              type="date"
              @update:model-value="setValue(intervalKey(field.code, 'end'), $event)"
          />
        </span>
        <input
            v-else
            :placeholder="field.placeholder || `请输入${field.label}`"
            :step="field.type === 'number' ? 'any' : undefined"
            :type="field.type || 'text'"
            :value="String(query[field.code] ?? '')"
            @input="setInputValue(field.code, $event)"
            @keyup.enter="search"
        />
      </label>
    </div>
    <div class="system-dynamic-query-bar__actions">
      <SystemButton :disabled="loading" class="system-dynamic-query-bar__search" data-button-name="查询" variant="query"
                    @click="search">
        {{ loading ? '查询中...' : '查询' }}
      </SystemButton>
      <slot name="actions"/>
      <SystemMoreActions>
        <SystemButton
            data-button-access-ignore="true"
            variant="ghost"
            @click="dialogOpen = true"
        >
          查询字段设置
        </SystemButton>
        <SystemButton data-button-name="重置" variant="ghost" @click="reset">重置</SystemButton>
        <slot name="moreActions"/>
      </SystemMoreActions>
    </div>
  </div>

  <SystemQueryFieldDialog
      :fields="dynamicQuery.availableFields.value"
      :open="dialogOpen"
      :selected-codes="dynamicQuery.selectedCodes.value"
      @close="dialogOpen = false"
      @confirm="confirmFields"
  />
</template>

<style scoped>
.system-dynamic-query-bar {
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.system-dynamic-query-bar__fields {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 14px;
  column-gap: 16px;
  flex: 1 1 0;
  min-width: 0;
}

.system-dynamic-query-bar__field {
  display: grid;
  gap: 6px;
  min-width: 0;
  position: relative;
}

.system-dynamic-query-bar__field.is-date-range {
  grid-column: span 2;
}

.system-dynamic-query-bar__label {
  color: #334155;
  font-size: 12px;
  font-weight: 700;
}

.system-dynamic-query-bar__field > input {
  width: 100%;
  min-width: 0;
  min-height: 42px;
  padding: 0 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  color: #16324a;
  outline: none;
  font: inherit;
  font-size: 13px;
  font-weight: 600;
  box-sizing: border-box;
  position: relative;
  z-index: 1;
}

.system-dynamic-query-bar__field > input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.system-dynamic-query-bar__date-range {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.system-dynamic-query-bar__date-range :deep(.system-date-picker) {
  flex: 1 1 0;
  min-width: 0;
}

.system-dynamic-query-bar__date-separator {
  flex: 0 0 auto;
  color: #7b95a9;
  font-size: 13px;
  font-weight: 600;
}

.system-dynamic-query-bar__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 6px;
  flex: 0 0 auto;
  min-width: max-content;
  margin-left: auto;
}

.system-dynamic-query-bar__search {
  flex: 0 0 auto;
}

@media (max-width: 1440px) {
  .system-dynamic-query-bar__fields {
    grid-template-columns: repeat(6, minmax(0, 1fr));
  }
}

@media (max-width: 1280px) {
  .system-dynamic-query-bar__fields {
    grid-template-columns: repeat(5, minmax(0, 1fr));
  }
}

@media (max-width: 1180px) {
  .system-dynamic-query-bar__fields {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 940px) {
  .system-dynamic-query-bar__fields {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .system-dynamic-query-bar__fields {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    flex-basis: 100%;
  }

  .system-dynamic-query-bar__actions {
    width: 100%;
  }
}

@media (max-width: 460px) {
  .system-dynamic-query-bar__fields {
    grid-template-columns: minmax(0, 1fr);
  }

  .system-dynamic-query-bar__field.is-date-range {
    grid-column: span 1;
  }
}
</style>

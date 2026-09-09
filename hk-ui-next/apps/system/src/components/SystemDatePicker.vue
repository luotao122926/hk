<script lang="ts" setup>
import {computed, nextTick, onBeforeUnmount, onMounted, ref, watch} from 'vue'

const props = withDefaults(defineProps<{
  modelValue?: string | null
  type?: 'date' | 'datetime-local'
  placeholder?: string
  disabled?: boolean
  clearable?: boolean
}>(), {
  modelValue: null,
  type: 'date',
  placeholder: '请选择日期',
  disabled: false,
  clearable: true
})

const emit = defineEmits<{
  'update:modelValue': [value: string | null]
  change: [value: string | null]
}>()

const rootRef = ref<HTMLElement | null>(null)
const triggerRef = ref<HTMLInputElement | null>(null)
const panelRef = ref<HTMLDivElement | null>(null)
const open = ref(false)
const panelStyle = ref<Record<string, string>>({})

const weekLabels = ['日', '一', '二', '三', '四', '五', '六']

const viewYear = ref(0)
const viewMonth = ref(0)
const pickYear = ref(0)
const pickMonth = ref(0)
const pickDay = ref(0)
const hourText = ref('00')
const minuteText = ref('00')

function pad(value: number | string) {
  return String(value).padStart(2, '0')
}

function parseModel(value?: string | null) {
  const text = String(value || '')
  const match = text.match(/^(\d{4})-(\d{2})-(\d{2})(?:[T ](\d{2}):(\d{2}))?/)
  if (!match) {
    return null
  }
  return {
    year: Number(match[1]),
    month: Number(match[2]) - 1,
    day: Number(match[3]),
    hour: match[4] ?? '00',
    minute: match[5] ?? '00'
  }
}

const displayText = computed(() => {
  const parsed = parseModel(props.modelValue)
  if (!parsed) {
    return ''
  }
  const datePart = `${pad(parsed.year)}-${pad(parsed.month + 1)}-${pad(parsed.day)}`
  if (props.type === 'datetime-local') {
    return `${datePart} ${parsed.hour}:${parsed.minute}`
  }
  return datePart
})

const calendarCells = computed(() => {
  const year = viewYear.value
  const month = viewMonth.value
  const firstDay = new Date(year, month, 1).getDay()
  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const cells: Array<{ year: number; month: number; day: number; inMonth: boolean }> = []
  for (let i = 0; i < firstDay; i++) {
    const date = new Date(year, month, -firstDay + i)
    cells.push({year: date.getFullYear(), month: date.getMonth(), day: date.getDate(), inMonth: false})
  }
  for (let day = 1; day <= daysInMonth; day++) {
    cells.push({year, month, day, inMonth: true})
  }
  while (cells.length % 7 !== 0) {
    const last = cells[cells.length - 1]
    const date = new Date(last.year, last.month + 1, last.day + 1)
    cells.push({year: date.getFullYear(), month: date.getMonth(), day: date.getDate(), inMonth: false})
  }
  return cells
})

function normalizeView() {
  const parsed = parseModel(props.modelValue)
  const now = new Date()
  viewYear.value = parsed?.year ?? now.getFullYear()
  viewMonth.value = parsed ? parsed.month : now.getMonth()
  pickYear.value = parsed?.year ?? 0
  pickMonth.value = parsed ? parsed.month + 1 : 0
  pickDay.value = parsed?.day ?? 0
  hourText.value = parsed?.hour ?? '00'
  minuteText.value = parsed?.minute ?? '00'
}

watch(() => props.modelValue, normalizeView, {immediate: true})

function isSelected(year: number, month: number, day: number) {
  return pickYear.value === year && pickMonth.value === month + 1 && pickDay.value === day
}

function isToday(year: number, month: number, day: number) {
  const now = new Date()
  return now.getFullYear() === year && now.getMonth() === month && now.getDate() === day
}

function prevMonth() {
  const date = new Date(viewYear.value, viewMonth.value - 1, 1)
  viewYear.value = date.getFullYear()
  viewMonth.value = date.getMonth()
}

function nextMonth() {
  const date = new Date(viewYear.value, viewMonth.value + 1, 1)
  viewYear.value = date.getFullYear()
  viewMonth.value = date.getMonth()
}

function clampTime() {
  const hour = Math.min(23, Math.max(0, Number(hourText.value) || 0))
  const minute = Math.min(59, Math.max(0, Number(minuteText.value) || 0))
  hourText.value = pad(hour)
  minuteText.value = pad(minute)
}

function commit() {
  if (pickYear.value === 0) {
    return
  }
  const value = `${pad(pickYear.value)}-${pad(pickMonth.value)}-${pad(pickDay.value)}`
  const result = props.type === 'datetime-local' ? `${value}T${hourText.value}:${minuteText.value}` : value
  emit('update:modelValue', result)
  emit('change', result)
}

function selectDay(cell: { year: number; month: number; day: number }) {
  pickYear.value = cell.year
  pickMonth.value = cell.month + 1
  pickDay.value = cell.day
  viewYear.value = cell.year
  viewMonth.value = cell.month
  if (props.type === 'date') {
    commit()
    close()
  }
}

function selectToday() {
  const now = new Date()
  pickYear.value = now.getFullYear()
  pickMonth.value = now.getMonth() + 1
  pickDay.value = now.getDate()
  viewYear.value = now.getFullYear()
  viewMonth.value = now.getMonth()
  hourText.value = pad(now.getHours())
  minuteText.value = pad(now.getMinutes())
  if (props.type === 'date') {
    commit()
    close()
  }
}

function confirmDateTime() {
  clampTime()
  commit()
  close()
}

function clearValue() {
  emit('update:modelValue', null)
  emit('change', null)
  close()
}

function onHourInput(event: Event) {
  const input = event.target as HTMLInputElement
  hourText.value = input.value.replace(/\D/g, '').slice(0, 2)
}

function onMinuteInput(event: Event) {
  const input = event.target as HTMLInputElement
  minuteText.value = input.value.replace(/\D/g, '').slice(0, 2)
}

async function adjustPosition() {
  await nextTick()
  const trigger = triggerRef.value
  const panel = panelRef.value
  if (!trigger || !panel) {
    return
  }
  const rect = trigger.getBoundingClientRect()
  const panelHeight = panel.clientHeight || 340
  const margin = 6
  const style: Record<string, string> = {
    position: 'fixed',
    left: `${rect.left}px`,
    width: `${rect.width}px`,
    minWidth: '280px',
    zIndex: '300'
  }
  if (rect.bottom + panelHeight + margin <= window.innerHeight) {
    style.top = `${rect.bottom + margin}px`
  } else {
    style.bottom = `${window.innerHeight - rect.top + margin}px`
  }
  panelStyle.value = style
}

function toggleOpen() {
  if (props.disabled) {
    return
  }
  open.value = !open.value
  if (open.value) {
    void adjustPosition()
  }
}

function close() {
  open.value = false
}

function handleDocumentClick(event: MouseEvent) {
  const root = rootRef.value
  const panel = panelRef.value
  if (root && panel && !root.contains(event.target as Node) && !panel.contains(event.target as Node)) {
    close()
  }
}

function handleViewportChange() {
  if (open.value) {
    void adjustPosition()
  }
}

function handleTriggerKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && open.value) {
    close()
    triggerRef.value?.focus()
  }
}

function handlePanelKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    close()
    triggerRef.value?.focus()
  }
}

onMounted(() => {
  document.addEventListener('click', handleDocumentClick)
  window.addEventListener('resize', handleViewportChange)
  window.addEventListener('scroll', handleViewportChange, true)
})
onBeforeUnmount(() => {
  document.removeEventListener('click', handleDocumentClick)
  window.removeEventListener('resize', handleViewportChange)
  window.removeEventListener('scroll', handleViewportChange, true)
})
</script>

<template>
  <span ref="rootRef" :class="{ 'is-open': open, 'is-disabled': disabled }" class="system-date-picker">
    <input
        ref="triggerRef"
        :aria-expanded="open"
        :disabled="disabled"
        :placeholder="placeholder"
        :value="displayText"
        class="system-date-picker__trigger"
        readonly
        role="combobox"
        @click="toggleOpen"
        @keydown="handleTriggerKeydown"
    />
    <span aria-hidden="true" class="system-date-picker__icon">
      <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
           viewBox="0 0 24 24" width="16"><rect height="18" rx="2" width="18" x="3" y="4"/><path
          d="M16 2v4M8 2v4M3 10h18"/></svg>
    </span>
    <span v-if="clearable && displayText" aria-label="清除" class="system-date-picker__clear" role="button"
          @click.stop="clearValue">×</span>

    <Teleport to="body">
      <div v-if="open" ref="panelRef" :style="panelStyle" aria-label="选择日期" class="system-date-picker__panel"
           role="dialog" @keydown="handlePanelKeydown">
        <div class="system-date-picker__header">
          <button aria-label="上个月" class="system-date-picker__nav" type="button" @click="prevMonth">
            <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                 stroke-width="2.2"
                 viewBox="0 0 24 24" width="16"><path d="m15 18-6-6 6-6"/></svg>
          </button>
          <span class="system-date-picker__title">{{ viewYear }} 年 {{ viewMonth + 1 }} 月</span>
          <button aria-label="下个月" class="system-date-picker__nav" type="button" @click="nextMonth">
            <svg fill="none" height="16" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round"
                 stroke-width="2.2"
                 viewBox="0 0 24 24" width="16"><path d="m9 18 6-6-6-6"/></svg>
          </button>
        </div>

        <div class="system-date-picker__week">
          <span v-for="label in weekLabels" :key="label" class="system-date-picker__week-label">{{ label }}</span>
        </div>

        <div class="system-date-picker__grid" role="grid">
          <button
              v-for="cell in calendarCells"
              :key="`${cell.year}-${cell.month}-${cell.day}`"
              :class="{
                'is-outside': !cell.inMonth,
                'is-selected': isSelected(cell.year, cell.month, cell.day),
                'is-today': isToday(cell.year, cell.month, cell.day)
              }"
              class="system-date-picker__day"
              role="gridcell"
              type="button"
              @click="selectDay(cell)"
          >{{ cell.day }}</button>
        </div>

        <div v-if="type === 'datetime-local'" class="system-date-picker__time">
          <span>时间</span>
          <input
              :value="hourText"
              aria-label="小时"
              class="system-date-picker__time-input"
              inputmode="numeric"
              maxlength="2"
              @input="onHourInput"
          />
          <span class="system-date-picker__time-colon">:</span>
          <input
              :value="minuteText"
              aria-label="分钟"
              class="system-date-picker__time-input"
              inputmode="numeric"
              maxlength="2"
              @input="onMinuteInput"
          />
        </div>

        <div class="system-date-picker__footer">
          <button class="system-date-picker__link" type="button" @click="selectToday">今天</button>
          <span class="system-date-picker__footer-spacer"></span>
          <button v-if="clearable" class="system-date-picker__link" type="button" @click="clearValue">清空</button>
          <button v-if="type === 'datetime-local'" class="system-date-picker__confirm" type="button"
                  @click="confirmDateTime">确定</button>
        </div>
      </div>
    </Teleport>
  </span>
</template>

<style scoped>
.system-date-picker {
  position: relative;
  display: inline-flex;
  width: 100%;
  min-width: 0;
  font-family: "Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", sans-serif;
}

.system-date-picker__trigger {
  width: 100%;
  min-height: 42px;
  padding: 9px 34px 9px 13px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  background: #fbfdff;
  color: #16324a;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  outline: none;
  cursor: pointer;
  box-sizing: border-box;
}

.system-date-picker__trigger::placeholder {
  color: #9db3c3;
  font-weight: 500;
}

.system-date-picker__trigger:focus-visible,
.system-date-picker.is-open .system-date-picker__trigger {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.system-date-picker.is-disabled .system-date-picker__trigger {
  cursor: not-allowed;
  opacity: .62;
}

.system-date-picker__icon {
  position: absolute;
  right: 13px;
  top: 50%;
  transform: translateY(-50%);
  display: inline-flex;
  color: #7b95a9;
  pointer-events: none;
}

.system-date-picker.is-open .system-date-picker__icon {
  color: #0099cc;
}

.system-date-picker__clear {
  position: absolute;
  right: 34px;
  top: 50%;
  transform: translateY(-50%);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  color: #7b95a9;
  font-size: 14px;
  line-height: 1;
  cursor: pointer;
}

.system-date-picker__clear:hover {
  background: #e6f5fd;
  color: #0099cc;
}

.system-date-picker__panel {
  border: 1.5px solid #0099cc;
  border-radius: 12px;
  background: #ffffff;
  box-shadow: 0 18px 38px rgba(24, 72, 108, .18);
  padding: 12px;
  box-sizing: border-box;
}

.system-date-picker__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.system-date-picker__title {
  color: #16324a;
  font-size: 14px;
  font-weight: 700;
}

.system-date-picker__nav {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border: none;
  border-radius: 9px;
  background: transparent;
  color: #7b95a9;
  cursor: pointer;
}

.system-date-picker__nav:hover {
  background: #eef7fd;
  color: #0099cc;
}

.system-date-picker__week {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  margin-bottom: 4px;
}

.system-date-picker__week-label {
  padding: 4px 0;
  color: #9db3c3;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
}

.system-date-picker__grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
}

.system-date-picker__day {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  border: none;
  border-radius: 9px;
  background: transparent;
  color: #38566d;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.system-date-picker__day:hover {
  background: #eef7fd;
  color: #16324a;
}

.system-date-picker__day.is-outside {
  color: #c1d2de;
}

.system-date-picker__day.is-today {
  box-shadow: inset 0 0 0 1.5px #0099cc;
}

.system-date-picker__day.is-selected {
  background: #e6f5fd;
  color: #026f96;
}

.system-date-picker__day.is-selected.is-today {
  box-shadow: inset 0 0 0 1.5px #026f96;
}

.system-date-picker__time {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #dce8f1;
  color: #3f5c74;
  font-size: 13px;
  font-weight: 700;
}

.system-date-picker__time-input {
  width: 46px;
  min-height: 34px;
  border: 1.5px solid #c9dbe9;
  border-radius: 8px;
  background: #fbfdff;
  color: #16324a;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  text-align: center;
  outline: none;
}

.system-date-picker__time-input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.system-date-picker__time-colon {
  color: #7b95a9;
  font-weight: 700;
}

.system-date-picker__footer {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
}

.system-date-picker__footer-spacer {
  flex: 1 1 auto;
}

.system-date-picker__link {
  border: none;
  border-radius: 8px;
  padding: 6px 10px;
  background: transparent;
  color: #0099cc;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.system-date-picker__link:hover {
  background: #eef7fd;
}

.system-date-picker__confirm {
  border: none;
  border-radius: 8px;
  padding: 7px 14px;
  background: #0099cc;
  color: #ffffff;
  font-family: inherit;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.system-date-picker__confirm:hover {
  background: #007fb0;
}
</style>

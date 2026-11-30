<script setup lang="ts">
import {computed} from 'vue'
import type {ResourceCalendarInstanceRow} from 'core'

const props = withDefaults(defineProps<{
  year: number
  month: number
  rows: ResourceCalendarInstanceRow[]
  loading: boolean
  selectedDate?: string
  hasSelection: boolean
  canViewTimes?: boolean
  canViewHours?: boolean
}>(), {selectedDate: '', canViewTimes: true, canViewHours: true})

const emit = defineEmits<{
  selectDay: [date: string, row: ResourceCalendarInstanceRow | undefined]
}>()

interface AvailablePeriod {
  key: string
  label: string
  tone: 'morning' | 'afternoon' | 'evening'
}

const weekdays = ['一', '二', '三', '四', '五', '六', '日']
const chineseDays = ['初一', '初二', '初三', '初四', '初五', '初六', '初七', '初八', '初九', '初十',
  '十一', '十二', '十三', '十四', '十五', '十六', '十七', '十八', '十九', '二十',
  '廿一', '廿二', '廿三', '廿四', '廿五', '廿六', '廿七', '廿八', '廿九', '三十']
const lunarFormatter = new Intl.DateTimeFormat('zh-CN-u-ca-chinese', {month: 'long', day: 'numeric'})

function dateKey(date: Date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function lunarLabel(date: Date) {
  const parts = lunarFormatter.formatToParts(date)
  const day = Number(parts.find(part => part.type === 'day')?.value)
  return day === 1 ? parts.find(part => part.type === 'month')?.value || '初一' : chineseDays[day - 1] || ''
}

function periods(value: string | undefined): AvailablePeriod[] {
  return (value || '').split(/[,，]/).map((segment, index) => {
    const match = segment.trim().match(/^(\d{2}:\d{2}(?::\d{2})?)\s*-\s*(\d{2}:\d{2}(?::\d{2})?)$/)
    if (!match) {
      return undefined
    }
    const start = match[1]!
    const end = match[2]!
    const hour = Number(start.slice(0, 2))
    const format = (time: string) => time.endsWith(':00') && time.length === 8 ? time.slice(0, 5) : time
    return {
      key: `${segment}-${index}`,
      label: `${format(start)}–${format(end)}`,
      start,
      tone: hour < 6 || hour >= 18 ? 'evening' : hour < 12 ? 'morning' : 'afternoon'
    }
  }).filter((period): period is AvailablePeriod & {start: string} => Boolean(period))
      .sort((left, right) => left.start.localeCompare(right.start))
}

const days = computed(() => {
  const firstDate = new Date(props.year, props.month - 1, 1)
  const offset = (firstDate.getDay() + 6) % 7
  const monthLength = new Date(props.year, props.month, 0).getDate()
  const slots = Math.ceil((offset + monthLength) / 7) * 7
  const today = dateKey(new Date())
  const rowsByDate = new Map(props.rows.map(row => [String(row.calDate || '').slice(0, 10), row]))
  return Array.from({length: slots}, (_, index) => {
    const date = new Date(props.year, props.month - 1, index - offset + 1)
    const key = dateKey(date)
    const inMonth = date.getMonth() === props.month - 1 && date.getFullYear() === props.year
    const row = inMonth ? rowsByDate.get(key) : undefined
    const active = row?.status === '0'
    return {
      key, number: date.getDate(), inMonth, row, today: key === today, lunar: lunarLabel(date),
      available: active && props.canViewTimes ? periods(row?.generatedAt) : [],
      message: !props.hasSelection || !inMonth ? ''
          : props.loading ? '加载中…'
              : !props.canViewTimes ? '无时间段查看权限'
                  : '',
      hours: active && props.canViewTimes && row?.generatedAt?.trim() && row?.effectiveAvailableHours != null
          ? `${row.effectiveAvailableHours} 小时` : ''
    }
  })
})
</script>

<template>
  <section class="resource-month" :aria-busy="loading" :aria-label="`${year}年${month}月资源日历`">
    <p v-if="!hasSelection" class="resource-month__notice" role="status">请选择左侧资源池或资源查看日历</p>
    <div class="resource-month__viewport">
      <div class="resource-month__sheet" :style="{'--calendar-weeks': days.length / 7}">
        <div class="resource-month__weekdays" aria-hidden="true">
          <span v-for="(weekday, index) in weekdays" :key="weekday" class="resource-month__weekday"
                :class="{'is-weekend': index > 4}">{{ weekday }}</span>
        </div>
        <div class="resource-month__days">
          <article v-for="day in days" :key="day.key" class="resource-month__day"
                   :class="{'is-outside': !day.inMonth, 'is-today': day.today, 'is-selected': selectedDate === day.key}"
                   :data-date="day.inMonth ? day.key : undefined" :aria-label="`${day.key}${day.today ? '，今天' : ''}`">
            <button class="resource-month__day-heading" type="button" data-button-access-ignore="true"
                    :disabled="!day.inMonth || !hasSelection || loading"
                    :aria-label="`${day.key}，${(canViewHours ? day.hours : '') || day.message || '查看可用时间'}`"
                    :aria-pressed="day.inMonth && selectedDate === day.key"
                    @click="emit('selectDay', day.key, day.row)">
              <span class="resource-month__date" :aria-current="day.today ? 'date' : undefined">{{ day.number }}</span>
              <span class="resource-month__lunar">{{ day.lunar }}</span>
              <span v-if="day.inMonth && canViewHours" class="resource-month__hours">{{ day.hours }}</span>
            </button>
            <div v-if="day.inMonth" class="resource-month__periods" tabindex="0" :aria-label="`${day.key}可用时间段`">
              <template v-if="hasSelection && !loading">
                <div v-for="period in day.available" :key="period.key" class="resource-month__period"
                     :class="`resource-month__period--${period.tone}`">{{ period.label }}</div>
              </template>
              <span v-if="day.message" class="resource-month__empty">{{ day.message }}</span>
            </div>
          </article>
        </div>
      </div>
    </div>
    <div class="resource-month__legend" aria-label="可用时间段颜色说明">
      <span class="resource-month__legend-item"><i class="resource-month__dot resource-month__dot--morning"/>上午</span>
      <span class="resource-month__legend-item"><i class="resource-month__dot resource-month__dot--afternoon"/>下午</span>
      <span class="resource-month__legend-item"><i class="resource-month__dot resource-month__dot--evening"/>夜间</span>
    </div>
  </section>
</template>

<style scoped>
.resource-month {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  color: var(--hk-text, #16324a);
}

.resource-month__notice {
  flex: none;
  margin: 0 0 10px;
  color: var(--hk-text-soft, #475569);
  font-size: 13px;
}

.resource-month__viewport {
  min-height: 0;
  flex: 1 1 auto;
  overflow: auto;
  scrollbar-width: thin;
  scrollbar-color: #abc4d5 transparent;
}

.resource-month__sheet {
  display: flex;
  flex-direction: column;
  min-width: 700px;
  min-height: 100%;
  height: 100%;
}

.resource-month__weekdays,
.resource-month__days {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
}

.resource-month__weekdays {
  flex: none;
  position: sticky;
  top: 0;
  z-index: 1;
  background: var(--hk-panel-solid, #fff);
  padding: 8px 0 12px;
}

.resource-month__weekday {
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  color: var(--hk-text-soft, #475569);
}

.resource-month__weekday.is-weekend {
  color: var(--hk-primary, #0788b5);
}

.resource-month__days {
  flex: 1 0 auto;
  min-height: calc(var(--calendar-weeks) * 126px);
  grid-template-rows: repeat(var(--calendar-weeks), minmax(126px, 1fr));
  border-top: 1px solid var(--hk-panel-border, #dce6ed);
  border-left: 1px solid var(--hk-panel-border, #dce6ed);
}

.resource-month__day {
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
  padding: 8px;
  border-right: 1px solid var(--hk-panel-border, #dce6ed);
  border-bottom: 1px solid var(--hk-panel-border, #dce6ed);
  background: transparent;
}

.resource-month__day.is-selected {
  background: var(--hk-primary-soft, #e6f5fb);
  box-shadow: inset 0 0 0 1px var(--hk-primary, #0788b5);
}

.resource-month__day.is-outside {
  background: color-mix(in srgb, var(--hk-text-soft, #475569) 3%, transparent);
  opacity: .5;
}

.resource-month__day-heading {
  display: flex;
  flex: none;
  align-items: center;
  gap: 5px;
  min-width: 0;
  padding: 0 0 7px;
  border: 0;
  background: transparent;
  color: inherit;
  text-align: left;
  font: inherit;
  cursor: pointer;
}

.resource-month__day-heading:disabled {
  cursor: default;
}

.resource-month__day-heading:focus-visible,
.resource-month__periods:focus-visible {
  outline: 2px solid var(--hk-primary, #0788b5);
  outline-offset: 2px;
}

.resource-month__date {
  display: inline-flex;
  flex: none;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  font-size: 14px;
  font-weight: 600;
}

.is-today .resource-month__date {
  background: var(--hk-primary, #0788b5);
  color: var(--hk-primary-text, #fff);
}

.resource-month__lunar,
.resource-month__hours {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--hk-text-soft, #475569);
  font-size: 11px;
}

.resource-month__hours {
  margin-left: auto;
  font-variant-numeric: tabular-nums;
}

.resource-month__periods {
  display: flex;
  flex: 1 1 0;
  flex-direction: column;
  gap: 5px;
  min-height: 0;
  overflow: auto;
  scrollbar-width: thin;
  scrollbar-color: #abc4d5 transparent;
}

.resource-month__period {
  flex: none;
  padding: 5px 6px;
  border-radius: 5px;
  font-size: 11px;
  line-height: 1.45;
  font-weight: 600;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}

.resource-month__period--morning {
  color: #176276;
  background: #e1f3f6;
}

.resource-month__period--afternoon {
  color: #285c99;
  background: #e7effb;
}

.resource-month__period--evening {
  color: #6d4e91;
  background: #f1eaf8;
}

.resource-month__empty {
  color: var(--hk-text-soft, #475569);
  font-size: 12px;
  line-height: 1.8;
  padding: 4px 2px;
}

.resource-month__legend {
  display: flex;
  flex: none;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 16px;
  padding-top: 10px;
  color: var(--hk-text-soft, #475569);
  font-size: 12px;
}

.resource-month__legend-item {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.resource-month__dot {
  width: 8px;
  height: 8px;
  border-radius: 3px;
}

.resource-month__dot--morning { background: #3793a7; }
.resource-month__dot--afternoon { background: #578bc4; }
.resource-month__dot--evening { background: #9b7cb9; }
</style>

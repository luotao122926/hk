<script setup lang="ts">
import {computed, ref} from 'vue'
import {formatDisplayTime, type LabelValue, type PlanPeriodConfig, type PlanPeriodView} from 'core'
import {SystemButton} from 'ui'
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue'

const props = defineProps<{preview: PlanPeriodView | null; current: PlanPeriodView | null;
    model: PlanPeriodConfig; units: LabelValue<string>[]; pending: boolean; errorMessage: string;
    dirty: boolean; canShow: (code: string) => boolean}>()
const emit = defineEmits<{retry: []}>()
const selectedZone = ref<'frozen' | 'outlook'>('frozen')
const probeDate = ref<string | null>(null)
const requiredCodes = ['startDate', 'frozenDuration', 'frozenUnit', 'outlookDuration', 'outlookUnit',
    'frozenStartDate', 'frozenEndDate', 'outlookStartDate', 'endDate', 'frozenDays', 'outlookDays', 'totalDays']
const fullPreview = computed(() => requiredCodes.every(props.canShow))
const activeZone = computed(() => props.preview?.frozenDays === 0 ? 'outlook' : selectedZone.value)
const formatDate = (value?: string | null) => formatDisplayTime(value, 'yyyy-MM-dd', '—')
function lengthText(value?: number | null, unit?: string | null) {
    return value == null || !unit ? '—' : `${value} ${props.units.find(option => option.value === unit)?.label || '—'}`
}
const comparison = computed(() => [
    {code:'startDate', label:'开始日期', before:formatDate(props.current?.startDate), after:formatDate(props.model.startDate)},
    {code:'frozenDuration', label:'冻结期', before:props.current ? lengthText(props.current.frozenDuration,props.current.frozenUnit) : '—',
        after:lengthText(props.model.frozenDuration,props.model.frozenUnit), extra:'frozenUnit'},
    {code:'outlookDuration', label:'展望期', before:props.current ? lengthText(props.current.outlookDuration,props.current.outlookUnit) : '—',
        after:lengthText(props.model.outlookDuration,props.model.outlookUnit), extra:'outlookUnit'},
    {code:'endDate', label:'结束日期', before:formatDate(props.current?.endDate), after:formatDate(props.preview?.endDate)}
].filter(row => props.canShow(row.code) && (!row.extra || props.canShow(row.extra))))
const changes = computed(() => comparison.value.filter(row => row.before !== row.after).length)
const probe = computed(() => {
    const date = probeDate.value
    const period = props.preview
    if (!date) return {label:'请选择日期', description:'查看该日期所在区域', kind:'neutral'}
    if (!period) return {label:'等待预览', description:'完成配置后可查询日期归属', kind:'neutral'}
    if (date < period.startDate! || date > period.endDate) return {label:'周期外', description:'不在当前预览周期内', kind:'outside'}
    return date < period.outlookStartDate
        ? {label:'冻结区', description:'近期计划保护阶段', kind:'frozen'}
        : {label:'展望区', description:'后续供需规划阶段', kind:'outlook'}
})
</script>

<template>
  <section class="period-preview" aria-label="周期预览" :aria-busy="pending">
    <div class="period-preview-header"><h2>周期预览</h2><span class="period-badge" :class="{pending:dirty}">
      {{ pending ? '正在计算' : dirty ? '有未保存的调整' : current ? '与当前配置一致' : '待首次保存' }}</span></div>
    <template v-if="fullPreview">
      <div class="period-range" aria-live="polite"><strong>{{ formatDate(preview?.startDate) }}</strong><span>→</span>
        <strong>{{ formatDate(preview?.endDate) }}</strong><small>{{ preview ? `共 ${preview.totalDays} 个自然日` : pending ? '正在计算日期边界…' : '完成配置后显示周期' }}</small></div>
      <template v-if="preview">
        <div class="period-timeline" aria-label="冻结区与展望区，点击查看区域说明">
          <button v-if="preview.frozenDays" type="button" data-button-access-ignore="true" class="period-zone frozen" :style="{flexGrow:preview.frozenDays}"
                  :aria-pressed="activeZone === 'frozen'" :aria-label="`冻结区，${preview.frozenDays}天`" @click="selectedZone = 'frozen'">冻结</button>
          <button type="button" data-button-access-ignore="true" class="period-zone outlook" :style="{flexGrow:preview.outlookDays}"
                  :aria-pressed="activeZone === 'outlook'" :aria-label="`展望区，${preview.outlookDays}天`" @click="selectedZone = 'outlook'">展望</button>
        </div>
        <div class="period-axis"><span>{{ formatDate(preview.startDate) }}</span><span>{{ formatDate(preview.endDate) }}</span></div>
        <div class="period-zone-details">
          <div class="period-zone-summary"><div><i class="period-dot"/><strong>冻结区</strong><small>{{ preview.frozenDays }} 天</small></div>
            <p v-if="preview.frozenDays" class="period-zone-dates"><span>{{ formatDate(preview.frozenStartDate) }}</span><span>至</span><span>{{ formatDate(preview.frozenEndDate) }}</span></p><p v-else>未设置冻结期</p></div>
          <div class="period-zone-summary"><div><i class="period-dot outlook"/><strong>展望区</strong><small>{{ preview.outlookDays }} 天</small></div>
            <p class="period-zone-dates"><span>{{ formatDate(preview.outlookStartDate) }}</span><span>至</span><span>{{ formatDate(preview.endDate) }}</span></p></div>
        </div>
        <div class="period-explanation" aria-live="polite"><h3>{{ activeZone === 'frozen' ? '冻结区 · 近期计划保护' : '展望区 · 后续供需规划' }}</h3>
          <p>{{ activeZone === 'frozen' ? '保护近期已承诺的计划安排，减少临近执行时的变动。' : '在冻结期之后承接后续需求，为供需平衡与计划安排提供时间窗口。' }}</p></div>
      </template>
      <div v-else class="period-preview-placeholder" role="status">{{ pending ? '正在计算冻结区与展望区…' : errorMessage || '请完成左侧配置' }}
        <SystemButton v-if="!pending && errorMessage" variant="ghost" data-button-access-ignore="true" @click="emit('retry')">重试预览</SystemButton></div>
      <section class="period-probe"><h3>日期归属查询</h3><div class="period-probe-row">
        <label class="period-probe-date"><span class="period-visually-hidden">查询日期</span><SystemDatePicker v-model="probeDate" aria-label="查询日期" :disabled="!preview"/></label>
        <div class="period-probe-result" aria-live="polite"><span class="period-badge" :class="probe.kind">{{ probe.label }}</span><span>{{ probe.description }}</span></div>
      </div></section>
    </template>
    <p v-else class="period-permission-note">当前字段权限不足以展示完整周期预览，请联系管理员授权。</p>
    <section class="period-comparison"><div class="period-comparison-head"><h3>调整对比</h3><span>{{ changes ? `${changes} 项变化` : '暂无变更' }}</span></div>
      <div class="period-comparison-table" role="table" aria-label="周期调整对比">
        <div class="period-comparison-row" role="row"><span role="columnheader">配置项</span><span role="columnheader">当前配置</span><span role="columnheader">调整后</span></div>
        <div v-for="row in comparison" :key="row.code" class="period-comparison-row" role="row"><span role="rowheader">{{ row.label }}</span><span role="cell">{{ row.before }}</span><span role="cell" :class="{changed:row.before !== row.after}">{{ row.after }}</span></div>
      </div>
    </section>
  </section>
</template>

<style scoped>
.period-preview {padding:22px 24px; min-width:0; background:var(--hk-panel-solid)}
.period-preview-header {display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin-bottom:22px}
.period-preview-header h2 {font-size:14px; font-weight:600; margin:0}
.period-badge {display:inline-flex; font-size:12px; padding:2px 7px; border-radius:4px; color:var(--period-outlook-ink); background:var(--hk-primary-soft)}
.period-badge.pending,.period-badge.outside {color:var(--period-warning-ink); background:var(--period-warning)}
.period-badge.frozen {color:var(--period-frozen-ink); background:var(--period-frozen)}
.period-range {display:flex; align-items:baseline; gap:8px 12px; flex-wrap:wrap; font-variant-numeric:tabular-nums}
.period-range strong {font-size:18px; font-weight:600}
.period-range small {margin-left:auto; font-size:12px; color:var(--hk-text-soft)}
.period-timeline {display:flex; gap:3px; margin-top:24px; height:44px}
.period-zone {border:0; border-radius:5px; flex-basis:0; min-width:40px; font:inherit; cursor:pointer; padding:0; color:var(--period-frozen-ink); background:var(--period-frozen); transition:flex-grow .2s ease-out}
.period-zone.outlook {background:var(--period-outlook); color:var(--period-outlook-ink)}
.period-zone[aria-pressed=true] {box-shadow:inset 0 0 0 2px currentColor}
.period-zone:focus-visible {outline:2px solid var(--hk-primary); outline-offset:3px}
.period-axis {display:flex; justify-content:space-between; gap:12px; margin:8px 0 20px; font-size:12px; color:var(--hk-text-soft); font-variant-numeric:tabular-nums}
.period-zone-details {display:grid; grid-template-columns:repeat(2,minmax(0,1fr)); gap:18px; padding-bottom:22px}
.period-zone-summary>div {display:flex; gap:7px; align-items:center; flex-wrap:wrap; font-size:13px}
.period-zone-summary strong {font-weight:600}.period-zone-summary small {font-size:12px; color:var(--hk-text-soft)}
.period-zone-summary p {font-size:12px; margin:7px 0 0; font-variant-numeric:tabular-nums; overflow-wrap:anywhere}
.period-zone-dates {display:flex; gap:4px; flex-wrap:wrap}.period-zone-dates span {white-space:nowrap}
.period-dot {width:7px; height:7px; border-radius:2px; background:var(--period-frozen-ink)}.period-dot.outlook {background:var(--hk-primary)}
.period-explanation {border-block:1px solid var(--hk-panel-border); padding:15px 0}
.period-explanation h3,.period-probe h3,.period-comparison h3 {font-size:13px; font-weight:600; margin:0}
.period-explanation p {font-size:12px; color:var(--hk-text-soft); line-height:1.8; margin:5px 0 0}
.period-probe {margin-top:22px}.period-probe-row {display:flex; align-items:center; gap:12px; flex-wrap:wrap; margin-top:12px}
.period-probe-date {width:170px; min-width:0; max-width:100%}
.period-visually-hidden {position:absolute; width:1px; height:1px; padding:0; margin:-1px; overflow:hidden; clip-path:inset(50%); white-space:nowrap; border:0}
.period-probe-result {display:flex; align-items:center; flex-wrap:wrap; gap:8px; font-size:12px; color:var(--hk-text-soft)}
.period-comparison {margin-top:24px; padding-top:18px; border-top:1px solid var(--hk-panel-border)}
.period-comparison-head {display:flex; justify-content:space-between; gap:10px; align-items:center; font-size:12px; color:var(--hk-text-soft); margin-bottom:8px}
.period-comparison-table {width:100%; font-size:12px; font-variant-numeric:tabular-nums}
.period-comparison-row {display:grid; grid-template-columns:28% minmax(0,1fr) minmax(0,1fr); gap:8px; border-bottom:1px solid var(--hk-panel-border)}
.period-comparison-row>span {padding:10px 0; overflow-wrap:anywhere; font-weight:400; min-width:0}
.period-comparison-row [role=columnheader],.period-comparison-row [role=rowheader] {color:var(--hk-text-soft)}
.period-comparison-table .changed {font-weight:600; color:var(--period-outlook-ink)}
.period-preview-placeholder,.period-permission-note {padding:22px 0; color:var(--hk-text-soft); font-size:13px; min-height:100px}
@media(max-width:1000px){.period-range small{margin-left:0; width:100%}.period-range strong{font-size:16px}.period-preview{padding:20px 18px}}
@media(max-width:700px){.period-preview{padding:18px}.period-zone-details{gap:12px}.period-range small{width:auto}}
@media(prefers-reduced-motion:reduce){.period-zone{transition:none}}
</style>

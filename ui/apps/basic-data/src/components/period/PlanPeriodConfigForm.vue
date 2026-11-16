<script setup lang="ts">
import {computed} from 'vue'
import {formatDisplayTime, type LabelValue, type PlanPeriodConfig, type PlanPeriodUnit} from 'core'
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue'
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue'

const props = defineProps<{modelValue: PlanPeriodConfig; units: LabelValue<string>[]; disabled: boolean;
    errorMessage: string; endDate?: string; canShow: (code: string) => boolean}>()
const emit = defineEmits<{'update:modelValue': [value: PlanPeriodConfig]}>()
function update<K extends keyof PlanPeriodConfig>(key: K, value: PlanPeriodConfig[K]) {
    emit('update:modelValue', {...props.modelValue, [key]: value})
}
function duration(event: Event) {
    const raw = (event.target as HTMLInputElement).value
    return raw === '' ? null : Number(raw)
}
const endText = computed(() => formatDisplayTime(props.endDate, 'yyyy-MM-dd', '—'))
</script>

<template>
  <form class="period-config" aria-label="周期配置" @submit.prevent>
    <h2 class="period-section-title">周期配置</h2>
    <div class="period-config-fields">
      <label v-if="canShow('startDate')" class="period-field" data-column-code="startDate">
        <span class="period-label">周期开始日期</span>
        <SystemDatePicker :model-value="modelValue.startDate" :disabled="disabled" :clearable="false"
                          aria-label="周期开始日期" @update:model-value="update('startDate', $event)"/>
      </label>
      <div v-if="canShow('frozenDuration') || canShow('frozenUnit')" class="period-field">
        <label class="period-label"><span class="period-dot"/>冻结期</label>
        <div class="period-duration">
          <input v-if="canShow('frozenDuration')" class="period-number" data-column-code="frozenDuration"
                 :value="modelValue.frozenDuration" :disabled="disabled" type="number" min="0" step="1" max="2147483647"
                 aria-label="冻结期时长" @input="update('frozenDuration', duration($event))">
          <SystemSelectField v-if="canShow('frozenUnit')" data-column-code="frozenUnit" :options="units"
                             :model-value="modelValue.frozenUnit" :disabled="disabled" :clearable="false"
                             aria-label="冻结期单位" @update:model-value="update('frozenUnit', $event as PlanPeriodUnit | null)"/>
        </div>
        <span class="period-hint">保护近期已承诺的计划安排</span>
      </div>
      <div v-if="canShow('outlookDuration') || canShow('outlookUnit')" class="period-field">
        <label class="period-label"><span class="period-dot outlook"/>展望期</label>
        <div class="period-duration">
          <input v-if="canShow('outlookDuration')" class="period-number" data-column-code="outlookDuration"
                 :value="modelValue.outlookDuration" :disabled="disabled" type="number" min="1" step="1" max="2147483647"
                 aria-label="展望期时长" @input="update('outlookDuration', duration($event))">
          <SystemSelectField v-if="canShow('outlookUnit')" data-column-code="outlookUnit" :options="units"
                             :model-value="modelValue.outlookUnit" :disabled="disabled" :clearable="false"
                             aria-label="展望期单位" @update:model-value="update('outlookUnit', $event as PlanPeriodUnit | null)"/>
        </div>
        <span class="period-hint">承接后续需求与供需规划</span>
      </div>
    </div>
    <div v-if="canShow('endDate')" class="period-derived" data-column-code="endDate">
      <span class="period-hint">周期结束日期 · 自动计算</span><strong>{{ endText }}</strong>
    </div>
    <p v-if="errorMessage" class="period-validation" role="alert">{{ errorMessage }}</p>
    <details class="period-rules"><summary>时长计算规则</summary><p>周为连续7个自然日；月、年按实际日历顺延，目标日期不存在时取月末。先计算冻结期，再计算展望期。生产可用时间以工作日历为准。</p></details>
  </form>
</template>

<style scoped>
.period-config {padding:22px; border-right:1px solid var(--hk-panel-border); background:var(--hk-panel-solid)}
.period-section-title {font-size:14px; margin:0 0 22px; font-weight:600}
.period-config-fields {display:grid; gap:22px}
.period-field {display:grid; gap:7px; min-width:0}
.period-label {display:flex; gap:7px; align-items:center; font-size:13px}
.period-dot {width:7px; height:7px; border-radius:2px; background:var(--period-frozen-ink); flex-shrink:0}
.period-dot.outlook {background:var(--hk-primary)}
.period-duration {display:grid; grid-template-columns:minmax(0,1fr) 92px; gap:8px}
.period-number {height:42px; width:100%; min-width:0; padding:0 12px; font-family:inherit; font-weight:600; font-size:14px; color:var(--hk-text); background:var(--hk-panel-solid); border:1.5px solid var(--hk-ghost-border); border-radius:10px}
.period-number:focus-visible {outline:2px solid var(--hk-primary); outline-offset:2px}
.period-number:disabled {opacity:.6; cursor:not-allowed}
.period-hint {color:var(--hk-text-soft); font-size:12px}
.period-derived {display:grid; gap:8px; margin-top:24px; padding-top:20px; border-top:1px solid var(--hk-panel-border)}
.period-derived strong {font-size:21px; font-weight:600; font-variant-numeric:tabular-nums}
.period-rules {margin-top:22px; font-size:12px; color:var(--hk-text-soft)}
.period-rules summary {cursor:pointer}
.period-rules p {line-height:1.8; margin-bottom:0}
.period-validation {font-size:12px; color:var(--period-error); margin:16px 0 0}
@media(max-width:700px) {.period-config{border-right:0; border-bottom:1px solid var(--hk-panel-border); padding:18px}.period-config-fields{grid-template-columns:repeat(2,minmax(0,1fr)); gap:16px}.period-field:first-child{grid-column:1/-1}.period-duration{grid-template-columns:minmax(0,1fr) 78px}.period-derived{margin-top:18px}}
@media(max-width:420px){.period-config-fields{grid-template-columns:minmax(0,1fr)}}
</style>

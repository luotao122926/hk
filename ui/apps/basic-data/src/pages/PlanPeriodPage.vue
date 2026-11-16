<script setup lang="ts">
import {computed, inject, onMounted, type ComputedRef} from 'vue'
import {formatDisplayTime, showNotice} from 'core'
import {SystemButton} from 'ui'
import {SYSTEM_BUTTON_ACCESS_KEY, SYSTEM_PAGE_ACCESS_KEY} from '../../../shared/systemPageRuntime'
import type {SystemButtonAccessState} from '../../../system/src/directives/systemButtonAccess'
import {usePlanPeriod} from '../composables/usePlanPeriod'
import PlanPeriodConfigForm from '../components/period/PlanPeriodConfigForm.vue'
import PlanPeriodPreview from '../components/period/PlanPeriodPreview.vue'

withDefaults(defineProps<{embedded?: boolean}>(), {embedded:false})
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY)
const buttonAccess = inject<ComputedRef<SystemButtonAccessState>>(SYSTEM_BUTTON_ACCESS_KEY)
const canShow = (code: string) => Boolean(pageAccess?.value.unrestricted
    || (pageAccess?.value.loaded && pageAccess.value.columnCodes.includes(code)))
const canEdit = computed(() => Boolean(buttonAccess?.value.unrestricted || (buttonAccess?.value.loaded
    && buttonAccess.value.buttons.some(button => button.name === '保存调整'))))
const {current, model, preview, units, loading, loaded, saving, previewing, dirty, errorMessage,
    success, canSave, load, save, discard, requestPreview} = usePlanPeriod()
const visibleRange = computed(() => canShow('startDate') && canShow('endDate'))
async function reload() {
    if (dirty.value && !await showNotice('有尚未保存的调整，确认放弃并重新加载吗？')) return
    await load()
}
onMounted(load)
</script>

<template>
  <main class="basic-data-page period-page" :class="{'is-embedded':embedded}">
    <header class="period-heading"><div><div class="period-title-line"><h1>计划周期</h1><span class="period-global">全局生效</span></div>
      <p>设置冻结期与展望期，统一业务计划的时间边界</p></div>
      <SystemButton variant="ghost" data-button-access-ignore="true" :disabled="loading || saving" @click="reload">重新加载</SystemButton></header>
    <p v-if="success" class="period-success" role="status">{{ success }}</p>
    <section class="period-workbench" :aria-busy="loading">
      <div class="period-current"><span>当前周期</span>
        <strong v-if="loaded && current && visibleRange">{{ formatDisplayTime(current.startDate,'yyyy-MM-dd') }} 至 {{ formatDisplayTime(current.endDate,'yyyy-MM-dd') }}</strong>
        <strong v-else-if="loading">正在加载…</strong><strong v-else-if="!loaded">加载未完成，请重新加载</strong>
        <strong v-else-if="!current">尚未配置，请设置并保存计划周期</strong>
        <small v-if="current && canShow('updateBy')" data-column-code="updateBy">最近修改：{{ current.updateBy || '—' }}</small></div>
      <template v-if="loaded">
        <div class="period-columns">
          <PlanPeriodConfigForm v-model="model" :units="units" :disabled="loading || saving || !canEdit"
                                :error-message="errorMessage" :end-date="preview?.endDate" :can-show="canShow"/>
          <PlanPeriodPreview :preview="preview" :current="current" :model="model" :units="units" :pending="previewing"
                             :error-message="errorMessage" :dirty="dirty" :can-show="canShow" @retry="requestPreview"/>
        </div>
        <footer class="period-footer"><span>{{ previewing ? '正在更新日期预览…' : dirty ? '调整尚未保存' : '所有业务数据使用同一计划周期' }}</span>
          <div class="period-actions"><SystemButton variant="ghost" data-button-access-ignore="true" :disabled="!dirty || saving" @click="discard">放弃调整</SystemButton>
            <SystemButton variant="primary" data-button-name="保存调整" :disabled="!canSave || !canEdit" @click="save">{{ saving ? '保存中…' : '保存调整' }}</SystemButton></div>
        </footer>
      </template>
      <div v-else class="period-loading" role="status"><template v-if="loading"><div class="period-skeleton"/><div class="period-skeleton short"/>正在加载周期配置…</template><span v-else>请点击“重新加载”重试。</span></div>
    </section>
  </main>
</template>

<style scoped>
.period-page {--period-frozen:#e9eef5; --period-frozen-ink:#3b526b; --period-outlook:#e5f5f8; --period-outlook-ink:#146477; --period-warning:#fff4de; --period-warning-ink:#79520b; --period-error:#a52e2e; display:flex; flex-direction:column; min-height:0; overflow:auto!important; padding:12px 4px; gap:16px; color:var(--hk-text)}
.period-heading {display:flex; justify-content:space-between; align-items:center; gap:12px; flex-wrap:wrap}
.period-title-line {display:flex; align-items:center; gap:10px; flex-wrap:wrap}
.period-heading h1 {font-size:19px; font-weight:650; margin:0}.period-heading p {font-size:13px; color:var(--hk-text-soft); margin:5px 0 0}
.period-global {font-size:12px; color:var(--period-outlook-ink); background:var(--hk-primary-soft); padding:2px 7px; border-radius:4px}
.period-workbench {border:1px solid var(--hk-panel-border); border-radius:12px; background:var(--hk-panel-solid); flex-shrink:0}
.period-current {display:flex; align-items:center; gap:10px 20px; flex-wrap:wrap; padding:15px 22px; border-bottom:1px solid var(--hk-panel-border); font-size:13px; color:var(--hk-text-soft)}
.period-current strong {font-weight:600; color:var(--hk-text); font-variant-numeric:tabular-nums}.period-current small {font-size:12px; margin-left:auto}
.period-columns {display:grid; grid-template-columns:280px minmax(0,1fr)}
.period-footer {padding:15px 22px; border-top:1px solid var(--hk-panel-border); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px}
.period-footer>span {font-size:12px; color:var(--hk-text-soft)}.period-actions {display:flex; align-items:center; gap:8px; margin-left:auto}
.period-success {padding:10px 14px; color:var(--period-outlook-ink); border:1px solid var(--hk-ghost-border); background:var(--hk-primary-soft); border-radius:8px; font-size:13px; margin:0}
.period-loading {padding:28px 22px; color:var(--hk-text-soft); font-size:13px}.period-skeleton {height:36px; margin-bottom:16px; background:var(--period-frozen); border-radius:8px}.period-skeleton.short {width:60%}
@media(max-width:1100px){.period-columns{grid-template-columns:248px minmax(0,1fr)}}
@media(max-width:700px){.period-columns{grid-template-columns:minmax(0,1fr)}.period-current{padding:14px 18px}.period-current small{margin-left:0}.period-page{padding:4px 0}.period-footer{padding:14px 18px}.period-footer>span{width:100%}}
@media(prefers-color-scheme:dark){.period-page{--period-frozen:color-mix(in srgb,var(--hk-text) 10%,var(--hk-panel-solid));--period-frozen-ink:var(--hk-text-soft);--period-outlook:color-mix(in srgb,var(--hk-primary) 10%,var(--hk-panel-solid))}}
</style>

<script setup lang="ts">
import {computed, inject, onMounted, shallowRef, type ComputedRef} from 'vue'
import {formatDisplayTime, showNotice} from 'core'
import {SystemButton, SystemDialog} from 'ui'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'
import {SYSTEM_PAGE_ACCESS_KEY} from '../../../system/src/composables/systemPageAccess'
import {SYSTEM_BUTTON_ACCESS_KEY, isSystemButtonDeclarationAllowed,
  type SystemButtonAccessState} from '../../../system/src/directives/systemButtonAccess'
import ResourceCalendarSidebar from '../components/resource-calendar/ResourceCalendarSidebar.vue'
import ResourceCalendarMonth from '../components/resource-calendar/ResourceCalendarMonth.vue'
import ResourceCalendarInstanceFormDialog from '../components/ResourceCalendarInstanceFormDialog.vue'
import {useResourceCalendarView} from '../composables/useResourceCalendarView'
import {useResourceCalendarInstances} from '../composables/useResourceCalendarInstances'

const props = withDefaults(defineProps<{embedded?: boolean}>(), {embedded: false})
const calendar = useResourceCalendarView()
const {
  filters, monthFilter, displayed, nodes, total, poolsLoading, monthLoading, monthFailed, poolFailed,
  selected, selectedKey, selectedDate, activeRow, rows, calendarQuery,
  loadMonth, loadPools, searchPools, resetPools, loadResources, selectTarget, togglePool,
  searchMonth, moveMonth, currentMonth
} = calendar
const {
  saving, refreshing, detailLoading, dialogError, formOpen, formTitle, formModel,
  openCreate, openEdit, submitForm, removeRow, refreshAll
} = useResourceCalendarInstances(loadMonth)
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY, undefined)
const buttonAccess = inject<ComputedRef<SystemButtonAccessState> | undefined>(SYSTEM_BUTTON_ACCESS_KEY, undefined)
const canAct = (name: string) => buttonAccess?.value
    ? isSystemButtonDeclarationAllowed(undefined, name, false, buttonAccess.value) : false
const dayOpen = shallowRef(false)
const months = Array.from({length: 12}, (_, index) => ({value: index + 1, label: `${index + 1}月`}))
const canShow = (code: string) => Boolean(pageAccess?.value.loaded
    && (pageAccess.value.unrestricted || pageAccess.value.columnCodes.includes(code)))
const selectionTitle = computed(() => selected.value
    ? [canShow('objectName') ? selected.value.objectName : '', canShow('objectCode') ? selected.value.objectCode : '']
        .filter(Boolean).join(' · ') || (selected.value.objectType === 'RESOURCE_POOL' ? '资源池' : '资源')
    : '请选择资源池或资源')
const selectedRanges = computed(() => (activeRow.value?.generatedAt || '').split(',').map(range => range.trim()).filter(Boolean))

function setYear(event: Event) {
  const value = (event.target as HTMLInputElement).value
  monthFilter.year = value === '' ? null : Number(value)
}

function setMonth(value: string | number | Array<string | number> | null) {
  monthFilter.month = value === null || Array.isArray(value) ? null : Number(value)
}

function changePoolPage(page: number) {
  filters.pageNum = page
}

function changePoolPageSize(size: number) {
  filters.pageSize = size
  filters.pageNum = 1
}

function selectDay(date: string) {
  if (!selected.value || monthLoading.value || monthFailed.value) {
    return
  }
  selectedDate.value = date
  dayOpen.value = true
}

function createDay() {
  if (!selected.value) {
    return
  }
  dayOpen.value = false
  openCreate({...selected.value, calDate: selectedDate.value})
}

function editDay() {
  dayOpen.value = false
  void openEdit(activeRow.value?.id)
}

async function deleteDay() {
  const id = activeRow.value?.id
  if (id && await showNotice('确认删除当天的资源日历吗？')) {
    if (await removeRow(id)) {
      dayOpen.value = false
    }
  }
}

onMounted(loadPools)
</script>

<template>
  <main class="basic-data-page system-standard-page resource-calendar-page" :class="{'is-embedded': props.embedded}">
    <div class="resource-calendar-workspace">
      <aside class="resource-calendar-pools hk-panel" aria-label="资源池与资源">
        <ResourceCalendarSidebar :nodes="nodes" :loading="poolsLoading" :total="total"
                                 :pool-code="filters.poolCode" :pool-name="filters.poolName"
                                 :page-num="filters.pageNum" :page-size="filters.pageSize" :selected-key="selectedKey"
                                 :can-view-code="canShow('objectCode')" :can-view-name="canShow('objectName')"
                                 @update:pool-code="filters.poolCode = $event" @update:pool-name="filters.poolName = $event"
                                 @update:page-num="changePoolPage" @update:page-size="changePoolPageSize"
                                 @search="searchPools" @reset="resetPools" @select="selectTarget"
                                 @toggle="togglePool" @load-more="loadResources" @page-change="loadPools"/>
        <SystemButton v-if="poolFailed" class="resource-calendar-retry" variant="ghost" @click="loadPools">重新加载资源池</SystemButton>
      </aside>
      <section class="resource-calendar-main hk-panel" aria-label="资源月历">
        <header class="resource-calendar-toolbar">
          <div class="resource-calendar-heading">
            <h2 class="resource-calendar-title">{{ displayed.year }}年{{ displayed.month }}月</h2>
            <p class="resource-calendar-selection">{{ selectionTitle }}</p>
          </div>
          <div class="resource-calendar-filters">
            <label class="resource-calendar-field">
              <span>年份</span>
              <input :value="monthFilter.year" aria-label="年份" type="number" min="1000" max="9999"
                     placeholder="当前年份" @input="setYear" @keyup.enter="searchMonth"/>
            </label>
            <label class="resource-calendar-field">
              <span>月份</span>
              <SystemSelectField :model-value="monthFilter.month" :options="months" placeholder="当前月份"
                                 @update:model-value="setMonth"/>
            </label>
            <div class="resource-calendar-actions">
              <SystemButton data-button-name="查询" variant="query" :disabled="monthLoading" @click="searchMonth">查询</SystemButton>
              <SystemMoreActions>
                <SystemButton v-if="canAct('新增')" data-button-name="新增" variant="ghost" :disabled="!selected" @click="createDay">新增</SystemButton>
                <SystemButton data-button-name="全量刷新" :disabled="refreshing" variant="ghost" @click="refreshAll">
                  {{ refreshing ? '刷新中…' : '全量刷新' }}
                </SystemButton>
                <SystemExcelActions :has-rows="rows.length > 0" :query="calendarQuery" business-type="resourceCalendarInstance"
                                    embedded filename="资源日历.xlsx" service-name="basic-data" @imported="loadMonth"/>
              </SystemMoreActions>
            </div>
          </div>
        </header>
        <div class="resource-calendar-navigation">
          <span class="resource-calendar-kind">{{ selected?.objectType === 'RESOURCE' ? '资源日历' : '资源池日历' }}</span>
          <div class="resource-calendar-navigation-actions">
            <SystemButton data-button-access-ignore="true" aria-label="上个月" variant="ghost" @click="moveMonth(-1)">‹</SystemButton>
            <SystemButton data-button-access-ignore="true" variant="ghost" @click="currentMonth">本月</SystemButton>
            <SystemButton data-button-access-ignore="true" aria-label="下个月" variant="ghost" @click="moveMonth(1)">›</SystemButton>
          </div>
        </div>
        <div v-if="monthFailed" class="resource-calendar-state" role="status">
          <span>本月日历加载失败</span>
          <SystemButton variant="ghost" @click="loadMonth">重新加载</SystemButton>
        </div>
        <ResourceCalendarMonth v-else-if="canShow('calDate')" :year="displayed.year" :month="displayed.month"
                               :rows="rows" :loading="monthLoading" :selected-date="selectedDate"
                               :has-selection="Boolean(selected)" :can-view-times="canShow('generatedAt')"
                               :can-view-hours="canShow('effectiveAvailableHours')"
                               @select-day="selectDay"/>
        <p v-else class="resource-calendar-state">暂无日历日期的查看权限</p>
      </section>
    </div>
    <SystemDialog :open="dayOpen" :title="`${selectedDate} 日历`" :hide-footer="true" width="min(620px, 100%)"
                  @close="dayOpen = false">
      <div class="resource-calendar-day-detail">
        <p class="resource-calendar-detail-object">{{ selectionTitle }}</p>
        <template v-if="activeRow">
          <p v-if="canShow('effectiveAvailableHours')">可用时长：{{ activeRow.effectiveAvailableHours ?? 0 }} 小时</p>
          <p v-if="canShow('status')">状态：{{ activeRow.status === '0' ? '启用' : '停用' }}</p>
          <div v-if="canShow('generatedAt')" class="resource-calendar-detail-ranges">
            <span v-for="range in selectedRanges" :key="range" class="resource-calendar-detail-range">{{ range }}</span>
            <p v-if="!selectedRanges.length">当天无可用时段</p>
          </div>
          <p v-if="canShow('remark') && activeRow.remark">{{ activeRow.remark }}</p>
          <p v-if="canShow('updateTime')">更新时间：{{ formatDisplayTime(activeRow.updateTime) || '-' }}</p>
          <div class="resource-calendar-detail-actions">
            <SystemButton v-if="canAct('编辑')" data-button-name="编辑" variant="primary" @click="editDay">编辑</SystemButton>
            <SystemButton v-if="canAct('删除')" data-button-name="删除" variant="danger" @click="deleteDay">删除</SystemButton>
          </div>
        </template>
        <template v-else>
          <p>当天尚未生成日历数据</p>
          <SystemButton v-if="canAct('新增')" data-button-name="新增" variant="primary" @click="createDay">新增</SystemButton>
        </template>
      </div>
    </SystemDialog>
    <ResourceCalendarInstanceFormDialog :open="formOpen" :loading="saving || detailLoading" :title="formTitle"
                                        :model-value="formModel" :error-message="dialogError"
                                        @close="formOpen = false" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.resource-calendar-workspace {
  display: grid;
  grid-template-columns: minmax(270px, 320px) minmax(0, 1fr);
  flex: 1;
  min-height: 0;
  min-width: 0;
  gap: 10px;
}
.resource-calendar-pools,
.resource-calendar-main {
  min-width: 0;
  min-height: 0;
  margin: 0;
  border: 1px solid var(--hk-panel-border, #dce7ef);
  border-radius: var(--hk-radius-lg, 14px);
  background: var(--hk-panel-solid, #fff);
  overflow: hidden;
}
.resource-calendar-pools { display: flex; flex-direction: column; padding: 14px; }
.resource-calendar-main { display: flex; flex-direction: column; padding: 16px; }
.resource-calendar-toolbar { display: flex; align-items: flex-start; justify-content: space-between; flex-wrap: wrap; gap: 14px; }
.resource-calendar-heading { min-width: 0; flex: 1 1 200px; }
.resource-calendar-title { margin: 0; font-size: 20px; font-weight: 700; color: var(--hk-text, #16324a); }
.resource-calendar-selection { margin: 7px 0 0; color: var(--hk-text-secondary, #526a80); font-size: 13px; overflow-wrap: anywhere; }
.resource-calendar-filters { display: flex; align-items: end; flex-wrap: wrap; gap: 10px; }
.resource-calendar-field { display: flex; flex-direction: column; gap: 6px; width: 118px; min-width: 0; color: var(--hk-text, #16324a); font-size: 13px; }
.resource-calendar-field input { box-sizing: border-box; width: 100%; min-width: 0; height: 42px; padding: 8px 10px; border: 1.5px solid var(--hk-panel-border, #c9dbe9); border-radius: 10px; background: var(--hk-panel-solid, #fbfdff); color: inherit; font: inherit; }
.resource-calendar-field input:focus-visible { outline: 2px solid var(--hk-primary, #0099cc); outline-offset: 2px; }
.resource-calendar-actions { display: flex; align-items: center; gap: 8px; padding-bottom: 4px; }
.resource-calendar-navigation { display: flex; align-items: center; justify-content: space-between; gap: 10px; padding: 13px 0; }
.resource-calendar-kind { color: var(--hk-text-secondary, #526a80); font-size: 13px; }
.resource-calendar-navigation-actions { display: flex; gap: 6px; }
.resource-calendar-state { flex: 1; min-height: 0; display: flex; justify-content: center; align-items: center; flex-direction: column; gap: 12px; color: var(--hk-text-secondary, #526a80); }
.resource-calendar-day-detail { display: flex; flex-direction: column; gap: 15px; color: var(--hk-text, #16324a); font-size: 14px; }
.resource-calendar-day-detail p { margin: 0; }
.resource-calendar-detail-object { font-weight: 600; overflow-wrap: anywhere; }
.resource-calendar-detail-ranges { display: flex; flex-direction: column; gap: 7px; max-height: 260px; overflow-y: auto; }
.resource-calendar-detail-range { padding: 9px 12px; border-radius: 7px; color: #075a70; background: #e4f4f7; font-variant-numeric: tabular-nums; }
.resource-calendar-detail-actions { display: flex; gap: 10px; }
@media (max-width: 1000px) {
  .resource-calendar-workspace { grid-template-columns: minmax(240px, 280px) minmax(0, 1fr); }
}
@media (max-width: 720px) {
  .resource-calendar-workspace { display: flex; flex-direction: column; overflow-y: auto; }
  .resource-calendar-pools { flex: 0 0 360px; }
  .resource-calendar-main { flex: 0 0 auto; min-height: 720px; }
  .resource-calendar-filters { width: 100%; }
}
</style>

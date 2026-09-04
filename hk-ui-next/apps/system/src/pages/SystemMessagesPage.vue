<script lang="ts" setup>
import {computed, onMounted} from 'vue'
import {AppShell} from '@hk/ui/shell'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {formatDisplayTime, type MessageOutboxRow, showNotice} from '@hk/core'
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../components/SystemExcelActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue'
import {useSystemMessages} from '../composables/useSystemMessages'

const service = getService('system')
const {
  loading,
  resending,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  fetchMessages,
  resendMessage,
  resetFilters
} = useSystemMessages()

const failedCount = computed(() => rows.value.filter((row) => String(row.status ?? '') === '2').length)

function statusLabel(value?: string) {
  const map: Record<string, string> = {
    '0': '待发送',
    '1': '成功',
    '2': '失败',
    '3': '发送中'
  }
  return map[String(value ?? '')] || '-'
}

function statusClass(value?: string) {
  return {
    'is-pending': String(value ?? '') === '0',
    'is-active': String(value ?? '') === '1',
    'is-inactive': String(value ?? '') === '2',
    'is-sending': String(value ?? '') === '3'
  }
}

function canResend(row: MessageOutboxRow) {
  return Boolean(row.outboxId) && String(row.status ?? '') === '2'
}

async function handleSearch() {
  query.pageNum = 1
  await fetchMessages()
}

async function handleReset() {
  resetFilters()
  await fetchMessages()
}

async function handleResend(row: MessageOutboxRow) {
  if (!row.outboxId) {
    return
  }
  if (!await showNotice(`确认重新发送消息 ${row.messageId || row.outboxId} 吗？`)) {
    return
  }
  try {
    await resendMessage(row.outboxId)
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchMessages)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 消息日志`"
      description="查看消息发件箱发送状态、失败原因和重发次数，并支持对失败消息执行表驱动重发。"
  >
    <div class="message-page">
      <section class="hk-panel">
        <SystemDynamicQueryBar :loading="loading" :query="query" @reset="handleReset" @search="handleSearch">
          <template #moreActions>
            <SystemExcelActions business-type="messageLog" embedded filename="消息日志.xlsx" :has-rows="rows.length > 0"
                                :query="query" service-name="system" @imported="fetchMessages" />
          </template>
        </SystemDynamicQueryBar>
      </section>
      <section class="hk-panel">
        <div class="message-summary">
          <div>
            <p class="hk-eyebrow">消息总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
          <p class="hk-card-desc">当前页失败 {{ failedCount }}
            条。重发仅领取失败消息，同一条消息不会被多个节点重复领取。</p>
        </div>
        <p v-if="errorMessage" class="message-error">{{ errorMessage }}</p>
        <div v-if="hasRows" class="message-table-wrap system-table-layout-wrap">
          <table class="message-table system-table--managed">
            <thead>
            <tr>
              <th>发件箱ID</th>
              <th>投递标识</th>
              <th>消息ID</th>
              <th>业务类型</th>
              <th>主题</th>
              <th>消息分组</th>
              <th>通道</th>
              <th>发送类型</th>
              <th>消费模式</th>
              <th>需要消费</th>
              <th>消费状态</th>
              <th>消费时间</th>
              <th>消费错误</th>
              <th>标题</th>
              <th>状态</th>
              <th>重发次数</th>
              <th>错误信息</th>
              <SystemAuditTableColumns mode="header"/>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.outboxId || row.messageId">
              <td>{{ row.outboxId }}</td>
              <td>{{ row.deliveryId || '-' }}</td>
              <td>{{ row.messageId || '-' }}</td>
              <td>{{ row.businessType || '-' }}</td>
              <td>{{ row.topic || '-' }}</td>
              <td>{{ row.messageGroup || '-' }}</td>
              <td>{{ row.channel || '-' }}</td>
              <td>{{ row.sendType || '-' }}</td>
              <td>{{ row.consumeMode || '-' }}</td>
              <td>{{ row.consumeRequired ? '是' : '否' }}</td>
              <td>{{ row.consumeStatus || '-' }}</td>
              <td>{{ formatDisplayTime(row.consumedTime) }}</td>
              <td>{{ row.consumeErrorMessage || '-' }}</td>
              <td>{{ row.title || '-' }}</td>
              <td>
                <span :class="statusClass(row.status)" class="message-status">
                  {{ statusLabel(row.status) }}
                </span>
              </td>
              <td>{{ row.retryCount ?? 0 }}</td>
              <td>{{ row.errorMessage || '-' }}</td>
              <SystemAuditTableColumns :row="row" mode="cells"/>
              <td>
                <div class="message-row-actions">
                  <button
                      :disabled="resending || !canResend(row)"
                      class="message-link"
                      data-button-name="重发"
                      @click="handleResend(row)"
                  >
                    {{ resending ? '重发中...' : '重发' }}
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
        <div v-else-if="!loading" class="message-empty">暂无消息记录</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchMessages"
        />
      </section>
    </div>
  </AppShell>
</template>

<style scoped>
.message-page {
  display: grid;
  gap: 20px;
}

.message-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.message-field {
  display: grid;
  gap: 8px;
}

.message-field span {
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.message-field input,
.message-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  background: #ffffff;
  font-size: 14px;
}

.message-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.message-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 14px;
  background: #16a34a;
  color: #ffffff;
  cursor: pointer;
  font-weight: 700;
  text-decoration: none;
}

.message-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.message-btn--soft {
  background: #0f766e;
}

.message-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.message-error {
  margin: 0 0 16px;
  border-radius: 14px;
  padding: 12px 14px;
  background: #fef2f2;
  color: #b91c1c;
}

.message-table-wrap {
  min-height: 0;
}

.message-table {
  width: 100%;
  table-layout: fixed;
  border-collapse: separate;
  border-spacing: 0;
}

.message-table th,
.message-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  font-size: 14px;
  text-align: left;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.message-table th {
  color: #475569;
  font-weight: 700;
}

.message-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.message-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.message-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.message-status.is-pending {
  background: #fef3c7;
  color: #92400e;
}

.message-status.is-sending {
  background: #dbeafe;
  color: #1d4ed8;
}

.message-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.message-link {
  border: none;
  background: transparent;
  color: #0f766e;
  cursor: pointer;
  font-weight: 700;
  padding: 0;
}

.message-link:disabled {
  color: #94a3b8;
  cursor: not-allowed;
}

.message-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>

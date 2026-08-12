<script lang="ts" setup>
import {formatDisplayTime, type NoticeReadUserRow} from '@hk/core'

defineProps<{
  open: boolean
  loading: boolean
  title: string
  total: number
  rows: NoticeReadUserRow[]
  searchValue: string
  errorMessage: string
}>()

const emit = defineEmits<{
  close: []
  updateSearchValue: [value: string]
  query: []
  reset: []
}>()
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">Notice Readers</p>
          <h3>{{ title }} 已读用户</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="toolbar">
        <label class="field">
          <span>登录名称 / 用户名称</span>
          <input
              :value="searchValue"
              placeholder="请输入关键字"
              type="text"
              @input="emit('updateSearchValue', ($event.target as HTMLInputElement).value)"
              @keyup.enter="emit('query')"
          />
        </label>
        <div class="actions">
          <button :disabled="loading" class="btn" @click="emit('query')">{{ loading ? '查询中...' : '查询' }}</button>
          <button class="btn btn--plain" @click="emit('reset')">重置</button>
        </div>
        <p class="stat">共 <strong>{{ total }}</strong> 人已读</p>
      </div>

      <p v-if="errorMessage" class="error">{{ errorMessage }}</p>

      <div class="table-wrap">
        <table class="table">
          <thead>
          <tr>
            <th>登录名称</th>
            <th>用户名称</th>
            <th>所属部门</th>
            <th>手机号</th>
            <th>阅读时间</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="`${row.userId}-${row.readTime}`">
            <td>{{ row.userName || '-' }}</td>
            <td>{{ row.nickName || '-' }}</td>
            <td>{{ row.deptName || '-' }}</td>
            <td>{{ row.phonenumber || '-' }}</td>
            <td>{{ formatDisplayTime(row.readTime) }}</td>
          </tr>
          <tr v-if="!rows.length && !loading">
            <td class="empty" colspan="5">暂无已读用户</td>
          </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.32);
  display: grid;
  place-items: center;
  padding: 24px;
  z-index: 60;
}

.dialog-card {
  width: min(920px, 100%);
  border-radius: 28px;
  background: #fff;
  padding: 24px;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.24);
  display: grid;
  gap: 20px;
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.dialog-eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #16a34a;
  font-weight: 700;
}

.dialog-header h3 {
  margin: 0;
  font-size: 24px;
}

.dialog-close {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  font-weight: 700;
  cursor: pointer;
  background: #e2e8f0;
  color: #0f172a;
}

.toolbar {
  display: grid;
  grid-template-columns: minmax(260px, 1fr) auto auto;
  gap: 16px;
  align-items: end;
}

.field {
  display: grid;
  gap: 8px;
}

.field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.field input {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
}

.actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 14px;
  background: #16a34a;
  color: white;
  font-weight: 700;
  cursor: pointer;
}

.btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.stat {
  margin: 0;
  color: #475569;
}

.stat strong {
  color: #2563eb;
}

.error {
  margin: 0;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.table-wrap {
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
}

.table th, .table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.table th {
  color: #475569;
  font-weight: 700;
}

.empty {
  text-align: center;
  color: #64748b;
  padding: 28px 0;
}
</style>

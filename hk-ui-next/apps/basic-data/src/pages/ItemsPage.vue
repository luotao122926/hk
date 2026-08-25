<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import {formatDisplayTime, listProductGroupOptions, type ProductGroupRow, showNotice} from '@hk/core'
import ItemFormDialog from '../components/ItemFormDialog.vue'
import BasicDataPagination from '../components/BasicDataPagination.vue'
import {useItems} from '../composables/useItems'
import SystemMoreActions from '../../../system/src/components/SystemMoreActions.vue'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'

const props = withDefaults(defineProps<{
  embedded?: boolean
}>(), {
  embedded: false
})

const categoryLabels: Record<string, string> = {
  FINISHED: '成品', SEMI_FINISHED: '半成品', RAW_MATERIAL: '原材料'
}
const categoryOptions = [
  {value: '', label: '全部'},
  {value: 'FINISHED', label: '成品'},
  {value: 'SEMI_FINISHED', label: '半成品'},
  {value: 'RAW_MATERIAL', label: '原材料'}
]
const yesNoOptions = [
  {value: '', label: '全部'},
  {value: '1', label: '是'},
  {value: '0', label: '否'}
]
const statusOptions = [
  {value: '', label: '全部'},
  {value: '0', label: '启用'},
  {value: '1', label: '停用'}
]
const productGroups = ref<ProductGroupRow[]>([])
const {
  loading, saving, listError, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
  fetchItems, openCreateForm, openEditForm, submitForm, removeItem, closeForm, resetFilters
} = useItems()

async function fetchProductGroups() {
  try {
    const response = await listProductGroupOptions()
    productGroups.value = response.data || []
  } catch {
    productGroups.value = []
  }
}

async function handleSearch() {
  query.pageNum = 1;
  await fetchItems()
}

async function handleReset() {
  resetFilters();
  await fetchItems()
}

async function handleDelete(id: number, materialName: string) {
  if (await showNotice(`确认删除物料“${materialName}”吗？`)) await removeItem(id)
}

onMounted(() => Promise.all([fetchItems(), fetchProductGroups()]))
</script>

<template>
  <main :class="{'material-page--embedded is-embedded': props.embedded}" class="material-page basic-data-page">
    <header v-if="!props.embedded" class="material-page__header">
      <div><span>BASIC DATA</span>
        <h1>物料主数据</h1>
        <p>维护物料分类、计划周期与关键控制属性</p></div>
    </header>

    <section class="hk-panel material-toolbar basic-data-toolbar">
      <label class="material-field basic-data-field"><span>物料代码</span><input v-model.trim="query.materialCode" placeholder="请输入物料代码"
                                         @keyup.enter="handleSearch"/></label>
      <label class="material-field basic-data-field"><span>物料名称</span><input v-model.trim="query.materialName" placeholder="请输入物料名称"
                                         @keyup.enter="handleSearch"/></label>
      <label class="material-field basic-data-field"><span>产品组名称</span><input v-model.trim="query.productGroupName" placeholder="请输入产品组名称"
                                           @keyup.enter="handleSearch"/></label>
      <label class="material-field basic-data-field"><span>物料类别</span>
        <SystemSelectField v-model="query.materialCategory" :options="categoryOptions" placeholder="全部"/>
      </label>
      <label class="material-field basic-data-field"><span>关键物料</span>
        <SystemSelectField v-model="query.keyMaterial" :options="yesNoOptions" placeholder="全部"/>
      </label>
      <label class="material-field basic-data-field"><span>状态</span>
        <SystemSelectField v-model="query.status" :options="statusOptions" placeholder="全部"/>
      </label>
      <div class="material-actions basic-data-actions">
        <button :disabled="loading" class="material-command material-command--primary basic-data-command basic-data-command--primary" data-button-name="查询" type="button"
                @click="handleSearch">{{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="material-command material-command--primary basic-data-command basic-data-command--primary" data-button-name="新增" type="button"
                @click="openCreateForm">新增</button>
        <SystemMoreActions>
          <button data-button-name="重置" type="button" @click="handleReset">重置</button>
        </SystemMoreActions>
      </div>
    </section>

    <section class="hk-panel material-results basic-data-results">
      <div class="material-results__summary"><strong>{{ total }}</strong><span>条物料记录</span></div>
      <p v-if="listError" class="material-results__error">{{ listError }}</p>
      <div class="material-table-wrap basic-data-table-wrap">
        <table v-if="hasRows" class="material-table">
          <thead>
          <tr>
            <th>ID</th>
            <th>物料代码</th>
            <th>物料名称</th>
            <th>产品组代码</th>
            <th>产品组名称</th>
            <th>制造</th>
            <th>采购</th>
            <th>物料类别</th>
            <th>单位</th>
            <th>等级</th>
            <th>包装类型</th>
            <th>制造周期</th>
            <th>采购周期</th>
            <th>关键物料</th>
            <th>自定义规格</th>
            <th>状态</th>
            <th>创建时间</th>
            <th class="material-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.materialCode }}</td>
            <td>{{ row.materialName }}</td>
            <td>{{ row.productGroupCode }}</td>
            <td>{{ row.productGroupName }}</td>
            <td>{{ row.manufacturingEnabled === '1' ? '是' : '否' }}</td>
            <td>{{ row.purchasingEnabled === '1' ? '是' : '否' }}</td>
            <td>{{ categoryLabels[row.materialCategory] || row.materialCategory }}</td>
            <td>{{ row.unit }}</td>
            <td>{{ row.grade }}</td>
            <td>{{ row.packagingType }}</td>
            <td>{{ row.manufacturingCycle }}</td>
            <td>{{ row.purchasingCycle }}</td>
            <td><span :class="row.keyMaterial === '1' ? 'is-enabled' : 'is-disabled'"
                      class="material-status">{{ row.keyMaterial === '1' ? '是' : '否' }}</span></td>
            <td>{{ row.customSpecEnabled === '1' ? '已启用' : '未启用' }}</td>
            <td><span :class="row.status === '0' ? 'is-enabled' : 'is-disabled'"
                      class="material-status">{{ row.status === '0' ? '启用' : '停用' }}</span></td>
            <td>{{ formatDisplayTime(row.createTime) || '-' }}</td>
            <td class="system-table-operation-cell">
              <div class="material-row-actions basic-data-row-actions">
                <button type="button" @click="openEditForm(row.id || '')">编辑</button>
                <button class="is-danger" type="button" @click="handleDelete(row.id || 0, row.materialName)">删除
                </button>
              </div>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-else-if="loading" class="material-empty">正在加载物料主数据...</div>
        <div v-else class="material-empty">暂无物料主数据</div>
      </div>
      <BasicDataPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                           @change="fetchItems"/>
    </section>

    <ItemFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                    :open="formOpen" :product-groups="productGroups" :title="formTitle"
                    @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
.material-page {
  min-height: 100vh;
  padding: 24px 30px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  container-type: inline-size;
  background: #f1f5f9;
  color: #0f172a;
}

.material-page--embedded {
  width: 100%;
  height: 100%;
  min-height: 100%;
  padding: 0;
  overflow: hidden;
  background: transparent;
}

.material-page__header {
  max-width: 1440px;
  margin: 0 auto 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
}

.material-page__header span {
  color: #0284c7;
  font-size: 11px;
  font-weight: 800;
}

.material-page__header h1 {
  margin: 4px 0;
  font-size: 26px;
  letter-spacing: 0;
}

.material-page__header p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.material-toolbar, .material-results {
  width: 100%;
  min-width: 0;
  border: 1px solid #dbe4ee;
  background: #fff;
}

.material-toolbar {
  flex: 0 0 auto;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  align-items: flex-end;
  gap: 12px;
  padding: 18px;
  border-radius: 16px;
}

.material-field {
  min-width: 0;
  display: grid;
  gap: 6px;
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.material-field input {
  width: 100%;
  min-width: 0;
  height: 42px;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  padding: 0 13px;
  background: #fbfdff;
  color: #16324a;
  font-family: inherit;
  font-size: 14px;
  font-weight: 600;
  outline: none;
}

.material-field input::placeholder {
  color: #9db3c3;
  font-weight: 500;
}

.material-field input:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.material-actions {
  grid-column: -2 / -1;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  flex-wrap: wrap;
}

.material-command {
  min-width: max-content;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  padding: 0 12px;
  font-family: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
}

.material-command--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.material-command--primary:hover:not(:disabled) {
  border-color: #0ba8dd;
  background: #0ba8dd;
}

.material-command--ghost {
  background: #fff;
  color: #334155;
}

.material-command--ghost:hover:not(:disabled) {
  border-color: #0099cc;
  color: #007da8;
}

.material-command:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.material-results {
  flex: 1 1 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 18px;
  overflow: hidden;
  border-radius: 16px;
}

.material-results__summary {
  display: flex;
  align-items: baseline;
  gap: 7px;
  margin-bottom: 14px;
  color: #64748b;
  font-size: 13px;
}

.material-results__summary strong {
  color: #0f172a;
  font-size: 20px;
}

.material-results__error {
  margin: 0 0 14px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.material-table-wrap {
  flex: 1 1 auto;
  min-height: 0;
  overflow: auto;
}

.material-table {
  width: calc(100% * 17 / 8);
  min-width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.material-table th, .material-table td {
  padding: 13px 12px;
  border-bottom: 1px solid #e2e8f0;
  overflow-wrap: anywhere;
  text-align: left;
  font-size: 13px;
}

.material-table th {
  position: sticky;
  top: 0;
  z-index: 1;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.material-table__operation {
  white-space: nowrap;
}

.material-table th.system-table-operation-column,
.material-table td.system-table-operation-cell {
  position: sticky;
  right: 0;
  z-index: 3;
  background: #fff;
  border-left: 1px solid rgba(148, 163, 184, .18);
  box-shadow: -8px 0 12px -12px rgba(15, 23, 42, .5);
}

.material-table th.system-table-operation-column {
  z-index: 5;
  background: #f8fafc;
}

.material-status {
  display: inline-flex;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.material-status.is-enabled {
  background: #dcfce7;
  color: #166534;
}

.material-status.is-disabled {
  background: #f1f5f9;
  color: #64748b;
}

.material-row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.material-row-actions button {
  border: 0;
  padding: 0;
  background: transparent;
  color: #0369a1;
  font-weight: 700;
  cursor: pointer;
}

.material-row-actions button.is-danger {
  color: #dc2626;
}

.material-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}

@container (max-width: 1100px) {
  .material-toolbar {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .material-actions {
    grid-column: -2 / -1;
  }
}

@container (max-width: 720px) {
  .material-page {
    padding: 18px 12px;
  }

  .material-page--embedded {
    padding: 0;
  }

  .material-page__header {
    align-items: stretch;
    flex-direction: column;
  }

  .material-toolbar {
    grid-template-columns: 1fr;
  }

  .material-actions {
    grid-column: 1;
    width: 100%;
    justify-content: flex-end;
  }

  .material-results {
    min-height: 440px;
  }
}
</style>

<script lang="ts" setup>
import {runtimeEnv} from '@hk/config/runtime'
import {onMounted, ref} from 'vue'
import {formatDisplayTime, listProductGroupOptions, type ProductGroupRow, showNotice} from '@hk/core'
import {SystemButton, SystemRowActions} from '@hk/ui'
import ItemFormDialog from '../components/ItemFormDialog.vue'
import SystemPagination from '../../../system/src/components/SystemPagination.vue'
import {useItems} from '../composables/useItems'
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue'
import SystemExcelActions from '../../../system/src/components/SystemExcelActions.vue'

const props = withDefaults(defineProps<{
  embedded?: boolean
}>(), {
  embedded: false
})

const categoryLabels: Record<string, string> = {
  FINISHED: '成品', SEMI_FINISHED: '半成品', RAW_MATERIAL: '原材料'
}
const productGroups = ref<ProductGroupRow[]>([])
const {
  loading, saving, dialogError, rows, total, query, hasRows, formOpen, formTitle, formModel,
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
  if (await showNotice(`确认删除物料“${materialName}”吗？`)) {
    await removeItem(id)
  }
}

onMounted(() => Promise.all([fetchItems(), fetchProductGroups()]))
</script>

<template>
  <main :class="{'is-embedded': props.embedded}"
        class="material-page basic-data-page system-standard-page">
    <section class="hk-panel material-toolbar basic-data-toolbar system-standard-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.basicData" :loading="loading" :query="query"
                             @reset="handleReset" @search="handleSearch">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="openCreateForm">新增</SystemButton>
        </template>
        <template #moreActions>
          <SystemExcelActions :has-rows="hasRows" :query="query" business-type="item" embedded
                              filename="物料主数据.xlsx" service-name="basic-data" update-support
                              @imported="fetchItems"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section class="hk-panel material-results basic-data-results system-standard-results-panel">
      <div class="material-table-wrap basic-data-table-wrap system-table-layout-wrap">
        <table class="material-table">
          <thead>
          <tr>
            <th data-column-code="materialCode">物料代码</th>
            <th data-column-code="materialName">物料名称</th>
            <th data-column-code="productGroupCode">产品组代码</th>
            <th data-column-code="productGroupName">产品组名称</th>
            <th data-column-code="manufacturingEnabled">制造</th>
            <th data-column-code="purchasingEnabled">采购</th>
            <th data-column-code="materialCategory">物料类别</th>
            <th data-column-code="unit">单位</th>
            <th data-column-code="grade">等级</th>
            <th data-column-code="packagingType">包装类型</th>
            <th data-column-code="manufacturingCycle">制造周期</th>
            <th data-column-code="purchasingCycle">采购周期</th>
            <th data-column-code="keyMaterial">关键物料</th>
            <th data-column-code="customSpecEnabled">自定义规格</th>
            <th data-column-code="status">状态</th>
            <th data-column-code="createTime">创建时间</th>
            <th class="material-table__operation system-table-operation-column">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="row in rows" :key="row.id">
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
              <SystemRowActions>
                <SystemButton data-button-name="编辑" variant="ghost" @click="openEditForm(row.id || '')">编辑
                </SystemButton>
                <SystemButton data-button-name="删除" variant="danger"
                              @click="handleDelete(row.id || 0, row.materialName)">删除
                </SystemButton>
              </SystemRowActions>
            </td>
          </tr>
          </tbody>
        </table>
        <div v-if="loading" class="material-empty">正在加载物料主数据...</div>
        <div v-else-if="!hasRows" class="material-empty">暂无物料主数据</div>
      </div>
      <SystemPagination v-model:page-num="query.pageNum" v-model:page-size="query.pageSize" :total="total"
                        @change="fetchItems"/>
    </section>

    <ItemFormDialog :error-message="dialogError" :loading="saving" :model-value="formModel"
                    :open="formOpen" :product-groups="productGroups" :title="formTitle"
                    @close="closeForm" @submit="submitForm"/>
  </main>
</template>

<style scoped>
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

.material-empty {
  display: grid;
  min-height: 300px;
  place-items: center;
  color: #94a3b8;
  font-size: 14px;
}
</style>

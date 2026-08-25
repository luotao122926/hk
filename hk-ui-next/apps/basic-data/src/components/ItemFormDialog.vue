<script lang="ts" setup>
import {computed, reactive, watch} from 'vue'
import type {ItemRow, ProductGroupRow} from '@hk/core'
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue'
import BasicDataStatusSelect from './BasicDataStatusSelect.vue'
import ItemBooleanSwitch from './ItemBooleanSwitch.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  errorMessage: string
  modelValue: ItemRow
  productGroups: ProductGroupRow[]
}>()
const emit = defineEmits<{ close: []; submit: [payload: ItemRow] }>()
const localModel = reactive<ItemRow>({
  materialCode: '', materialName: '', productGroupId: undefined, productGroupCode: '', productGroupName: '',
  manufacturingEnabled: '0', purchasingEnabled: '0', materialCategory: 'FINISHED', unit: '', grade: 0,
  packagingType: '', manufacturingCycle: 0, purchasingCycle: 0, keyMaterial: '0',
  customSpecEnabled: '0', status: '0', remark: ''
})
const productGroupSelectOptions = computed(() => props.productGroups.map(productGroup => ({
  value: productGroup.id || 0,
  label: `${productGroup.productGroupName}（${productGroup.productGroupCode}）`
})))
const materialCategoryOptions = [
  {value: 'FINISHED', label: '成品'},
  {value: 'SEMI_FINISHED', label: '半成品'},
  {value: 'RAW_MATERIAL', label: '原材料'}
]

watch(
    () => props.modelValue,
    value => Object.assign(localModel, {
      id: undefined,
      materialCode: '',
      materialName: '',
      productGroupId: undefined,
      productGroupCode: '',
      productGroupName: '',
      manufacturingEnabled: '0',
      purchasingEnabled: '0',
      materialCategory: 'FINISHED',
      unit: '',
      grade: 0,
      packagingType: '',
      manufacturingCycle: 0,
      purchasingCycle: 0,
      keyMaterial: '0',
      customSpecEnabled: '0',
      status: '0',
      remark: '',
      ...value
    }),
    {immediate: true, deep: true}
)

function handleProductGroupChange(value?: string | number | Array<string | number> | null) {
  localModel.productGroupId = value == null || Array.isArray(value) ? undefined : Number(value)
  const productGroup = props.productGroups.find(option => option.id === localModel.productGroupId)
  localModel.productGroupCode = productGroup?.productGroupCode || ''
  localModel.productGroupName = productGroup?.productGroupName || ''
}

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="material-dialog-mask" role="presentation">
    <section aria-modal="true" class="material-dialog" role="dialog">
      <header class="material-dialog__header">
        <div><span>物料主数据</span>
          <h2>{{ title }}</h2></div>
        <button aria-label="关闭" class="material-dialog__close" type="button" @click="emit('close')">×</button>
      </header>
      <div class="material-dialog__body">
        <p v-if="errorMessage" class="material-dialog__error">{{ errorMessage }}</p>

        <h3 class="material-dialog__section-title">基础信息</h3>
        <div class="material-dialog__grid">
          <label><span>物料代码</span><input v-model.trim="localModel.materialCode" maxlength="64"
                                             placeholder="请输入物料代码"/></label>
          <label><span>物料名称</span><input v-model.trim="localModel.materialName" maxlength="100"
                                             placeholder="请输入物料名称"/></label>
          <label>
            <span>产品组</span>
            <SystemSelectField :model-value="localModel.productGroupId" :options="productGroupSelectOptions"
                               placeholder="请选择产品组" @update:model-value="handleProductGroupChange"/>
          </label>
          <label><span>产品组代码</span><input :value="localModel.productGroupCode" disabled/></label>
          <label>
            <span>物料类别</span>
            <SystemSelectField v-model="localModel.materialCategory" :clearable="false"
                               :options="materialCategoryOptions"/>
          </label>
          <label><span>计量单位</span><input v-model.trim="localModel.unit" maxlength="32"
                                             placeholder="例如：件、千克、米"/></label>
          <label><span>等级</span><input v-model.number="localModel.grade" min="0" step="1" type="number"/></label>
          <label><span>包装类型</span><input v-model.trim="localModel.packagingType" maxlength="64"
                                             placeholder="请输入包装类型"/></label>
        </div>

        <h3 class="material-dialog__section-title">计划属性</h3>
        <div class="material-dialog__grid">
          <label><span>制造周期</span><input v-model.number="localModel.manufacturingCycle" min="0" step="1"
                                             type="number"/></label>
          <label><span>采购周期</span><input v-model.number="localModel.purchasingCycle" min="0" step="1"
                                             type="number"/></label>
          <label><span>制造属性</span>
            <ItemBooleanSwitch v-model="localModel.manufacturingEnabled"/>
          </label>
          <label><span>采购属性</span>
            <ItemBooleanSwitch v-model="localModel.purchasingEnabled"/>
          </label>
        </div>

        <h3 class="material-dialog__section-title">控制属性</h3>
        <div class="material-dialog__grid">
          <label><span>关键物料</span>
            <ItemBooleanSwitch v-model="localModel.keyMaterial"/>
          </label>
          <label><span>自定义规格</span>
            <ItemBooleanSwitch v-model="localModel.customSpecEnabled" disabled-text="未启用" enabled-text="已启用"/>
          </label>
          <label><span>状态</span><BasicDataStatusSelect v-model="localModel.status" :include-all="false"/></label>
          <label class="material-dialog__full"><span>备注</span><textarea v-model="localModel.remark" maxlength="500"
                                                                          placeholder="请输入备注" rows="3"/></label>
        </div>
      </div>
      <footer class="material-dialog__footer">
        <button class="material-btn material-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="material-btn material-btn--primary" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.material-dialog-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 20px;
  background: rgba(15, 23, 42, .38);
}

.material-dialog {
  width: min(900px, 100%);
  max-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 70px rgba(15, 23, 42, .2);
}

.material-dialog__header, .material-dialog__footer {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
}

.material-dialog__header {
  border-bottom: 1px solid #e2e8f0;
  background: #f6fbfe;
}

.material-dialog__header span {
  color: #0284c7;
  font-size: 12px;
  font-weight: 700;
}

.material-dialog__header h2 {
  margin: 4px 0 0;
  font-size: 20px;
  letter-spacing: 0;
}

.material-dialog__close {
  width: 34px;
  height: 34px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: #fff;
  color: #475569;
  font-size: 22px;
  cursor: pointer;
}

.material-dialog__body {
  min-height: 0;
  overflow-y: auto;
  padding: 22px 24px;
}

.material-dialog__section-title {
  margin: 4px 0 14px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e2e8f0;
  color: #0369a1;
  font-size: 14px;
  letter-spacing: 0;
}

.material-dialog__section-title:not(:first-of-type) {
  margin-top: 24px;
}

.material-dialog__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.material-dialog__grid label {
  display: grid;
  align-content: start;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  font-weight: 700;
}

.material-dialog__grid input, .material-dialog__grid select, .material-dialog__grid textarea {
  width: 100%;
  min-height: 42px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 9px 12px;
  background: #fff;
  color: #0f172a;
  font: inherit;
  font-weight: 500;
  outline: none;
}

.material-dialog__grid input:focus, .material-dialog__grid select:focus, .material-dialog__grid textarea:focus {
  border-color: #0284c7;
  box-shadow: 0 0 0 3px rgba(2, 132, 199, .12);
}

.material-dialog__grid input:disabled {
  background: #f8fafc;
  color: #64748b;
}

.material-dialog__full {
  grid-column: 1 / -1;
}

.material-dialog__error {
  margin: 0 0 16px;
  padding: 10px 12px;
  border: 1px solid #fecdd3;
  border-radius: 6px;
  background: #fff1f2;
  color: #be123c;
  font-size: 13px;
}

.material-dialog__footer {
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

.material-btn {
  min-height: 38px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 16px;
  font-weight: 700;
  cursor: pointer;
}

.material-btn--ghost {
  background: #fff;
  color: #334155;
}

.material-btn--primary {
  border-color: #0284c7;
  background: #0284c7;
  color: #fff;
}

.material-btn:disabled {
  cursor: not-allowed;
  opacity: .6;
}

@media (max-width: 640px) {
  .material-dialog__grid {
    grid-template-columns: 1fr;
  }

  .material-dialog__full {
    grid-column: auto;
  }
}
</style>

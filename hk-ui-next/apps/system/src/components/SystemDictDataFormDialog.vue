<script lang="ts" setup>
import {reactive, watch} from 'vue'
import type {DictDataRow, DictTypeRow} from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  title: string
  modelValue: DictDataRow
  typeOptions: DictTypeRow[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: DictDataRow]
}>()

const localModel = reactive<DictDataRow>({
  dictCode: undefined,
  dictSort: 0,
  dictLabel: '',
  dictValue: '',
  dictType: '',
  cssClass: '',
  listClass: 'default',
  isDefault: 'N',
  status: '0',
  remark: ''
})

watch(
    () => props.modelValue,
    (value) => {
      Object.assign(localModel, {
        dictCode: undefined,
        dictSort: 0,
        dictLabel: '',
        dictValue: '',
        dictType: '',
        cssClass: '',
        listClass: 'default',
        isDefault: 'N',
        status: '0',
        remark: '',
        ...value
      })
    },
    {immediate: true, deep: true}
)

function handleSubmit() {
  emit('submit', {...localModel})
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-card">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">字典数据</p>
          <h3>{{ title }}</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>
      <div class="dialog-grid">
        <label class="dialog-field">
          <span>字典类型</span>
          <select v-model="localModel.dictType">
            <option v-for="option in typeOptions" :key="option.dictId" :value="option.dictType">
              {{ option.dictName }} ({{ option.dictType }})
            </option>
          </select>
        </label>
        <label class="dialog-field">
          <span>数据标签</span>
          <input v-model="localModel.dictLabel" placeholder="请输入数据标签" type="text"/>
        </label>
        <label class="dialog-field">
          <span>数据键值</span>
          <input v-model="localModel.dictValue" placeholder="请输入数据键值" type="text"/>
        </label>
        <label class="dialog-field">
          <span>数据排序</span>
          <input v-model.number="localModel.dictSort" min="0" type="number"/>
        </label>
        <label class="dialog-field">
          <span>回显样式</span>
          <select v-model="localModel.listClass">
            <option value="default">default</option>
            <option value="primary">primary</option>
            <option value="success">success</option>
            <option value="info">info</option>
            <option value="warning">warning</option>
            <option value="danger">danger</option>
          </select>
        </label>
        <label class="dialog-field">
          <span>样式类</span>
          <input v-model="localModel.cssClass" placeholder="请输入样式类" type="text"/>
        </label>
        <label class="dialog-field">
          <span>默认值</span>
          <select v-model="localModel.isDefault">
            <option value="Y">是</option>
            <option value="N">否</option>
          </select>
        </label>
        <label class="dialog-field">
          <span>状态</span>
          <select v-model="localModel.status">
            <option value="0">启用</option>
            <option value="1">停用</option>
          </select>
        </label>
        <label class="dialog-field dialog-field--full">
          <span>备注</span>
          <textarea v-model="localModel.remark" placeholder="请输入备注" rows="3"/>
        </label>
      </div>
      <footer class="dialog-footer">
        <button class="dialog-btn dialog-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button :disabled="loading" class="dialog-btn" type="button" @click="handleSubmit">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </footer>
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
  z-index: 50;
}

.dialog-card {
  width: min(860px, 100%);
  border-radius: 28px;
  background: #fff;
  padding: 24px;
  box-shadow: 0 28px 80px rgba(15, 23, 42, 0.24);
  display: grid;
  gap: 20px;
}

.dialog-header, .dialog-footer {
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

.dialog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.dialog-field {
  display: grid;
  gap: 8px;
}

.dialog-field--full {
  grid-column: 1 / -1;
}

.dialog-field span {
  font-size: 13px;
  font-weight: 700;
  color: #334155;
}

.dialog-field input, .dialog-field select, .dialog-field textarea {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  font-family: inherit;
}

.dialog-btn, .dialog-close {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  font-weight: 700;
  cursor: pointer;
}

.dialog-btn {
  background: #16a34a;
  color: white;
}

.dialog-btn--ghost, .dialog-close {
  background: #e2e8f0;
  color: #0f172a;
}
</style>

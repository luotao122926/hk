<script lang="ts" setup>
import SystemPagedSelectField from './SystemPagedSelectField.vue'
import SystemSelectField from './SystemSelectField.vue'
import SystemButton from './SystemButton.vue'
import SystemDialog from './SystemDialog.vue'

import {reactive, watch} from 'vue'
import type {BtnRow, PageRow} from '@hk/core'

const props = defineProps<{
  open: boolean;
  loading: boolean;
  title: string;
  modelValue: BtnRow;
  pages: PageRow[];
  pagesHasMore?: boolean;
  pagesLoadingMore?: boolean
}>()
const emit = defineEmits<{ close: []; submit: [payload: BtnRow]; 'load-more-pages': [] }>()
const form = reactive<BtnRow>({pageId: '', btnName: '', orderNum: 0, status: '0', remark: ''})

watch(
    () => props.modelValue,
    (value) => Object.assign(form, {pageId: '', btnName: '', orderNum: 0, status: '0', remark: '', ...value}),
    {immediate: true, deep: true}
)
</script>

<template>
  <SystemDialog :loading="loading" :open="open" :title="title" eyebrow="按钮管理"
                @close="emit('close')" @submit="emit('submit', { ...form })">
      <div class="system-dialog-grid">
        <label class="system-dialog-field system-dialog-field--full">
          <span>绑定页面</span>
          <SystemPagedSelectField v-model="form.pageId" :has-more="pagesHasMore" :loading-more="pagesLoadingMore" :options="pages"
                                  option-label="pageName" option-value="pageId" placeholder="请选择"
                                  @load-more="emit('load-more-pages')"/>
        </label>
        <label class="system-dialog-field">
          <span>按钮名称</span>
          <input v-model="form.btnName"/>
        </label>
        <label class="system-dialog-field">
          <span>显示顺序</span>
          <input v-model.number="form.orderNum" min="0" type="number"/>
        </label>
        <label class="system-dialog-field">
          <span>状态</span>
          <SystemSelectField v-model="form.status" :options="[{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                             placeholder="请选择"/>
        </label>
        <label class="system-dialog-field system-dialog-field--full">
          <span>备注</span>
          <textarea v-model="form.remark" rows="3"/>
        </label>
      </div>
      <template #footer="{close, submit}">
        <SystemButton size="dialog" variant="ghost" @click="close">取消</SystemButton>
        <SystemButton :disabled="loading" size="dialog" variant="primary" @click="submit">
          {{ loading ? '保存中...' : '保存' }}
        </SystemButton>
      </template>
  </SystemDialog>
</template>

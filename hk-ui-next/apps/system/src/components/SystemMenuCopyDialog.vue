<script lang="ts" setup>
import {computed, ref, watch} from 'vue'
import type {SystemModuleRow} from '@hk/core'
import SystemSelectField from './SystemSelectField.vue'

const props = defineProps<{
  open: boolean
  loading: boolean
  errorMessage: string
  menuName: string
  sourceSystemId: string | number
  systems: SystemModuleRow[]
}>()

const emit = defineEmits<{
  close: []
  submit: [targetSystemId: string | number]
}>()

const targetSystemId = ref<string | number>('')
const sourceSystemName = computed(() => props.systems.find(
    (system) => String(system.systemId) === String(props.sourceSystemId)
)?.systemName || '-')
const targetSystems = computed(() => props.systems.filter(
    (system) => String(system.systemId) !== String(props.sourceSystemId)
))

watch(() => props.open, (open) => {
  if (open) {
    targetSystemId.value = ''
  }
})

function handleSubmit() {
  if (targetSystemId.value !== '') {
    emit('submit', targetSystemId.value)
  }
}
</script>

<template>
  <div v-if="open" class="dialog-mask system-dialog-mask" @click.self="emit('close')">
    <section aria-modal="true" class="dialog-card menu-copy-dialog" role="dialog">
      <header class="dialog-header">
        <div>
          <p class="dialog-eyebrow">菜单管理</p>
          <h3>复制菜单关联</h3>
        </div>
        <button class="dialog-close" type="button" @click="emit('close')">关闭</button>
      </header>

      <div class="dialog-grid dialog-grid--single">
        <p v-if="errorMessage" class="system-dialog-error">{{ errorMessage }}</p>
        <label class="dialog-field">
          <span>来源菜单</span>
          <input :value="menuName" class="system-input" disabled type="text"/>
        </label>
        <label class="dialog-field">
          <span>来源系统</span>
          <input :value="sourceSystemName" class="system-input" disabled type="text"/>
        </label>
        <label class="dialog-field">
          <span>目标系统</span>
          <SystemSelectField
              v-model="targetSystemId"
              :clearable="true"
              :options="targetSystems"
              option-label="systemName"
              option-value="systemId"
              placeholder="请选择目标系统"
          />
        </label>
        <p v-if="targetSystems.length === 0" class="menu-copy-dialog__empty">暂无可复制的目标系统</p>
      </div>

      <footer class="dialog-footer">
        <button class="dialog-btn dialog-btn--ghost" type="button" @click="emit('close')">取消</button>
        <button
            :disabled="loading || targetSystemId === ''"
            class="dialog-btn"
            type="button"
            @click="handleSubmit"
        >
          {{ loading ? '复制中...' : '确定复制' }}
        </button>
      </footer>
    </section>
  </div>
</template>

<style scoped>
.menu-copy-dialog {
  width: min(560px, 100%);
  padding: 0;
}

.dialog-grid {
  padding: 22px 26px;
}

.menu-copy-dialog__empty {
  margin: 0;
  padding: 10px 12px;
  border-radius: 10px;
  background: #eef7fd;
  color: #38566d;
  font-size: 13px;
  font-weight: 600;
  text-align: center;
}
</style>

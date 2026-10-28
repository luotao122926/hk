<script lang="ts" setup>
import {computed, shallowRef} from 'vue'
import type {LabelValue} from '@hk/core'
import type {WorkflowStartDefinition} from '../utils/workflow-start-catalog'
import WorkflowDefinitionIcon from './WorkflowDefinitionIcon.vue'

const props = defineProps<{
  definitions: WorkflowStartDefinition[];
  types: readonly LabelValue<string>[];
  loading: boolean;
  showBusinessType: boolean;
  showDefinitionName: boolean
}>()
defineEmits<{ open: [definition: WorkflowStartDefinition] }>()
const activeType = shallowRef('')
const keyword = shallowRef('')

function typeLabel(code: string) {
  return props.types.find(type => type.value === code)?.label || code || '其他'
}

const categories = computed(() => [...new Set(props.definitions.map(item => item.businessType))].map(code => ({
  code,
  label: typeLabel(code)
})))
const groups = computed(() => {
  const search = keyword.value.trim().toLocaleLowerCase()
  const items = props.definitions.filter(item => (!props.showBusinessType || !activeType.value || item.businessType === activeType.value)
      && (!search || (props.showDefinitionName && item.definitionName.toLocaleLowerCase().includes(search)) || (props.showBusinessType && typeLabel(item.businessType).toLocaleLowerCase().includes(search))))
  if (!props.showBusinessType) {
    return items.length ? [{code: '', label: '流程', items}] : []
  }
  return categories.value.map(category => ({
    ...category,
    items: items.filter(item => item.businessType === category.code)
  })).filter(group => group.items.length)
})
</script>
<template>
  <div class="workflow-start-catalog">
    <div class="workflow-start-catalog__toolbar">
      <div v-if="showBusinessType" aria-label="业务类型" class="workflow-start-categories" role="tablist">
        <button :aria-selected="!activeType" :class="{'is-active': !activeType}" class="workflow-start-category"
                role="tab" @click="activeType = ''">全部
        </button>
        <button v-for="type in categories" :key="type.code" :aria-selected="activeType === type.code"
                :class="{'is-active': activeType === type.code}" class="workflow-start-category" role="tab"
                @click="activeType = type.code">{{ type.label }}
        </button>
      </div>
      <label class="workflow-start-search">
        <svg aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24">
          <circle cx="10" cy="10" r="7"/>
          <path d="m15 15 6 6"/>
        </svg>
        <input v-model="keyword" aria-label="搜索流程" class="workflow-input"
               placeholder="搜索流程名称或业务类型"></label>
    </div>
    <div :aria-busy="loading" class="workflow-start-catalog__body">
      <div v-if="loading" class="workflow-empty">加载流程中...</div>
      <template v-else>
        <section v-for="group in groups" :key="group.code" class="workflow-start-group">
          <h2>{{ group.label }}</h2>
          <div class="workflow-start-cards">
            <button v-for="definition in group.items" :key="definition.key" class="workflow-start-card"
                    data-button-access-ignore="true"
                    type="button" @click="$emit('open', definition)">
              <WorkflowDefinitionIcon :value="definition.icon"/>
              <span>{{ showDefinitionName ? definition.definitionName : '流程申请' }}</span></button>
          </div>
        </section>
        <div v-if="!groups.length" class="workflow-empty">{{
            keyword ? '没有匹配的流程' : '暂无可发起的已发布流程'
          }}
        </div>
      </template>
    </div>
  </div>
</template>
<style scoped>
.workflow-start-catalog {
  display: flex;
  flex-direction: column;
  flex: 1 1 0;
  min-height: 0;
  min-width: 0;
}

.workflow-start-catalog__toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 18px;
  border-bottom: 1px solid var(--theme-border, #e2e9ef);
  flex: 0 0 auto;
}

.workflow-start-categories {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.workflow-start-category {
  border: 0;
  border-radius: 6px;
  padding: 7px 12px;
  background: transparent;
  color: var(--theme-text-secondary, #61758a);
  font: inherit;
  font-size: 13px;
  cursor: pointer;
}

.workflow-start-category.is-active {
  background: color-mix(in srgb, var(--hk-primary, #07877b) 10%, transparent);
  color: var(--hk-primary, #07877b);
  font-weight: 600;
}

.workflow-start-search {
  position: relative;
  width: min(280px, 100%);
  margin-left: auto;
}

.workflow-start-search svg {
  position: absolute;
  top: 50%;
  left: 12px;
  width: 16px;
  height: 16px;
  transform: translateY(-50%);
  color: #8293a3;
  pointer-events: none;
}

.workflow-start-search .workflow-input {
  padding-left: 36px;
  width: 100%;
}

.workflow-start-catalog__body {
  flex: 1 1 0;
  min-height: 0;
  overflow: auto;
  padding: 20px 18px;
}

.workflow-start-group {
  margin: 0 0 26px;
}

.workflow-start-group h2 {
  margin: 0 0 12px;
  color: var(--theme-text-secondary, #62788c);
  font-size: 13px;
  font-weight: 600;
}

.workflow-start-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px;
}

.workflow-start-card {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 68px;
  padding: 14px 16px;
  border: 1px solid var(--theme-border, #d9e3eb);
  border-radius: 7px;
  background: var(--theme-panel-bg, #fff);
  color: var(--theme-text, #294756);
  font: inherit;
  font-size: 14px;
  font-weight: 600;
  text-align: left;
  cursor: pointer;
  transition: border-color .15s, background-color .15s;
}

.workflow-start-card span {
  overflow-wrap: anywhere;
  min-width: 0;
}

.workflow-start-card:hover {
  border-color: var(--hk-primary, #07877b);
  background: color-mix(in srgb, var(--hk-primary, #07877b) 4%, var(--theme-panel-bg, #fff));
}

.workflow-start-card:focus-visible, .workflow-start-category:focus-visible {
  outline: 2px solid var(--hk-primary, #07877b);
  outline-offset: 2px;
}

@media (max-width: 600px) {
  .workflow-start-catalog__toolbar, .workflow-start-catalog__body {
    padding: 12px;
  }

  .workflow-start-search {
    width: 100%;
  }

  .workflow-start-cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
  }

  .workflow-start-card {
    padding: 12px 10px;
    gap: 8px;
    font-size: 13px;
  }
}
</style>

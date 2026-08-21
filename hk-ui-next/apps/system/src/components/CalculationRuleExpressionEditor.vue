<script lang="ts" setup>
import {nextTick, useTemplateRef} from 'vue'

const expression = defineModel<string>({required: true})
defineProps<{
  variables: string[]
  validating: boolean
  validationMessage: string
}>()
const emit = defineEmits<{ validate: [] }>()

const editorRef = useTemplateRef<HTMLTextAreaElement>('editor')
const functions = [
  {label: 'round', value: 'round(, 2)'},
  {label: 'min', value: 'min(, )'},
  {label: 'max', value: 'max(, )'},
  {label: 'abs', value: 'abs()'}
]

async function insertText(text: string) {
  const editor = editorRef.value
  const start = editor?.selectionStart ?? expression.value.length
  const end = editor?.selectionEnd ?? expression.value.length
  expression.value = `${expression.value.slice(0, start)}${text}${expression.value.slice(end)}`
  await nextTick()
  editorRef.value?.focus()
  editorRef.value?.setSelectionRange(start + text.length, start + text.length)
}
</script>

<template>
  <section class="rule-expression">
    <header class="rule-expression__header">
      <h3>计算公式</h3>
      <button :disabled="validating" class="rule-expression__validate" type="button" @click="emit('validate')">
        {{ validating ? '校验中...' : '校验公式' }}
      </button>
    </header>
    <div class="rule-expression__tokens">
      <button v-for="variable in variables" :key="variable" :title="`插入变量 ${variable}`" type="button"
              @click="insertText(variable)">{{ variable }}
      </button>
      <button v-for="item in functions" :key="item.label" :title="`插入函数 ${item.label}`" class="is-function"
              type="button" @click="insertText(item.value)">{{ item.label }}
      </button>
    </div>
    <textarea ref="editor" v-model="expression" placeholder="quantity * unitPrice" rows="4"/>
    <p v-if="validationMessage" class="rule-expression__success">{{ validationMessage }}</p>
  </section>
</template>

<style scoped>
.rule-expression {
  display: grid;
  gap: 11px;
}

.rule-expression__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.rule-expression__header h3 {
  margin: 0;
  color: #24455f;
  font-size: 15px;
}

.rule-expression__validate {
  min-height: 34px;
  border: 1px solid #8bcce8;
  border-radius: 8px;
  padding: 0 12px;
  background: #eef9fe;
  color: #027ca8;
  font-weight: 700;
  cursor: pointer;
}

.rule-expression__validate:disabled {
  cursor: not-allowed;
  opacity: .6;
}

.rule-expression__tokens {
  display: flex;
  gap: 7px;
  flex-wrap: wrap;
}

.rule-expression__tokens button {
  border: 1px solid #b7d9e9;
  border-radius: 6px;
  padding: 5px 9px;
  background: #f7fcff;
  color: #176989;
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 12px;
  cursor: pointer;
}

.rule-expression__tokens button.is-function {
  border-color: #c9d5e1;
  background: #f7f9fb;
  color: #526d81;
}

.rule-expression textarea {
  width: 100%;
  min-height: 106px;
  box-sizing: border-box;
  border: 1.5px solid #c9dbe9;
  border-radius: 10px;
  padding: 12px 14px;
  background: #fbfdff;
  color: #16324a;
  font-family: ui-monospace, SFMono-Regular, Consolas, monospace;
  font-size: 14px;
  line-height: 1.65;
  outline: none;
  resize: vertical;
}

.rule-expression textarea:focus {
  border-color: #0099cc;
  box-shadow: 0 0 0 3px rgba(0, 153, 204, .11);
}

.rule-expression__success {
  margin: 0;
  color: #168052;
  font-size: 13px;
  font-weight: 700;
}
</style>

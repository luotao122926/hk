<script lang="ts" setup>
import {shallowRef, useTemplateRef} from 'vue'
import {
  exportCommonExcelData,
  exportCommonExcelTemplate,
  importCommonExcelData,
  showWarn,
  type ExcelExportScope,
  type ExcelServiceName
} from '@hk/core'
import SystemMoreActions from './SystemMoreActions.vue'

const props = withDefaults(defineProps<{
  serviceName: ExcelServiceName
  businessType: string
  query: object
  filename: string
  hasRows?: boolean
  updateSupport?: boolean
  ignorePermission?: boolean
  embedded?: boolean
}>(), {
  hasRows: false,
  updateSupport: false,
  ignorePermission: false,
  embedded: false
})

const emit = defineEmits<{
  imported: []
}>()

defineSlots<{
  default(): unknown
}>()

const exportingScope = shallowRef<ExcelExportScope | null>(null)
const exportingTemplate = shallowRef(false)
const importing = shallowRef(false)
const fileInput = useTemplateRef<HTMLInputElement>('fileInput')

function accessIgnoreValue() {
  return props.ignorePermission ? 'true' : undefined
}

async function handleExport(scope: ExcelExportScope) {
  if (exportingScope.value || exportingTemplate.value || importing.value) return
  exportingScope.value = scope
  try {
    await exportCommonExcelData(props.serviceName, props.businessType, props.query, props.filename, scope)
  } catch (error) {
    console.error(error)
  } finally {
    exportingScope.value = null
  }
}

async function handleExportTemplate() {
  if (exportingScope.value || exportingTemplate.value || importing.value) return
  exportingTemplate.value = true
  try {
    await exportCommonExcelTemplate(
        props.serviceName,
        props.businessType,
        props.filename.replace(/\.xlsx$/i, '-模板.xlsx')
    )
  } catch (error) {
    console.error(error)
  } finally {
    exportingTemplate.value = false
  }
}

function chooseImportFile() {
  if (importing.value) return
  fileInput.value?.click()
}

async function handleImportFile(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file || importing.value) return
  if (!/\.(xlsx|xls)$/i.test(file.name)) {
    await showWarn('请选择 .xls 或 .xlsx 格式的 Excel 文件')
    return
  }

  importing.value = true
  try {
    const response = await importCommonExcelData(
        props.serviceName,
        props.businessType,
        file,
        props.updateSupport
    )
    emit('imported')
    await showWarn(response.data?.message || response.msg || '导入完成', {title: '导入结果', confirmText: '确认'})
  } catch (error) {
    console.error(error)
  } finally {
    importing.value = false
  }
}
</script>

<template>
  <span :class="{'system-excel-actions--embedded': embedded}" class="system-excel-actions">
    <SystemMoreActions v-if="!embedded">
      <slot/>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
          data-button-name="导出当前"
          type="button"
          @click="handleExport('CURRENT')"
      >
        {{ exportingScope === 'CURRENT' ? '导出中...' : '导出当前' }}
      </button>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
          data-button-name="导出全部"
          type="button"
          @click="handleExport('ALL')"
      >
        {{ exportingScope === 'ALL' ? '导出中...' : '导出全部' }}
      </button>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="exportingScope !== null || exportingTemplate || importing"
          data-button-name="导出模板"
          type="button"
          @click="handleExportTemplate"
      >
        {{ exportingTemplate ? '导出中...' : '导出模板' }}
      </button>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="exportingScope !== null || exportingTemplate || importing"
          data-button-name="导入"
          type="button"
          @click.stop="chooseImportFile"
      >
        {{ importing ? '导入中...' : '导入' }}
      </button>
    </SystemMoreActions>
    <template v-else>
      <slot/>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
          data-button-name="导出当前"
          type="button"
          @click="handleExport('CURRENT')"
      >
        {{ exportingScope === 'CURRENT' ? '导出中...' : '导出当前' }}
      </button>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
          data-button-name="导出全部"
          type="button"
          @click="handleExport('ALL')"
      >
        {{ exportingScope === 'ALL' ? '导出中...' : '导出全部' }}
      </button>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="exportingScope !== null || exportingTemplate || importing"
          data-button-name="导出模板"
          type="button"
          @click="handleExportTemplate"
      >
        {{ exportingTemplate ? '导出中...' : '导出模板' }}
      </button>
      <button
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="exportingScope !== null || exportingTemplate || importing"
          data-button-name="导入"
          type="button"
          @click.stop="chooseImportFile"
      >
        {{ importing ? '导入中...' : '导入' }}
      </button>
    </template>
    <input
        ref="fileInput"
        accept=".xls,.xlsx,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        class="system-excel-actions__file"
        type="file"
        @change="handleImportFile"
    />
  </span>
</template>

<style scoped>
.system-excel-actions {
  display: inline-flex;
  flex: 0 0 auto;
}

.system-excel-actions--embedded {
  display: contents;
}

.system-excel-actions__file {
  display: none;
}
</style>

<script lang="ts" setup>
import {shallowRef, useTemplateRef} from 'vue'
import {
  type ExcelExportScope,
  type ExcelServiceName,
  exportCommonExcelData,
  exportCommonExcelTemplate,
  importCommonExcelData,
  showWarn
} from '@hk/core'
import SystemButton from './SystemButton.vue'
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
const exportMenuOpen = shallowRef(false)
const fileInput = useTemplateRef<HTMLInputElement>('fileInput')

function accessIgnoreValue() {
  return props.ignorePermission ? 'true' : undefined
}

async function handleExport(scope: ExcelExportScope) {
  if (exportingScope.value || exportingTemplate.value || importing.value) {
    return
  }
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
  if (exportingScope.value || exportingTemplate.value || importing.value) {
    return
  }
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
  if (importing.value) {
    return
  }
  fileInput.value?.click()
}

function closeExportMenu(event: FocusEvent) {
  const currentTarget = event.currentTarget as HTMLElement
  if (event.relatedTarget instanceof Node && currentTarget.contains(event.relatedTarget)) {
    return
  }
  exportMenuOpen.value = false
}

async function handleImportFile(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file || importing.value) {
    return
  }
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
      <span
          :data-button-access-ignore="accessIgnoreValue()"
          class="system-excel-actions__export-group"
          data-button-name="导出当前|导出全部|导出模板"
          @focusin="exportMenuOpen = true"
          @focusout="closeExportMenu"
          @mouseenter="exportMenuOpen = true"
          @mouseleave="exportMenuOpen = false"
      >
        <SystemButton
            :aria-expanded="exportMenuOpen"
            :data-button-access-ignore="accessIgnoreValue()"
            aria-haspopup="menu"
            class="system-excel-actions__export-trigger"
            data-button-name="导出当前|导出全部|导出模板"
            type="button"
            variant="secondary"
            @click.stop
        >
          <span>导出</span>
          <span aria-hidden="true" class="system-excel-actions__chevron">&lt;</span>
        </SystemButton>
        <span class="system-excel-actions__export-menu" role="menu">
          <SystemButton
              :data-button-access-ignore="accessIgnoreValue()"
              :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
              class="system-excel-actions__menu-item"
              data-button-name="导出当前"
              role="menuitem"
              type="button"
              variant="ghost"
              @click="handleExport('CURRENT')"
          >
            {{ exportingScope === 'CURRENT' ? '导出中...' : '导出当前' }}
          </SystemButton>
          <SystemButton
              :data-button-access-ignore="accessIgnoreValue()"
              :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
              class="system-excel-actions__menu-item"
              data-button-name="导出全部"
              role="menuitem"
              type="button"
              variant="ghost"
              @click="handleExport('ALL')"
          >
            {{ exportingScope === 'ALL' ? '导出中...' : '导出全部' }}
          </SystemButton>
          <SystemButton
              :data-button-access-ignore="accessIgnoreValue()"
              :disabled="exportingScope !== null || exportingTemplate || importing"
              class="system-excel-actions__menu-item"
              data-button-name="导出模板"
              role="menuitem"
              type="button"
              variant="ghost"
              @click="handleExportTemplate"
          >
            {{ exportingTemplate ? '导出中...' : '导出模板' }}
          </SystemButton>
        </span>
      </span>
      <SystemButton
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="exportingScope !== null || exportingTemplate || importing"
          class="system-excel-actions__import-trigger"
          data-button-name="导入"
          type="button"
          variant="secondary"
          @click.stop="chooseImportFile"
      >
        {{ importing ? '导入中...' : '导入' }}
      </SystemButton>
    </SystemMoreActions>
    <template v-else>
      <slot/>
      <span
          :data-button-access-ignore="accessIgnoreValue()"
          class="system-excel-actions__export-group"
          data-button-name="导出当前|导出全部|导出模板"
          @focusin="exportMenuOpen = true"
          @focusout="closeExportMenu"
          @mouseenter="exportMenuOpen = true"
          @mouseleave="exportMenuOpen = false"
      >
        <SystemButton
            :aria-expanded="exportMenuOpen"
            :data-button-access-ignore="accessIgnoreValue()"
            aria-haspopup="menu"
            class="system-excel-actions__export-trigger"
            data-button-name="导出当前|导出全部|导出模板"
            type="button"
            variant="secondary"
            @click.stop
        >
          <span>导出</span>
          <span aria-hidden="true" class="system-excel-actions__chevron">&lt;</span>
        </SystemButton>
        <span class="system-excel-actions__export-menu" role="menu">
          <SystemButton
              :data-button-access-ignore="accessIgnoreValue()"
              :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
              class="system-excel-actions__menu-item"
              data-button-name="导出当前"
              role="menuitem"
              type="button"
              variant="ghost"
              @click="handleExport('CURRENT')"
          >
            {{ exportingScope === 'CURRENT' ? '导出中...' : '导出当前' }}
          </SystemButton>
          <SystemButton
              :data-button-access-ignore="accessIgnoreValue()"
              :disabled="!hasRows || exportingScope !== null || exportingTemplate || importing"
              class="system-excel-actions__menu-item"
              data-button-name="导出全部"
              role="menuitem"
              type="button"
              variant="ghost"
              @click="handleExport('ALL')"
          >
            {{ exportingScope === 'ALL' ? '导出中...' : '导出全部' }}
          </SystemButton>
          <SystemButton
              :data-button-access-ignore="accessIgnoreValue()"
              :disabled="exportingScope !== null || exportingTemplate || importing"
              class="system-excel-actions__menu-item"
              data-button-name="导出模板"
              role="menuitem"
              type="button"
              variant="ghost"
              @click="handleExportTemplate"
          >
            {{ exportingTemplate ? '导出中...' : '导出模板' }}
          </SystemButton>
        </span>
      </span>
      <SystemButton
          :data-button-access-ignore="accessIgnoreValue()"
          :disabled="exportingScope !== null || exportingTemplate || importing"
          class="system-excel-actions__import-trigger"
          data-button-name="导入"
          type="button"
          variant="secondary"
          @click.stop="chooseImportFile"
      >
        {{ importing ? '导入中...' : '导入' }}
      </SystemButton>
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

.system-excel-actions__export-group {
  position: relative;
  display: block;
}

.system-excel-actions__export-trigger {
  justify-content: space-between !important;
  gap: 16px;
}

.system-excel-actions__import-trigger {
  min-width: 72px;
}

.system-excel-actions__chevron {
  color: #94a3b8;
  font-size: 16px;
  line-height: 1;
}

.system-excel-actions__export-menu {
  position: absolute;
  right: calc(100% + 6px);
  top: -5px;
  z-index: 1;
  min-width: 136px;
  display: none;
  gap: 2px;
  padding: 5px;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.16);
}

.system-excel-actions__export-menu :deep(.system-btn) {
  width: 100%;
  min-width: 126px;
  justify-content: flex-start;
  /* 导出子项属于更多操作菜单，统一使用无阴影的扁平按钮。 */
  box-shadow: none !important;
}

.system-excel-actions__menu-item {
  padding-inline: 10px !important;
}

.system-excel-actions__export-menu::after {
  content: '';
  position: absolute;
  top: 0;
  right: -7px;
  width: 7px;
  height: 100%;
}

.system-excel-actions__export-group:hover .system-excel-actions__export-menu,
.system-excel-actions__export-group:focus-within .system-excel-actions__export-menu {
  display: grid;
}

.system-excel-actions__file {
  display: none;
}
</style>

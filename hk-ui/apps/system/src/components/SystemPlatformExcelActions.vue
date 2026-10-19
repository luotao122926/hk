<script lang="ts" setup>
import type {ExcelServiceName} from '@hk/core'
import SystemExcelActions from './SystemExcelActions.vue'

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

/**
 * 系统平台的页面层特殊规则：系统管理菜单下仅用户管理保留导入导出。
 * 标准组件本身不感知平台，业务平台复用页面时仍完整显示。
 */
function isVisibleInSystemPlatform() {
  const configuredOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'
  const systemPath = (() => {
    try {
      return new URL(configuredOrigin, window.location.origin).pathname.replace(/\/+$/, '') || '/'
    } catch {
      return String(configuredOrigin).split('?')[0].replace(/\/+$/, '') || '/'
    }
  })()
  const currentPath = window.location.pathname.replace(/\/+$/, '') || '/'
  const isSystemPlatform = currentPath === systemPath || currentPath.startsWith(`${systemPath}/`)
  return !isSystemPlatform || props.businessType === 'user'
}
</script>

<template>
  <SystemExcelActions
      v-if="isVisibleInSystemPlatform()"
      :business-type="businessType"
      :embedded="embedded"
      :filename="filename"
      :has-rows="hasRows"
      :ignore-permission="ignorePermission"
      :query="query"
      :service-name="serviceName"
      :update-support="updateSupport"
      @imported="emit('imported')"
  >
    <slot/>
  </SystemExcelActions>
</template>

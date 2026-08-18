import {computed, inject, ref, watch, type Ref} from 'vue'
import {SYSTEM_PAGE_ACCESS_KEY} from './systemPageAccess'
import {
  SYSTEM_BASE_QUERY_FIELDS,
  type SystemQueryFieldDefinition
} from '../types/systemDynamicQuery'

function isEmptyQueryValue(value: unknown) {
  return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0)
}

export function useSystemDynamicQuery<T extends Record<string, unknown>>(
    query: T,
    fields: Ref<SystemQueryFieldDefinition<T>[]> | SystemQueryFieldDefinition<T>[]
) {
  const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY, undefined)
  const definitions = computed(() => Array.isArray(fields) ? fields : fields.value)
  const permissionReady = computed(() => !pageAccess || pageAccess.value.loaded || pageAccess.value.unrestricted)
  const availableFields = computed(() => {
    const candidates = definitions.value.filter(field => !SYSTEM_BASE_QUERY_FIELDS.has(field.code))
    const access = pageAccess?.value
    if (!access || access.unrestricted) return candidates
    if (!access.loaded) return []
    const allowed = new Set(access.columnCodes.map(String))
    return candidates.filter(field => allowed.has(field.code))
  })
  const selectedCodes = ref<string[]>([])
  const initialized = ref(false)

  function synchronizeSelection() {
    if (!permissionReady.value) return
    const available = new Set<string>(availableFields.value.map(field => field.code))
    const selected = selectedCodes.value.filter(code => available.has(code))
    const defaults = availableFields.value
        .filter(field => field.defaultSelected !== false)
        .map(field => field.code)
    selectedCodes.value = initialized.value ? selected : defaults
    initialized.value = true
  }

  const selectedFields = computed(() => {
    const selected = new Set(selectedCodes.value)
    return availableFields.value.filter(field => selected.has(field.code))
  })

  function setSelectedCodes(codes: string[]) {
    const available = new Set<string>(availableFields.value.map(field => field.code))
    const next = [...new Set(codes)].filter(code => available.has(code))
    const removed = selectedCodes.value.filter(code => !next.includes(code))
    removed.forEach(code => {
      ;(query as Record<string, unknown>)[code] = ''
    })
    selectedCodes.value = next
  }

  function buildRequestBody() {
    return Object.fromEntries(
        Object.entries(query).filter(([, value]) => !isEmptyQueryValue(value))
    ) as Partial<T>
  }

  function prepareSearch() {
    if ('pageNum' in query) {
      ;(query as Record<string, unknown>).pageNum = 1
    }
    return buildRequestBody()
  }

  watch(
      () => `${permissionReady.value}:${availableFields.value.map(field => field.code).join('|')}`,
      synchronizeSelection,
      {immediate: true}
  )

  return {
    availableFields,
    selectedCodes,
    selectedFields,
    setSelectedCodes,
    buildRequestBody,
    prepareSearch,
    synchronizeSelection
  }
}

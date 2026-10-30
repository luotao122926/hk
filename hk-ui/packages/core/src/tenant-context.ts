import {computed, readonly, ref, shallowRef} from 'vue'
import {clearCurrentTenantId, getCurrentTenantId, setCurrentTenantId} from './storage'
import {listAccessibleTenants} from './system-tenant-api'
import type {TenantOption} from './system-role-api'

const tenants = ref<TenantOption[]>([])
const currentTenantId = shallowRef<string | number | null>(getCurrentTenantId() || null)
const loading = shallowRef(false)
const loaded = shallowRef(false)
const errorMessage = shallowRef('')
let loadPromise: Promise<void> | null = null

export function useTenantContext() {
    const currentTenant = computed(() => tenants.value.find(
        (tenant) => String(tenant.id) === String(currentTenantId.value)
    ) || null)

    async function loadTenants() {
        if (loaded.value) {
            return
        }
        if (loadPromise) {
            return loadPromise
        }

        loadPromise = (async () => {
            loading.value = true
            errorMessage.value = ''
            try {
                const response = await listAccessibleTenants()
                tenants.value = response.data || []
                const storedTenant = tenants.value.find(
                    (tenant) => String(tenant.id) === String(currentTenantId.value)
                )
                const nextTenantId = storedTenant?.id ?? tenants.value[0]?.id ?? null
                currentTenantId.value = nextTenantId
                if (nextTenantId == null) {
                    clearCurrentTenantId()
                } else {
                    setCurrentTenantId(nextTenantId)
                }
                loaded.value = true
            } catch (error) {
                errorMessage.value = error instanceof Error ? error.message : '获取可访问租户失败'
                throw error
            } finally {
                loading.value = false
                loadPromise = null
            }
        })()
        return loadPromise
    }

    function selectTenant(tenantId: string | number) {
        const tenant = tenants.value.find((item) => String(item.id) === String(tenantId))
        if (!tenant || String(currentTenantId.value) === String(tenant.id)) {
            return false
        }
        currentTenantId.value = tenant.id
        setCurrentTenantId(tenant.id)
        return true
    }

    return {
        tenants: readonly(tenants),
        currentTenantId: readonly(currentTenantId),
        currentTenant,
        loading: readonly(loading),
        loaded: readonly(loaded),
        errorMessage: readonly(errorMessage),
        loadTenants,
        selectTenant
    }
}

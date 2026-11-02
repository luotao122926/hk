import {computed, onScopeDispose, reactive, shallowRef} from 'vue'
import {listLoginInfos, type LoginInfoListQuery, type LoginInfoRow} from '@hk/core'

export function useSystemLoginInfos() {
    const loading = shallowRef(false)
    const rows = shallowRef<LoginInfoRow[]>([])
    const total = shallowRef(0)
    let requestVersion = 0

    const query = reactive<LoginInfoListQuery>({
        pageNum: 1,
        pageSize: 10,
        ipaddr: '',
        userName: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    onScopeDispose(() => {
        requestVersion += 1
    })

    async function fetchLoginInfos() {
        const version = ++requestVersion
        loading.value = true
        try {
            const response = await listLoginInfos({...query})
            if (version === requestVersion) {
                rows.value = response.rows || []
                total.value = response.total || 0
            }
        } catch {
            if (version === requestVersion) {
                rows.value = []
                total.value = 0
            }
        } finally {
            if (version === requestVersion) {
                loading.value = false
            }
        }
    }

    function resetFilters() {
        Object.keys(query).forEach(key => {
            if (key !== 'pageNum' && key !== 'pageSize') {
                delete query[key]
            }
        })
        query.pageNum = 1
    }

    return {
        loading,
        rows,
        total,
        query,
        hasRows,
        fetchLoginInfos,
        resetFilters
    }
}

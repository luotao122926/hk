import {onScopeDispose, reactive, shallowRef} from 'vue'
import {listImportLogs, type ImportLogListQuery, type ImportLogRow} from '@hk/core'

export function useSystemImportLogs() {
    const loading = shallowRef(false)
    const rows = shallowRef<ImportLogRow[]>([])
    const total = shallowRef(0)
    const selectedLog = shallowRef<ImportLogRow | null>(null)
    const query = reactive<ImportLogListQuery>({pageNum: 1, pageSize: 10})
    let requestVersion = 0

    onScopeDispose(() => {
        requestVersion += 1
    })

    async function fetchLogs() {
        const version = ++requestVersion
        loading.value = true
        try {
            const response = await listImportLogs({...query})
            if (version === requestVersion) {
                rows.value = response.rows || []
                total.value = response.total || 0
            }
        } catch {
            // 请求层统一通过公共错误弹框展示失败信息。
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

    async function search() {
        query.pageNum = 1
        await fetchLogs()
    }

    async function reset() {
        Object.keys(query).forEach(key => {
            if (key !== 'pageNum' && key !== 'pageSize') {
                delete query[key]
            }
        })
        await search()
    }

    function showDetail(row: ImportLogRow) {
        selectedLog.value = row
    }

    function closeDetail() {
        selectedLog.value = null
    }

    return {loading, rows, total, query, selectedLog, fetchLogs, search, reset, showDetail, closeDetail}
}

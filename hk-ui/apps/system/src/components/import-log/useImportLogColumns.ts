import {computed, inject} from 'vue'
import {formatDisplayTime, type ImportLogRow} from '@hk/core'
import {SYSTEM_PAGE_ACCESS_KEY} from '../../composables/systemPageAccess'

const columns: {code: Exclude<keyof ImportLogRow, 'id'>, label: string}[] = [
    {code: 'businessType', label: '业务类型'},
    {code: 'totalCount', label: '总条数'},
    {code: 'successCount', label: '成功条数'},
    {code: 'errorCount', label: '失败条数'},
    {code: 'errorLog', label: '错误明细'},
    {code: 'createBy', label: '创建人'},
    {code: 'createTime', label: '创建时间'},
    {code: 'updateBy', label: '更新人'},
    {code: 'updateTime', label: '更新时间'},
    {code: 'remark', label: '备注'}
]

export function useImportLogColumns() {
    const access = inject(SYSTEM_PAGE_ACCESS_KEY)
    const visibleColumns = computed(() => {
        const state = access?.value
        if (!state?.loaded) {
            return []
        }
        const codes = new Set(state.columnCodes)
        return columns.filter(column => state.unrestricted || codes.has(column.code))
    })

    function displayValue(row: ImportLogRow, code: Exclude<keyof ImportLogRow, 'id'>) {
        const value = row[code]
        if (code === 'createTime' || code === 'updateTime') {
            return formatDisplayTime(value)
        }
        return value === undefined || value === null || value === '' ? '-' : value
    }

    return {visibleColumns, displayValue}
}

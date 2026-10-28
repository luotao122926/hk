import {request} from './request'

export type MaterialCategory = '成品' | '半成品' | '原材料'
export type ItemMakeOrBuy = '采购' | '自制'
export type YesNo = '是' | '否'

export interface ItemRow {
    id?: number
    itemCode: string
    itemName: string
    productFamilyId: string
    productFamilyName?: string
    itemCategory: MaterialCategory
    uom: string
    makeOrBuy: ItemMakeOrBuy
    mfgLeadTimeDays: number
    purLeadTimeDays: number
    maintainValidFrom?: string | null
    maintainValidTo?: string | null
    substituteFlag: YesNo
    shelfLife?: string | null
    enabledFlag: YesNo
    phantomFlag: boolean
    packagingFlag: boolean
    criticalItemFlag: boolean
    expiryCostRate?: string | null
    unitCost?: string | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export type ItemQuery = { pageNum: number; pageSize: number } & Record<string, unknown>

export function createEmptyItem(): ItemRow {
    return {
        itemCode: '', itemName: '', productFamilyId: '', itemCategory: '成品', uom: '', makeOrBuy: '自制',
        mfgLeadTimeDays: 0, purLeadTimeDays: 0, maintainValidFrom: null, maintainValidTo: null,
        substituteFlag: '否', shelfLife: '', enabledFlag: '是', phantomFlag: false,
        packagingFlag: false, criticalItemFlag: false, expiryCostRate: null, unitCost: null,
        status: '0', remark: ''
    }
}

export function validateItem(item: ItemRow) {
    for (const [label, value, max] of [
        ['物料代码', item.itemCode, 20], ['物料名称', item.itemName, 50],
        ['计量单位', item.uom, 20]
    ] as const) {
        if (!value?.trim()) {
            throw new Error(label + '不能为空')
        }
        if (value.length > max) {
            throw new Error(label + '不能超过' + max + '个字符')
        }
    }
    if (!['成品', '半成品', '原材料'].includes(item.itemCategory)) {
        throw new Error('物料类别必须为成品、半成品或原材料')
    }
    if (!['采购', '自制'].includes(item.makeOrBuy)) {
        throw new Error('获取方式必须为采购或自制')
    }
    for (const value of [item.substituteFlag, item.enabledFlag]) {
        if (!['是', '否'].includes(value)) {
            throw new Error('替代标识、是否启用必须为是或否')
        }
    }
    for (const value of [item.mfgLeadTimeDays, item.purLeadTimeDays]) {
        if (!Number.isInteger(value) || value < 0 || value > 999999999) {
            throw new Error('制造、采购周期必须为0至999999999的整数天数')
        }
    }
    if ((item.shelfLife?.length || 0) > 2) {
        throw new Error('保质期不能超过2个字符')
    }
    for (const value of [item.phantomFlag, item.packagingFlag, item.criticalItemFlag]) {
        if (typeof value !== 'boolean') {
            throw new Error('虚拟件、包装类型、关键物料必须为布尔值')
        }
    }
    for (const [label, value, digits] of [
        ['过期成本率', item.expiryCostRate, 1], ['单位生产成本', item.unitCost, 16]
    ] as const) {
        if (value !== null && value !== undefined && value !== '') {
            const parts = String(value).split('.')
            if (!/^\d+(\.\d{1,4})?$/.test(String(value)) || parts[0].replace(/^0+(?=\d)/, '').length > digits) {
                throw new Error(label + '必须为非负数，最多' + digits + '位整数、4位小数')
            }
        }
    }
    for (const date of [item.maintainValidFrom, item.maintainValidTo]) {
        if (date && (!/^\d{4}-\d{2}-\d{2}$/.test(date)
            || !Number.isFinite(Date.parse(date)) || new Date(date).toISOString().slice(0, 10) !== date)) {
            throw new Error('维护有效期必须为有效日期')
        }
    }
    if (item.maintainValidFrom && item.maintainValidTo && item.maintainValidTo < item.maintainValidFrom) {
        throw new Error('维护有效期止不能早于维护有效期起')
    }
}

interface ItemListResponse {
    code: number
    msg: string
    rows: ItemRow[]
    total: number
}

interface ItemDetailResponse {
    code: number
    msg: string
    data: ItemRow
}

interface ItemOptionsResponse {
    code: number
    msg: string
    data: ItemRow[]
}

function buildItemQuery(query: ItemQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listItems(query: ItemQuery) {
    const queryString = buildItemQuery(query)
    return request<ItemListResponse>({
        path: `/basic-data/item/list${queryString ? `?${queryString}` : ''}`
    })
}

export function getItem(id: string | number) {
    return request<ItemDetailResponse>({path: `/basic-data/item/getInfo/${id}`})
}

export function listItemOptions() {
    return request<ItemOptionsResponse>({path: '/basic-data/item/options'})
}

export function createItem(payload: ItemRow) {
    return request<void>({path: '/basic-data/item/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateItem(payload: ItemRow) {
    return request<void>({path: '/basic-data/item/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteItem(id: string | number) {
    return request<void>({path: `/basic-data/item/remove/${id}`, method: 'DELETE'})
}

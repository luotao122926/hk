import {queryRequest, request} from './request'

export type MaterialCategory = '成品' | '半成品' | '原材料'
export type ItemMakeOrBuy = '采购' | '自制'
export type YesNo = '是' | '否'

export interface ItemRow {
    id?: number
    drawingNo?: string | null
    productType?: string | null
    processType?: string | null
    specification?: string | null
    model?: string | null
    unitWeight?: string | null
    material?: '镍合金' | '不锈钢' | '双相钢' | '高温合金' | '' | null
    groupCount?: number | null
    yieldRate?: string | null
    orderMergeFlag?: string | null
    itemCode: string
    itemName: string
    itemFamilyId: string
    itemFamilyName?: string
    itemCategory: MaterialCategory
    uom: string
    makeOrBuy: ItemMakeOrBuy
    mfgLeadTimeDays: number
    purLeadTimeDays: number
    maintainValidFrom?: string | null
    maintainValidTo?: string | null
    substituteFlag: YesNo
    shelfLife?: string | null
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
        drawingNo: '', productType: '', processType: '', specification: '', model: '',
        unitWeight: null, material: '', groupCount: null, yieldRate: null, orderMergeFlag: 'NO',
        itemCode: '', itemName: '', itemFamilyId: '', itemCategory: '成品', uom: '', makeOrBuy: '自制',
        mfgLeadTimeDays: 0, purLeadTimeDays: 0, maintainValidFrom: null, maintainValidTo: null,
        substituteFlag: '否', shelfLife: '', phantomFlag: false,
        packagingFlag: false, criticalItemFlag: false, expiryCostRate: null, unitCost: null,
        status: '0', remark: ''
    }
}

export function validateItem(item: ItemRow) {

    for (const [label, value, max] of [
        ['图号', item.drawingNo, 100], ['规格', item.specification, 200],
        ['型号', item.model, 100]
    ] as const) {
        if (value && value.length > max) throw new Error(label + '不能超过' + max + '个字符')
    }
    if (item.productType && !['叶片', '锭料', '泵壳', '阀体', '机匣'].includes(item.productType)) throw new Error('产品类型不合法')
    if (item.material && !['镍合金', '不锈钢', '双相钢', '高温合金'].includes(item.material)) throw new Error('材料取值不合法')
    if (item.processType && !['硅溶胶', '复合'].includes(item.processType)) throw new Error('工艺类型不合法')
    if (item.groupCount != null && (!Number.isInteger(item.groupCount) || item.groupCount < 1 || item.groupCount > 2147483647)) throw new Error('组数必须为正整数')
    for (const [label, value, digits] of [['单件重量', item.unitWeight, 14], ['合格率', item.yieldRate, 1]] as const) {
        if (value != null && value !== '') {
            const text = String(value)
            if (!/^\d+(\.\d{1,6})?$/.test(text) || text.split('.')[0].replace(/^0+(?=\d)/, '').length > digits) throw new Error(label + '必须为非负数，最多6位小数')
        }
    }
    if (item.yieldRate != null && item.yieldRate !== '' && Number(item.yieldRate) > 1) throw new Error('合格率必须在0到1之间')
    if (item.orderMergeFlag && !['YES', 'NO'].includes(item.orderMergeFlag)) throw new Error('订单可串必须为是或否')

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
    if (!item.itemFamilyId) throw new Error('产品大类不能为空')
    if (!['成品', '半成品', '原材料'].includes(item.itemCategory)) {
        throw new Error('物料类别必须为成品、半成品或原材料')
    }
    if (!['采购', '自制'].includes(item.makeOrBuy)) {
        throw new Error('获取方式必须为采购或自制')
    }
    for (const value of [item.substituteFlag]) {
        if (!['是', '否'].includes(value)) {
            throw new Error('替代标识必须为是或否')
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

export function listItems(query: ItemQuery) {
    return queryRequest<ItemListResponse>(`/basic-data/item/list`, query)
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

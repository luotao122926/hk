import type {Directive, DirectiveBinding} from 'vue'
import type {PermissionColumn} from '@hk/core'

export interface SystemColumnAccessBinding {
    columns: PermissionColumn[]
    loaded: boolean
    unrestricted: boolean
    showAssociationColumnsInTable: boolean
    associationColumnCodes: string[]
}

interface ColumnAccessState {
    binding: SystemColumnAccessBinding
    frameId: number
    observer: MutationObserver
}

const states = new WeakMap<HTMLElement, ColumnAccessState>()

function normalize(value: unknown) {
    return String(value ?? '').replace(/[：:\s]/g, '').toLowerCase()
}

function allowedTokens(binding: SystemColumnAccessBinding, table = false) {
    const associationCodes = new Set(binding.associationColumnCodes.map(normalize))
    const columns = table && !binding.showAssociationColumnsInTable
        ? binding.columns.filter(column => !associationCodes.has(normalize(column.code)))
        : binding.columns
    return new Set(columns.flatMap(column => [normalize(column.code), normalize(column.name)]))
}

function setVisible(element: HTMLElement, visible: boolean) {
    element.classList.toggle('system-column-access-hidden', !visible)
    if (visible) {
        element.removeAttribute('aria-hidden')
    } else {
        element.setAttribute('aria-hidden', 'true')
    }
}

function isOperationHeader(header: HTMLTableCellElement) {
    return header.classList.contains('system-table-operation-column')
        || normalize(header.dataset.systemColumnLabel || header.textContent) === '操作'
}

function isStructuralHeader(header: HTMLTableCellElement) {
    return normalize(header.dataset.systemColumnLabel || header.textContent) === ''
        || Boolean(header.querySelector('input[type="checkbox"]'))
}

function headerCandidates(header: HTMLTableCellElement) {
    const declaredCodes = String(header.dataset.columnCode || '')
        .split(/[|,]/)
        .map(normalize)
        .filter(Boolean)
    return declaredCodes.length
        ? declaredCodes
        : [normalize(header.dataset.systemColumnLabel || header.textContent)]
}

function resolveHeaderColumn(header: HTMLTableCellElement, binding: SystemColumnAccessBinding) {
    const candidates = headerCandidates(header)
    return binding.columns.find(column => candidates.some(candidate =>
        candidate === normalize(column.code) || candidate === normalize(column.name)))
}

function canShowHeader(header: HTMLTableCellElement, binding: SystemColumnAccessBinding) {
    if (!binding.loaded) {
        return false
    }

    const allowed = allowedTokens(binding, true)
    const candidates = headerCandidates(header)
    const permitted = candidates.some(candidate => allowed.has(candidate))
    if (!binding.unrestricted) {
        return permitted
    }
    if (binding.showAssociationColumnsInTable) {
        return true
    }

    const associationCodes = new Set(binding.associationColumnCodes.map(normalize))
    const associationTokens = new Set(binding.columns
        .filter(column => associationCodes.has(normalize(column.code)))
        .flatMap(column => [normalize(column.code), normalize(column.name)]))
    return !candidates.some(candidate => associationTokens.has(candidate))
}

function applyTableAccess(root: HTMLElement, binding: SystemColumnAccessBinding) {
    root.querySelectorAll('table').forEach((table) => {
        const headers = Array.from(table.querySelectorAll<HTMLTableCellElement>('thead th'))
        headers.forEach((header, index) => {
            if (!header.dataset.systemColumnLabel) {
                header.dataset.systemColumnLabel = header.textContent?.trim() || ''
            }
            if (isOperationHeader(header) || isStructuralHeader(header)) {
                delete header.dataset.systemSortColumn
                setVisible(header, true)
                Array.from(table.tBodies).forEach(body => Array.from(body.rows).forEach(row => {
                    if (row.cells[index]) {
                        setVisible(row.cells[index], true)
                    }
                }))
                return
            }

            const visible = canShowHeader(header, binding)
            const column = resolveHeaderColumn(header, binding)
            if (column) {
                header.dataset.systemSortColumn = column.code
            } else {
                delete header.dataset.systemSortColumn
            }
            setVisible(header, visible)
            Array.from(table.tBodies).forEach(body => Array.from(body.rows).forEach(row => {
                if (row.cells[index]) {
                    setVisible(row.cells[index], visible)
                }
            }))
        })
    })
}

function fieldCandidates(field: HTMLElement) {
    const declaredCodes = String(field.dataset.columnCode || '')
        .split(/[|,]/)
        .map(normalize)
        .filter(Boolean)
    if (declaredCodes.length) {
        return declaredCodes
    }
    const label = field.querySelector<HTMLElement>(':scope > span, :scope > label, :scope > strong')
    return [normalize(label?.textContent)]
}

function applyFieldAccess(root: HTMLElement, binding: SystemColumnAccessBinding) {
    const allowed = allowedTokens(binding)
    root.querySelectorAll<HTMLElement>(
        '.system-dialog-panel, .dialog-panel, .dialog-card, .catalog-dialog, .resource-dialog, .module-dialog-panel, .drawer-panel'
    ).forEach((panel) => {
        if (panel.hasAttribute('data-column-access-managed')) {
            return
        }
        const title = normalize(panel.querySelector('h2, h3, .dialog-title, .module-dialog-title')?.textContent)
        if (!/(新增|编辑|详情)/.test(title)) {
            return
        }

        panel.querySelectorAll<HTMLElement>([
            '.dialog-field', '.system-dialog-field', '.system-dialog-grid > label', '.module-dialog-field', '.catalog-grid > label',
            '.resource-form-grid > label', '.drawer-item', '.detail-panel > p', '[data-column-code]'
        ].join(',')).forEach((field) => {
            if (field.closest('[data-column-access-managed]')) {
                return
            }
            const visible = binding.unrestricted
                || (binding.loaded && fieldCandidates(field).some(candidate => allowed.has(candidate)))
            setVisible(field, visible)
        })
    })
}

function applyAccess(root: HTMLElement, binding: SystemColumnAccessBinding) {
    applyTableAccess(root, binding)
    applyFieldAccess(root, binding)
}

function scheduleApply(root: HTMLElement) {
    const state = states.get(root)
    if (!state || state.frameId) {
        return
    }
    state.frameId = requestAnimationFrame(() => {
        state.frameId = 0
        applyAccess(root, state.binding)
    })
}

function mount(root: HTMLElement, binding: DirectiveBinding<SystemColumnAccessBinding>) {
    const state: ColumnAccessState = {
        binding: binding.value,
        frameId: 0,
        observer: new MutationObserver(() => scheduleApply(root))
    }
    states.set(root, state)
    state.observer.observe(root, {childList: true, subtree: true})
    scheduleApply(root)
}

function update(root: HTMLElement, binding: DirectiveBinding<SystemColumnAccessBinding>) {
    const state = states.get(root)
    if (!state) {
        return
    }
    state.binding = binding.value
    scheduleApply(root)
}

function unmount(root: HTMLElement) {
    const state = states.get(root)
    if (!state) {
        return
    }
    state.observer.disconnect()
    if (state.frameId) {
        cancelAnimationFrame(state.frameId)
    }
    states.delete(root)
}

export const vSystemColumnAccess: Directive<HTMLElement, SystemColumnAccessBinding> = {
    mounted: mount,
    updated: update,
    unmounted: unmount
}

import type {Directive} from 'vue'

const MAX_VISIBLE_DATA_COLUMNS = 8
const OPERATION_COLUMN_MIN_WIDTH = 104
const OPERATION_COLUMN_MAX_WIDTH = 136
const OPERATION_COLUMN_VIEWPORT_RATIO = 0.085

interface TableLayoutState {
    frameId: number
    mutationObserver: MutationObserver
    resizeObserver: ResizeObserver
    wrappers: Set<HTMLElement>
    scrollbars: Map<HTMLElement, {
        bar: HTMLElement;
        track: HTMLElement;
        onBarScroll: () => void;
        onWrapperScroll: () => void
    }>
}

const states = new WeakMap<HTMLElement, TableLayoutState>()

function horizontalScrollRange(element: HTMLElement) {
    const style = getComputedStyle(element)
    const borders = (parseFloat(style.borderLeftWidth) || 0) + (parseFloat(style.borderRightWidth) || 0)
    const viewport = element.scrollHeight > element.clientHeight ? element.clientWidth : element.offsetWidth - borders
    return Math.max(0, element.scrollWidth - viewport)
}

function isVisible(header: HTMLTableCellElement) {
    return !header.classList.contains('system-column-access-hidden')
        && header.getAttribute('aria-hidden') !== 'true'
        && getComputedStyle(header).display !== 'none'
}

function setStyleProperty(element: HTMLElement, name: string, value: string) {
    if (element.style.getPropertyValue(name) !== value) {
        element.style.setProperty(name, value)
    }
}

function horizontalExtras(element: HTMLElement) {
    const style = getComputedStyle(element)
    return ['paddingLeft', 'paddingRight', 'borderLeftWidth', 'borderRightWidth']
        .reduce((total, property) => total + (Number.parseFloat(style[property as keyof CSSStyleDeclaration] as string) || 0), 0)
}

function measureContentWidth(element: HTMLElement): number {
    const visibleChildren = Array.from(element.children).filter((child): child is HTMLElement =>
        child instanceof HTMLElement && getComputedStyle(child).display !== 'none'
    )
    let estimatedWidth: number
    if (!visibleChildren.length) {
        // 叶子元素：按文本内容估算宽度。
        const range = document.createRange()
        range.selectNodeContents(element)
        estimatedWidth = range.getBoundingClientRect().width
        range.detach()
    } else {
        const style = getComputedStyle(element)
        const gap = Number.parseFloat(style.columnGap || style.gap) || 0
        estimatedWidth = visibleChildren.reduce((total, child) => total + measureContentWidth(child), 0)
            + gap * Math.max(0, visibleChildren.length - 1)
    }
    estimatedWidth += horizontalExtras(element)

    // 固定宽度元素（如 SystemMoreActions 的 44px 按钮）仅按文本估算会偏小，
    // 导致操作列被算窄、行内最右的 ··· 溢出裁切；取实际布局宽度兜底。
    return Math.max(estimatedWidth, element.offsetWidth)
}

function measureOperationColumnWidth(table: HTMLTableElement, operationHeader: HTMLTableCellElement) {
    const operationCells = Array.from(table.querySelectorAll<HTMLElement>('tbody tr > :last-child'))
    const headerWidth = measureContentWidth(operationHeader)
    const cellWidths = operationCells.map(cell => {
        // 只测量可见操作内容，避免单元格原有的宽度把操作列再次撑满。
        const content = cell.querySelector<HTMLElement>('[class$="-row-actions"], .row-actions')
        return content ? measureContentWidth(content) + horizontalExtras(cell) : measureContentWidth(cell)
    })
    return Math.max(headerWidth, ...cellWidths)
}

function ensureScrollbar(wrapper: HTMLElement, state: TableLayoutState) {
    const existing = state.scrollbars.get(wrapper)
    if (existing) {
        return existing
    }

    const bar = document.createElement('div')
    const track = document.createElement('div')
    bar.className = 'system-table-layout-scrollbar'
    bar.setAttribute('aria-label', '表格横向滚动条')
    bar.setAttribute('role', 'region')
    bar.tabIndex = 0
    track.className = 'system-table-layout-scrollbar__track'
    bar.append(track)
    wrapper.insertAdjacentElement('afterend', bar)

    const synchronizeScroll = (source: HTMLElement, target: HTMLElement) => {
        const sourceRange = horizontalScrollRange(source)
        const targetRange = horizontalScrollRange(target)
        const position = sourceRange > 0 ? source.scrollLeft / sourceRange * targetRange : 0
        if (Math.abs(target.scrollLeft - position) > 1) {
            target.scrollLeft = position
        }
    }
    const onBarScroll = () => synchronizeScroll(bar, wrapper)
    const onWrapperScroll = () => synchronizeScroll(wrapper, bar)
    bar.addEventListener('scroll', onBarScroll, {passive: true})
    wrapper.addEventListener('scroll', onWrapperScroll, {passive: true})
    const binding = {bar, track, onBarScroll, onWrapperScroll}
    state.scrollbars.set(wrapper, binding)
    return binding
}

function removeScrollbar(wrapper: HTMLElement, state: TableLayoutState) {
    const binding = state.scrollbars.get(wrapper)
    if (!binding) {
        return
    }
    binding.bar.removeEventListener('scroll', binding.onBarScroll)
    wrapper.removeEventListener('scroll', binding.onWrapperScroll)
    binding.bar.remove()
    state.scrollbars.delete(wrapper)
}

function layoutTable(table: HTMLTableElement, state: TableLayoutState) {
    const wrapper = table.parentElement
    if (!(wrapper instanceof HTMLElement) || wrapper.clientWidth <= 0) {
        return
    }

    const headers = Array.from(table.querySelectorAll<HTMLTableCellElement>('thead th'))
    const operationHeader = headers.find(header => header.classList.contains('system-table-operation-column'))
    const dataColumnCount = headers.filter(header => header !== operationHeader && isVisible(header)).length
    if (!dataColumnCount) {
        return
    }

    const operationIndex = operationHeader ? headers.indexOf(operationHeader) : -1
    Array.from(table.tBodies).forEach(body => Array.from(body.rows).forEach(row => {
        Array.from(row.cells).forEach((cell, index) => {
            cell.classList.toggle('system-table-operation-cell', index === operationIndex)
        })
    }))

    // 操作列使用统一的稳定宽度，避免某一行文本或按钮数量把整列撑满。
    const operationContentPixels = operationHeader ? measureOperationColumnWidth(table, operationHeader) : 0
    const operationColumnPixels = operationHeader
        ? Math.min(OPERATION_COLUMN_MAX_WIDTH, Math.max(
            OPERATION_COLUMN_MIN_WIDTH,
            wrapper.clientWidth * OPERATION_COLUMN_VIEWPORT_RATIO,
            operationContentPixels
        ))
        : 0
    const operationColumnRatio = operationHeader
        ? operationColumnPixels / wrapper.clientWidth
        : 0
    const dataViewportRatio = Math.max(0, 1 - operationColumnRatio)
    const visibleDataColumnCount = Math.min(dataColumnCount, MAX_VISIBLE_DATA_COLUMNS)
    const dataColumnWidth = dataViewportRatio * 100 / visibleDataColumnCount
    const operationColumnWidth = operationColumnRatio * 100
    const tableWidth = dataColumnWidth * dataColumnCount + operationColumnWidth

    wrapper.classList.toggle('system-table-layout-wrap', true)
    table.classList.toggle('system-table--managed', true)
    table.classList.toggle('system-table--with-operation', Boolean(operationHeader))
    table.classList.toggle('system-table--h-scroll', dataColumnCount > MAX_VISIBLE_DATA_COLUMNS)
    setStyleProperty(table, '--system-data-column-width', `${dataColumnWidth}cqw`)
    // 操作列用 px 固定，数据列仍用 cqw 响应式分配，避免 fixed table 因内容最小宽度撑开操作列。
    setStyleProperty(table, '--system-operation-column-width', `${Math.round(operationColumnPixels)}px`)
    setStyleProperty(table, '--system-table-width', operationHeader
        ? `calc(${dataColumnWidth * dataColumnCount}cqw + ${Math.round(operationColumnPixels)}px)`
        : `${tableWidth}cqw`)

    const scrollbar = ensureScrollbar(wrapper, state)
    scrollbar.bar.hidden = dataColumnCount <= MAX_VISIBLE_DATA_COLUMNS
    // 两个视口预留相同的滚动槽，轨道直接使用表格的实际宽度，避免 cqw 容器差异造成边缘回弹。
    // 将两个视口的差值计入轨道，保证相同滚动距离对应相同位置。
    const scrollRange = Math.max(0, table.offsetWidth - wrapper.clientWidth)
    setStyleProperty(scrollbar.track, 'width', `${scrollbar.bar.clientWidth + scrollRange}px`)
    if (scrollbar.bar.hidden) {
        wrapper.scrollLeft = 0
    }
}

function applyLayouts(root: HTMLElement, state: TableLayoutState) {
    const currentWrappers = new Set<HTMLElement>()
    root.querySelectorAll<HTMLTableElement>('table').forEach(table => {
        layoutTable(table, state)
        if (table.parentElement instanceof HTMLElement) {
            currentWrappers.add(table.parentElement)
        }
    })

    state.wrappers.forEach(wrapper => {
        if (!currentWrappers.has(wrapper)) {
            state.resizeObserver.unobserve(wrapper)
            removeScrollbar(wrapper, state)
        }
    })
    currentWrappers.forEach(wrapper => {
        if (!state.wrappers.has(wrapper)) {
            state.resizeObserver.observe(wrapper)
        }
    })
    state.wrappers = currentWrappers
}

function scheduleLayout(root: HTMLElement) {
    const state = states.get(root)
    if (!state || state.frameId) {
        return
    }
    state.frameId = requestAnimationFrame(() => {
        state.frameId = 0
        applyLayouts(root, state)
    })
}

function mount(root: HTMLElement) {
    const state: TableLayoutState = {
        frameId: 0,
        mutationObserver: new MutationObserver(() => scheduleLayout(root)),
        resizeObserver: new ResizeObserver(() => scheduleLayout(root)),
        wrappers: new Set(),
        scrollbars: new Map()
    }
    states.set(root, state)
    state.mutationObserver.observe(root, {
        attributes: true,
        attributeFilter: ['class', 'aria-hidden', 'data-button-access-hidden'],
        childList: true,
        subtree: true
    })
    scheduleLayout(root)
}

function unmount(root: HTMLElement) {
    const state = states.get(root)
    if (!state) {
        return
    }
    state.mutationObserver.disconnect()
    state.resizeObserver.disconnect()
    state.scrollbars.forEach((_, wrapper) => removeScrollbar(wrapper, state))
    if (state.frameId) {
        cancelAnimationFrame(state.frameId)
    }
    states.delete(root)
}

export const vSystemTableLayout: Directive<HTMLElement> = {
    mounted: mount,
    updated: scheduleLayout,
    unmounted: unmount
}

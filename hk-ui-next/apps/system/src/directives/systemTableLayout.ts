import type {Directive} from 'vue'

const MAX_VISIBLE_DATA_COLUMNS = 8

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

function isVisible(header: HTMLTableCellElement) {
    return !header.classList.contains('system-column-access-hidden')
        && header.getAttribute('aria-hidden') !== 'true'
        && getComputedStyle(header).display !== 'none'
}

function setStyleProperty(element: HTMLElement, name: string, value: string) {
    if (element.style.getPropertyValue(name) !== value) element.style.setProperty(name, value)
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
    if (!visibleChildren.length) {
        const range = document.createRange()
        range.selectNodeContents(element)
        const width = range.getBoundingClientRect().width
        range.detach()
        return width + horizontalExtras(element)
    }

    const style = getComputedStyle(element)
    const gap = Number.parseFloat(style.columnGap || style.gap) || 0
    return visibleChildren.reduce((total, child) => total + measureContentWidth(child), 0)
        + gap * Math.max(0, visibleChildren.length - 1)
        + horizontalExtras(element)
}

function measureOperationColumnWidth(table: HTMLTableElement, operationHeader: HTMLTableCellElement) {
    const operationCells = Array.from(table.querySelectorAll<HTMLElement>('tr > :last-child'))
    return Math.max(
        measureContentWidth(operationHeader),
        ...operationCells.map(measureContentWidth)
    )
}

function ensureScrollbar(wrapper: HTMLElement, state: TableLayoutState) {
    const existing = state.scrollbars.get(wrapper)
    if (existing) return existing

    const bar = document.createElement('div')
    const track = document.createElement('div')
    bar.className = 'system-table-layout-scrollbar'
    bar.setAttribute('aria-label', '表格横向滚动条')
    bar.setAttribute('role', 'region')
    bar.tabIndex = 0
    track.className = 'system-table-layout-scrollbar__track'
    bar.append(track)
    wrapper.insertAdjacentElement('afterend', bar)

    const onBarScroll = () => {
        if (wrapper.scrollLeft !== bar.scrollLeft) wrapper.scrollLeft = bar.scrollLeft
    }
    const onWrapperScroll = () => {
        if (bar.scrollLeft !== wrapper.scrollLeft) bar.scrollLeft = wrapper.scrollLeft
    }
    bar.addEventListener('scroll', onBarScroll, {passive: true})
    wrapper.addEventListener('scroll', onWrapperScroll, {passive: true})
    const binding = {bar, track, onBarScroll, onWrapperScroll}
    state.scrollbars.set(wrapper, binding)
    return binding
}

function removeScrollbar(wrapper: HTMLElement, state: TableLayoutState) {
    const binding = state.scrollbars.get(wrapper)
    if (!binding) return
    binding.bar.removeEventListener('scroll', binding.onBarScroll)
    wrapper.removeEventListener('scroll', binding.onWrapperScroll)
    binding.bar.remove()
    state.scrollbars.delete(wrapper)
}

function layoutTable(table: HTMLTableElement, state: TableLayoutState) {
    const wrapper = table.parentElement
    if (!(wrapper instanceof HTMLElement) || wrapper.clientWidth <= 0) return

    const headers = Array.from(table.querySelectorAll<HTMLTableCellElement>('thead th'))
    const operationHeader = headers.find(header => header.classList.contains('system-table-operation-column'))
    const dataColumnCount = headers.filter(header => header !== operationHeader && isVisible(header)).length
    if (!dataColumnCount) return

    const operationIndex = operationHeader ? headers.indexOf(operationHeader) : -1
    Array.from(table.tBodies).forEach(body => Array.from(body.rows).forEach(row => {
        Array.from(row.cells).forEach((cell, index) => {
            cell.classList.toggle('system-table-operation-cell', index === operationIndex)
        })
    }))

    const operationColumnRatio = operationHeader
        ? Math.min(1, measureOperationColumnWidth(table, operationHeader) / wrapper.clientWidth)
        : 0
    const dataViewportRatio = Math.max(0, 1 - operationColumnRatio)
    const visibleDataColumnCount = Math.min(dataColumnCount, MAX_VISIBLE_DATA_COLUMNS)
    const dataColumnWidth = dataViewportRatio * 100 / visibleDataColumnCount
    const operationColumnWidth = operationColumnRatio * 100
    const tableWidth = dataColumnWidth * dataColumnCount + operationColumnWidth

    wrapper.classList.add('system-table-layout-wrap')
    table.classList.add('system-table--managed')
    table.classList.toggle('system-table--with-operation', Boolean(operationHeader))
    table.classList.toggle('system-table--h-scroll', dataColumnCount > MAX_VISIBLE_DATA_COLUMNS)
    setStyleProperty(table, '--system-data-column-width', `${dataColumnWidth}cqw`)
    setStyleProperty(table, '--system-operation-column-width', `${operationColumnWidth}cqw`)
    setStyleProperty(table, '--system-table-width', `${tableWidth}cqw`)

    const scrollbar = ensureScrollbar(wrapper, state)
    scrollbar.track.style.width = `${tableWidth}cqw`
    scrollbar.bar.hidden = dataColumnCount <= MAX_VISIBLE_DATA_COLUMNS
    if (scrollbar.bar.hidden) wrapper.scrollLeft = 0
}

function applyLayouts(root: HTMLElement, state: TableLayoutState) {
    const currentWrappers = new Set<HTMLElement>()
    root.querySelectorAll<HTMLTableElement>('table').forEach(table => {
        layoutTable(table, state)
        if (table.parentElement instanceof HTMLElement) currentWrappers.add(table.parentElement)
    })

    state.wrappers.forEach(wrapper => {
        if (!currentWrappers.has(wrapper)) {
            state.resizeObserver.unobserve(wrapper)
            removeScrollbar(wrapper, state)
        }
    })
    currentWrappers.forEach(wrapper => {
        if (!state.wrappers.has(wrapper)) state.resizeObserver.observe(wrapper)
    })
    state.wrappers = currentWrappers
}

function scheduleLayout(root: HTMLElement) {
    const state = states.get(root)
    if (!state || state.frameId) return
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
    if (!state) return
    state.mutationObserver.disconnect()
    state.resizeObserver.disconnect()
    state.scrollbars.forEach((_, wrapper) => removeScrollbar(wrapper, state))
    if (state.frameId) cancelAnimationFrame(state.frameId)
    states.delete(root)
}

export const vSystemTableLayout: Directive<HTMLElement> = {
    mounted: mount,
    updated: scheduleLayout,
    unmounted: unmount
}

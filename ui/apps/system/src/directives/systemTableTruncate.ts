import type {Directive} from 'vue'

const MAX_LENGTH = 100
const INTERACTIVE_SELECTOR = 'a, button, input, select, textarea, [role="button"]'
let nextTooltipId = 1

interface TruncatedNodeState {
    fullText: string
    preview: string
}

const nodeStates = new WeakMap<Text, TruncatedNodeState>()
const cleanups = new WeakMap<HTMLElement, () => void>()

function getCandidateTextNode(cell: HTMLTableCellElement) {
    const walker = document.createTreeWalker(cell, NodeFilter.SHOW_TEXT)
    let candidate: Text | null = null
    let candidateLength = 0

    while (walker.nextNode()) {
        const node = walker.currentNode as Text
        const text = node.data.trim()
        const length = Array.from(text).length
        if (length > candidateLength) {
            candidate = node
            candidateLength = length
        }
    }

    return candidate
}

function clearTruncation(cell: HTMLTableCellElement) {
    cell.classList.remove('system-table-cell--truncated')
    delete cell.dataset.systemTooltip
    cell.removeAttribute('aria-label')
    if (cell.dataset.systemGeneratedTabindex === 'true') {
        cell.removeAttribute('tabindex')
        delete cell.dataset.systemGeneratedTabindex
    }
}

function truncateCell(cell: HTMLTableCellElement) {
    if (cell.querySelector(INTERACTIVE_SELECTOR)) {
        clearTruncation(cell)
        return
    }

    const node = getCandidateTextNode(cell)
    if (!node) {
        clearTruncation(cell)
        return
    }

    const previousState = nodeStates.get(node)
    const currentText = node.data.trim()
    const fullText = previousState?.preview === currentText ? previousState.fullText : currentText
    const characters = Array.from(fullText)

    if (characters.length <= MAX_LENGTH) {
        nodeStates.delete(node)
        clearTruncation(cell)
        return
    }

    const preview = `${characters.slice(0, MAX_LENGTH).join('')}...`
    if (currentText !== preview) {
        node.data = node.data.replace(currentText, preview)
    }
    nodeStates.set(node, {fullText, preview})
    cell.classList.add('system-table-cell--truncated')
    cell.dataset.systemTooltip = getFullCellText(cell)
    cell.setAttribute('aria-label', cell.dataset.systemTooltip)
    if (!cell.hasAttribute('tabindex')) {
        cell.tabIndex = 0
        cell.dataset.systemGeneratedTabindex = 'true'
    }
}

function getFullCellText(cell: HTMLTableCellElement) {
    const walker = document.createTreeWalker(cell, NodeFilter.SHOW_TEXT)
    const parts: string[] = []

    while (walker.nextNode()) {
        const node = walker.currentNode as Text
        const currentText = node.data.trim()
        if (!currentText) {
            continue
        }
        const state = nodeStates.get(node)
        parts.push(state?.preview === currentText ? state.fullText : currentText)
    }

    return parts.join(' ')
}

function truncateTables(root: HTMLElement) {
    const startedAt = performance.now()
    const cells = root.querySelectorAll<HTMLTableCellElement>('tbody td')
    cells.forEach(truncateCell)
    const duration = performance.now() - startedAt
    if (duration >= 16 && localStorage.getItem('hk-render-performance') !== 'false') {
        console.warn(
            `[HK性能][代码] systemTableTruncate.truncateTables 扫描 ${cells.length} 个单元格: ${duration.toFixed(2)}ms`
        )
    }
}

export const vSystemTableTruncate: Directive<HTMLElement> = {
    mounted(root) {
        let frameId = 0
        let hideTimer = 0
        let activeCell: HTMLTableCellElement | null = null
        const tooltip = document.createElement('div')
        tooltip.id = `system-table-tooltip-${nextTooltipId++}`
        tooltip.className = 'system-table-tooltip'
        tooltip.setAttribute('role', 'tooltip')
        document.body.appendChild(tooltip)

        const scheduleTruncation = () => {
            cancelAnimationFrame(frameId)
            frameId = requestAnimationFrame(() => truncateTables(root))
        }

        const clearHideTimer = () => window.clearTimeout(hideTimer)

        const positionTooltip = () => {
            if (!activeCell || !tooltip.classList.contains('is-visible')) {
                return
            }

            const cellRect = activeCell.getBoundingClientRect()
            const tooltipRect = tooltip.getBoundingClientRect()
            const viewportGap = 8
            const centeredLeft = cellRect.left + cellRect.width / 2 - tooltipRect.width / 2
            const left = Math.min(Math.max(viewportGap, centeredLeft), window.innerWidth - tooltipRect.width - viewportGap)
            const topAbove = cellRect.top - tooltipRect.height - viewportGap
            const top = topAbove >= viewportGap ? topAbove : Math.min(cellRect.bottom + viewportGap, window.innerHeight - tooltipRect.height - viewportGap)

            tooltip.style.left = `${left}px`
            tooltip.style.top = `${Math.max(viewportGap, top)}px`
            tooltip.style.visibility = 'visible'
        }

        const showTooltip = (cell: HTMLTableCellElement) => {
            const fullText = cell.dataset.systemTooltip
            if (!fullText) {
                return
            }

            clearHideTimer()
            activeCell?.removeAttribute('aria-describedby')
            activeCell = cell
            activeCell.setAttribute('aria-describedby', tooltip.id)
            tooltip.textContent = fullText
            tooltip.style.visibility = 'hidden'
            tooltip.classList.add('is-visible')
            positionTooltip()
        }

        const hideTooltip = () => {
            clearHideTimer()
            activeCell?.removeAttribute('aria-describedby')
            activeCell = null
            tooltip.classList.remove('is-visible')
            tooltip.style.visibility = 'hidden'
        }

        const scheduleHide = () => {
            clearHideTimer()
            hideTimer = window.setTimeout(hideTooltip, 180)
        }

        const getTruncatedCell = (target: EventTarget | null) =>
            target instanceof Element
                ? target.closest<HTMLTableCellElement>('td.system-table-cell--truncated')
                : null

        const handleMouseOver = (event: MouseEvent) => {
            const cell = getTruncatedCell(event.target)
            if (cell && !cell.contains(event.relatedTarget as Node | null)) {
                showTooltip(cell)
            }
        }

        const handleMouseOut = (event: MouseEvent) => {
            const cell = getTruncatedCell(event.target)
            if (cell && !cell.contains(event.relatedTarget as Node | null)) {
                scheduleHide()
            }
        }

        const handleFocusIn = (event: FocusEvent) => {
            const cell = getTruncatedCell(event.target)
            if (cell) {
                showTooltip(cell)
            }
        }

        const handleFocusOut = (event: FocusEvent) => {
            if (getTruncatedCell(event.target)) {
                scheduleHide()
            }
        }

        const handleKeyDown = (event: KeyboardEvent) => {
            if (event.key === 'Escape') {
                hideTooltip()
            }
        }

        scheduleTruncation()
        const observer = new MutationObserver(scheduleTruncation)
        observer.observe(root, {childList: true, characterData: true, subtree: true})
        root.addEventListener('mouseover', handleMouseOver)
        root.addEventListener('mouseout', handleMouseOut)
        root.addEventListener('focusin', handleFocusIn)
        root.addEventListener('focusout', handleFocusOut)
        root.addEventListener('keydown', handleKeyDown)
        tooltip.addEventListener('mouseenter', clearHideTimer)
        tooltip.addEventListener('mouseleave', scheduleHide)
        window.addEventListener('resize', positionTooltip)
        root.addEventListener('scroll', positionTooltip)

        cleanups.set(root, () => {
            cancelAnimationFrame(frameId)
            clearHideTimer()
            observer.disconnect()
            root.removeEventListener('mouseover', handleMouseOver)
            root.removeEventListener('mouseout', handleMouseOut)
            root.removeEventListener('focusin', handleFocusIn)
            root.removeEventListener('focusout', handleFocusOut)
            root.removeEventListener('keydown', handleKeyDown)
            window.removeEventListener('resize', positionTooltip)
            root.removeEventListener('scroll', positionTooltip)
            tooltip.remove()
        })
    },
    unmounted(root) {
        cleanups.get(root)?.()
        cleanups.delete(root)
    }
}


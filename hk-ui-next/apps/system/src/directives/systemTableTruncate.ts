import type { Directive } from 'vue'

const MAX_LENGTH = 50
const INTERACTIVE_SELECTOR = 'a, button, input, select, textarea, [role="button"]'

interface TruncatedNodeState {
  fullText: string
  preview: string
}

const nodeStates = new WeakMap<Text, TruncatedNodeState>()
const observers = new WeakMap<HTMLElement, MutationObserver>()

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
  nodeStates.set(node, { fullText, preview })
  cell.classList.add('system-table-cell--truncated')
  cell.dataset.systemTooltip = fullText
  cell.setAttribute('aria-label', fullText)
  if (!cell.hasAttribute('tabindex')) {
    cell.tabIndex = 0
    cell.dataset.systemGeneratedTabindex = 'true'
  }
}

function truncateTables(root: HTMLElement) {
  root.querySelectorAll<HTMLTableCellElement>('tbody td').forEach(truncateCell)
}

export const vSystemTableTruncate: Directive<HTMLElement> = {
  mounted(root) {
    let frameId = 0
    const scheduleTruncation = () => {
      cancelAnimationFrame(frameId)
      frameId = requestAnimationFrame(() => truncateTables(root))
    }

    scheduleTruncation()
    const observer = new MutationObserver(scheduleTruncation)
    observer.observe(root, { childList: true, characterData: true, subtree: true })
    observers.set(root, observer)
  },
  unmounted(root) {
    observers.get(root)?.disconnect()
    observers.delete(root)
  }
}

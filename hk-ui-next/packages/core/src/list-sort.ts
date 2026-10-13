export type ListSortDirection = 'asc' | 'desc'

export interface ListSortState {
    column: string
    direction: ListSortDirection
}

const currentSorts = new Map<string, ListSortState>()
const endpointSorts = new Map<string, ListSortState>()
const pendingSorts = new Map<string, ListSortState | null>()

function currentContextKey() {
    if (typeof window === 'undefined') {
      return ''
    }
    const query = new URLSearchParams(window.location.search)
    return [window.location.pathname, query.get('systemId'), query.get('menuId'), query.get('pageId')]
        .map(value => value || '')
        .join('|')
}

export function getCurrentListSort() {
    return currentSorts.get(currentContextKey())
}

export function cycleCurrentListSort(column: string) {
    const contextKey = currentContextKey()
    const current = currentSorts.get(contextKey)
    let next: ListSortState | null

    if (current?.column !== column) {
      next = {column, direction: 'asc'}
    }
    else if (current.direction === 'asc') {
      next = {column, direction: 'desc'}
    }
    else {
      next = null
    }

    if (next) {
      currentSorts.set(contextKey, next)
    }
    else {
      currentSorts.delete(contextKey)
    }
    pendingSorts.set(contextKey, next)
    return next
}

export function resolveListRequestSort(pathname: string) {
    const contextKey = currentContextKey()
    const endpointKey = `${contextKey}|${pathname}`
    if (pendingSorts.has(contextKey)) {
        const pending = pendingSorts.get(contextKey) || undefined
        pendingSorts.delete(contextKey)
        if (pending) {
          endpointSorts.set(endpointKey, pending)
        }
        else {
          endpointSorts.delete(endpointKey)
        }
        return pending
    }
    return endpointSorts.get(endpointKey)
}

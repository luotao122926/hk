const currentSorts = new Map();
const endpointSorts = new Map();
const pendingSorts = new Map();
function currentContextKey() {
    if (typeof window === 'undefined') {
        return '';
    }
    const query = new URLSearchParams(window.location.search);
    return [window.location.pathname, query.get('systemId'), query.get('menuId'), query.get('pageId')]
        .map(value => value || '')
        .join('|');
}
export function getCurrentListSort() {
    return currentSorts.get(currentContextKey());
}
export function cycleCurrentListSort(column) {
    const contextKey = currentContextKey();
    const current = currentSorts.get(contextKey);
    let next;
    if (current?.column !== column) {
        next = { column, direction: 'asc' };
    }
    else if (current.direction === 'asc') {
        next = { column, direction: 'desc' };
    }
    else {
        next = null;
    }
    if (next) {
        currentSorts.set(contextKey, next);
    }
    else {
        currentSorts.delete(contextKey);
    }
    pendingSorts.set(contextKey, next);
    return next;
}
export function resolveListRequestSort(pathname) {
    const contextKey = currentContextKey();
    const endpointKey = `${contextKey}|${pathname}`;
    if (pendingSorts.has(contextKey)) {
        const pending = pendingSorts.get(contextKey) || undefined;
        pendingSorts.delete(contextKey);
        if (pending) {
            endpointSorts.set(endpointKey, pending);
        }
        else {
            endpointSorts.delete(endpointKey);
        }
        return pending;
    }
    return endpointSorts.get(endpointKey);
}

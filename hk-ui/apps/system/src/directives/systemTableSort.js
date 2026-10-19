import { cycleCurrentListSort, getCurrentListSort } from '@hk/core';
const states = new WeakMap();
function updateSortButtons(root) {
    const current = getCurrentListSort();
    root.querySelectorAll('thead th').forEach((header) => {
        const column = header.dataset.systemSortColumn;
        if (!column || header.classList.contains('system-table-operation-column')) {
            return;
        }
        let button = header.querySelector(':scope > .system-table-sort-button');
        if (!button) {
            button = document.createElement('button');
            button.type = 'button';
            button.className = 'system-table-sort-button';
            button.dataset.buttonAccessIgnore = 'true';
            header.append(button);
        }
        const direction = current?.column === column ? current.direction : undefined;
        const icon = direction === 'asc' ? '↑' : direction === 'desc' ? '↓' : '↕';
        const label = direction === 'asc' ? '升序，点击切换为降序' : direction === 'desc'
            ? '降序，点击取消排序' : '未排序，点击按升序排列';
        if (button.textContent !== icon) {
            button.textContent = icon;
        }
        button.classList.toggle('is-active', Boolean(direction));
        button.setAttribute('aria-label', label);
        button.title = label;
    });
}
function scheduleUpdate(root) {
    const state = states.get(root);
    if (!state || state.frameId) {
        return;
    }
    state.frameId = requestAnimationFrame(() => {
        state.frameId = 0;
        updateSortButtons(root);
    });
}
function mount(root) {
    const onClick = (event) => {
        const target = event.target instanceof Element
            ? event.target.closest('.system-table-sort-button')
            : null;
        if (!target || !root.contains(target)) {
            return;
        }
        const header = target.closest('th');
        const table = target.closest('table');
        const column = header?.dataset.systemSortColumn;
        if (!table || !column) {
            return;
        }
        event.preventDefault();
        event.stopPropagation();
        cycleCurrentListSort(column);
        updateSortButtons(root);
        table.dispatchEvent(new CustomEvent('system-table-sort-change', { bubbles: true }));
    };
    const state = {
        frameId: 0,
        observer: new MutationObserver(() => scheduleUpdate(root)),
        onClick
    };
    states.set(root, state);
    state.observer.observe(root, {
        attributes: true,
        attributeFilter: ['data-system-sort-column'],
        childList: true,
        subtree: true
    });
    root.addEventListener('click', onClick);
    scheduleUpdate(root);
}
function unmount(root) {
    const state = states.get(root);
    if (!state) {
        return;
    }
    state.observer.disconnect();
    root.removeEventListener('click', state.onClick);
    if (state.frameId) {
        cancelAnimationFrame(state.frameId);
    }
    states.delete(root);
}
export const vSystemTableSort = {
    mounted: mount,
    updated: scheduleUpdate,
    unmounted: unmount
};

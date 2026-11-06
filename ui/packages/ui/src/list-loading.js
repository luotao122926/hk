import './list-loading.css';
const states = new WeakMap();
const skeletonWidths = ['64%', '78%', '56%', '70%', '48%', '66%', '58%'];
function readOptions(value) {
    return typeof value === 'boolean'
        ? { loading: value, rows: 6 }
        : { loading: value.loading, rows: Math.max(1, Math.min(value.rows || 6, 6)) };
}
function createSkeleton() {
    const skeleton = document.createElement('div');
    skeleton.className = 'system-list-loading-skeleton';
    skeleton.setAttribute('aria-hidden', 'true');
    return skeleton;
}
function restoreTable(state) {
    state.skeleton.remove();
    state.table.classList.toggle('system-list-loading-empty', false);
    for (const [body, inert] of state.bodies) {
        body.inert = inert;
    }
    state.bodies.clear();
}
function updateTables(state, reveal = false) {
    const tables = Array.from(state.element.querySelectorAll('table'))
        .filter(table => !table.closest('[role="dialog"]'));
    for (const [table, entry] of state.tables) {
        if (!tables.includes(table)) {
            restoreTable(entry);
            state.resize.unobserve(table);
            state.tables.delete(table);
        }
    }
    for (const table of tables) {
        let entry = state.tables.get(table);
        if (!entry) {
            entry = { table, skeleton: createSkeleton(), bodies: new Map() };
            state.tables.set(table, entry);
            state.resize.observe(table);
        }
        const bodies = Array.from(table.tBodies);
        if (!state.loading) {
            restoreTable(entry);
            if (reveal) {
                for (const body of bodies) {
                    body.classList.add('system-list-loading-reveal');
                }
            }
            continue;
        }
        const headers = Array.from(table.tHead?.rows[0]?.cells || [])
            .filter(cell => cell.getBoundingClientRect().width > 0);
        if (!headers.length) {
            continue;
        }
        const hasData = bodies.some(body => Array.from(body.rows).some(row => row.cells.length > 1 || (headers.length === 1 && row.cells[0]?.colSpan === 1)));
        for (const body of bodies) {
            body.classList.toggle('system-list-loading-reveal', false);
            if (!entry.bodies.has(body)) {
                entry.bodies.set(body, body.inert);
            }
            body.inert = true;
        }
        table.classList.toggle('system-list-loading-empty', !hasData);
        if (hasData) {
            entry.skeleton.remove();
            continue;
        }
        const widths = headers.map(header => `${header.getBoundingClientRect().width}px`).join(' ');
        const signature = `${state.rows}:${widths}`;
        if (entry.skeleton.dataset.layout !== signature) {
            entry.skeleton.dataset.layout = signature;
            entry.skeleton.style.gridTemplateColumns = widths;
            entry.skeleton.style.width = `${table.getBoundingClientRect().width}px`;
            const cells = document.createDocumentFragment();
            for (let row = 0; row < state.rows; row++) {
                for (let column = 0; column < headers.length; column++) {
                    const cell = document.createElement('div');
                    cell.className = 'system-list-loading-cell';
                    const bar = document.createElement('span');
                    bar.style.width = skeletonWidths[(row + column) % skeletonWidths.length];
                    cell.append(bar);
                    cells.append(cell);
                }
            }
            entry.skeleton.replaceChildren(cells);
        }
        if (!entry.skeleton.isConnected) {
            table.after(entry.skeleton);
        }
    }
}
function applyLoading(state, value) {
    const options = readOptions(value);
    const reveal = state.loading && !options.loading;
    state.loading = options.loading;
    state.rows = options.rows;
    state.element.classList.toggle('system-list-loading-active', state.loading);
    state.element.setAttribute('aria-busy', String(state.loading));
    if (state.loading) {
        if (!state.progress.isConnected) {
            state.element.prepend(state.progress);
        }
    }
    else {
        state.progress.remove();
    }
    updateTables(state, reveal);
}
/** Lists share motion without changing their Vue-owned rows, permissions or requests. */
export const vSystemListLoading = {
    mounted(element, binding) {
        const progress = document.createElement('div');
        progress.className = 'system-list-loading-progress';
        progress.setAttribute('role', 'status');
        progress.setAttribute('aria-live', 'polite');
        const label = document.createElement('span');
        label.textContent = '正在加载数据...';
        progress.append(label);
        const schedule = () => {
            if (!state.frame) {
                state.frame = requestAnimationFrame(() => {
                    state.frame = 0;
                    updateTables(state);
                });
            }
        };
        const state = {
            element, loading: false, rows: 6, progress, tables: new Map(), frame: 0,
            busy: element.getAttribute('aria-busy'),
            observer: new MutationObserver(records => {
                const changed = records.some(record => {
                    if (record.type === 'attributes') {
                        return record.target instanceof HTMLTableCellElement && record.target.tagName === 'TH';
                    }
                    return !progress.contains(record.target)
                        && !record.target.closest?.('.system-list-loading-skeleton')
                        && Array.from([...record.addedNodes, ...record.removedNodes]).some(node => node !== progress && !(node instanceof Element && node.classList.contains('system-list-loading-skeleton')));
                });
                if (changed) {
                    schedule();
                }
            }),
            resize: new ResizeObserver(schedule)
        };
        states.set(element, state);
        state.observer.observe(element, { childList: true, subtree: true, attributes: true, attributeFilter: ['style', 'hidden', 'class'] });
        state.resize.observe(element);
        applyLoading(state, binding.value);
    },
    updated(element, binding) {
        const state = states.get(element);
        if (state) {
            applyLoading(state, binding.value);
        }
    },
    beforeUnmount(element) {
        const state = states.get(element);
        if (!state) {
            return;
        }
        state.observer.disconnect();
        state.resize.disconnect();
        cancelAnimationFrame(state.frame);
        state.progress.remove();
        for (const entry of state.tables.values()) {
            restoreTable(entry);
            for (const body of Array.from(entry.table.tBodies)) {
                body.classList.remove('system-list-loading-reveal');
            }
        }
        element.classList.remove('system-list-loading-active');
        if (state.busy === null) {
            element.removeAttribute('aria-busy');
        }
        else {
            element.setAttribute('aria-busy', state.busy);
        }
        states.delete(element);
    }
};

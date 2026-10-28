const views = new Map();

export function registerWorkflowBusinessView(code, view) {
    if (!/^[a-zA-Z][a-zA-Z0-9_-]{0,63}$/.test(code) || views.has(code)) {
        throw new Error('工作流业务页面编码非法或重复');
    }
    views.set(code, view);
}

export function getWorkflowBusinessView(code) {
    return code ? views.get(code) : undefined;
}

import type {Component} from 'vue'

/** 专用业务页面直接注册组件，禁止将服务器传入的字符串作为文件路径加载。 */
export interface WorkflowBusinessView {
    detail?: Component
    start?: Component
}

const views = new Map<string, WorkflowBusinessView>()

export function registerWorkflowBusinessView(code: string, view: WorkflowBusinessView): void {
    if (!/^[a-zA-Z][a-zA-Z0-9_-]{0,63}$/.test(code) || views.has(code)) {
        throw new Error('工作流业务页面编码非法或重复')
    }
    views.set(code, view)
}

export function getWorkflowBusinessView(code?: string): WorkflowBusinessView | undefined {
    return code ? views.get(code) : undefined
}

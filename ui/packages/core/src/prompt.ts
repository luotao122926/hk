export type PromptType = 'warn' | 'notice' | 'error'

export interface PromptOptions {
    title?: string
    confirmText?: string
    cancelText?: string
}

export interface PromptRequest {
    id: number
    type: PromptType
    title: string
    message: string
    confirmText: string
    cancelText: string
    showCancel: boolean
}

interface PendingPrompt {
    request: PromptRequest
    promise: Promise<boolean>
    resolve: (confirmed: boolean) => void
}

type PromptListener = (request: PromptRequest | null) => void

const listeners = new Set<PromptListener>()
const queue: PendingPrompt[] = []
let activePrompt: PendingPrompt | undefined
let nextPromptId = 1

const defaults: Record<PromptType, Pick<PromptRequest, 'title' | 'confirmText' | 'cancelText' | 'showCancel'>> = {
    warn: {title: '警告提示', confirmText: '我知道了', cancelText: '取消', showCancel: false},
    notice: {title: '请确认操作', confirmText: '确认', cancelText: '取消', showCancel: true},
    error: {title: '错误提示', confirmText: '确认', cancelText: '取消', showCancel: false}
}

function notifyListeners() {
    const request = activePrompt?.request || null
    listeners.forEach((listener) => listener(request))
}

function activateNextPrompt() {
    if (activePrompt || queue.length === 0) {
        return
    }
    activePrompt = queue.shift()
    notifyListeners()
}

function openPrompt(type: PromptType, message: unknown, options: PromptOptions = {}) {
    const normalizedMessage = String(message || defaults[type].title)
    const duplicate = [activePrompt, ...queue].find(
        (item) => item?.request.type === type && item.request.message === normalizedMessage
    )
    if (duplicate) {
        return duplicate.promise
    }

    let resolvePrompt!: (confirmed: boolean) => void
    const promise = new Promise<boolean>((resolve) => {
        resolvePrompt = resolve
    })
    const typeDefaults = defaults[type]
    queue.push({
        request: {
            id: nextPromptId++,
            type,
            title: options.title || typeDefaults.title,
            message: normalizedMessage,
            confirmText: options.confirmText || typeDefaults.confirmText,
            cancelText: options.cancelText || typeDefaults.cancelText,
            showCancel: typeDefaults.showCancel
        },
        promise,
        resolve: resolvePrompt
    })
    activateNextPrompt()
    return promise
}

export function showWarn(message: unknown, options?: PromptOptions) {
    return openPrompt('warn', message, options)
}

export function showNotice(message: unknown, options?: PromptOptions) {
    return openPrompt('notice', message, options)
}

export function showError(message: unknown, options?: PromptOptions) {
    return openPrompt('error', message, options)
}

export function subscribePrompt(listener: PromptListener) {
    listeners.add(listener)
    listener(activePrompt?.request || null)
    return () => listeners.delete(listener)
}

export function resolvePrompt(id: number, confirmed: boolean) {
    if (!activePrompt || activePrompt.request.id !== id) {
        return
    }
    const settledPrompt = activePrompt
    activePrompt = undefined
    notifyListeners()
    settledPrompt.resolve(confirmed)
    queueMicrotask(activateNextPrompt)
}


const listeners = new Set();
const queue = [];
let activePrompt;
let nextPromptId = 1;
const defaults = {
    warn: { title: '警告提示', confirmText: '我知道了', cancelText: '取消', showCancel: false },
    notice: { title: '请确认操作', confirmText: '确认', cancelText: '取消', showCancel: true },
    error: { title: '错误提示', confirmText: '确认', cancelText: '取消', showCancel: false }
};
function notifyListeners() {
    const request = activePrompt?.request || null;
    listeners.forEach((listener) => listener(request));
}
function activateNextPrompt() {
    if (activePrompt || queue.length === 0) {
        return;
    }
    activePrompt = queue.shift();
    notifyListeners();
}
function openPrompt(type, message, options = {}) {
    const normalizedMessage = String(message || defaults[type].title);
    const duplicate = [activePrompt, ...queue].find((item) => item?.request.type === type && item.request.message === normalizedMessage);
    if (duplicate) {
        return duplicate.promise;
    }
    let resolvePrompt;
    const promise = new Promise((resolve) => {
        resolvePrompt = resolve;
    });
    const typeDefaults = defaults[type];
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
    });
    activateNextPrompt();
    return promise;
}
export function showWarn(message, options) {
    return openPrompt('warn', message, options);
}
export function showNotice(message, options) {
    return openPrompt('notice', message, options);
}
export function showError(message, options) {
    return openPrompt('error', message, options);
}
export function subscribePrompt(listener) {
    listeners.add(listener);
    listener(activePrompt?.request || null);
    return () => listeners.delete(listener);
}
export function resolvePrompt(id, confirmed) {
    if (!activePrompt || activePrompt.request.id !== id) {
        return;
    }
    const settledPrompt = activePrompt;
    activePrompt = undefined;
    notifyListeners();
    settledPrompt.resolve(confirmed);
    queueMicrotask(activateNextPrompt);
}

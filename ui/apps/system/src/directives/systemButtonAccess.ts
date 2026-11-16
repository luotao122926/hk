import type {Directive} from 'vue'

export interface SystemButtonAccessState {
    buttonIds: Array<string | number>
    buttons: Array<{ btnId: string | number; name?: string }>
    loaded: boolean
    unrestricted: boolean
}

export const SYSTEM_BUTTON_ACCESS_KEY = Symbol('system-button-access')

const STRUCTURAL_LABELS = new Set(['取消', '关闭', '确定', '返回', '上一页', '下一页'])
const ACTION_ALIASES: Record<string, string[]> = {
    查询: ['查询', '详情', '查看', '重置', '刷新'],
    新增: ['新增', '添加', '创建'],
    修改: ['修改', '编辑', '启用', '停用', '保存排序'],
    删除: ['删除', '清空', '移除'],
    导入: ['导入'],
    导出: ['导出']
}

function normalize(value: unknown) {
    return String(value ?? '').replace(/\s+/g, '').trim()
}

function declaredNames(element: HTMLElement) {
    return String(element.dataset.buttonName || '')
        .split('|')
        .map(normalize)
        .filter(Boolean)
}

export function isSystemButtonDeclarationAllowed(
    buttonId: unknown,
    buttonNames: unknown,
    ignored: boolean,
    state: SystemButtonAccessState
) {
    if (ignored || state.unrestricted) {
        return true
    }
    if (!state.loaded) {
        return false
    }
    if (buttonId !== undefined && buttonId !== null && String(buttonId) !== '') {
        return state.buttonIds.some(id => String(id) === String(buttonId))
    }
    const names = String(buttonNames || '').split('|').map(normalize).filter(Boolean)
    return names.length > 0 && state.buttons.some(button => names.includes(normalize(button.name)))
}

function matchesButtonName(buttonName: string, label: string) {
    if (buttonName === label || buttonName.endsWith(label)) {
        return true
    }
    return Object.entries(ACTION_ALIASES).some(([permissionAction, labels]) =>
        buttonName.endsWith(permissionAction) && labels.some(actionLabel => label.includes(actionLabel))
    )
}

function isStructural(element: HTMLElement) {
    if (element.matches('[role="tab"]') && element.closest('[role="tablist"]')) {
        return true
    }
    if (element.matches('.system-more-actions__trigger, .system-tree-toggle, .resource-tree__expand, .system-select__trigger, .system-select__clear')) {
        return true
    }
    if (element.closest('[data-button-access-managed], [data-system-pagination], .system-history-tabs, .system-select, [role="dialog"], .system-dialog')) {
        return true
    }
    const label = normalize(element.getAttribute('aria-label') || element.textContent)
    return STRUCTURAL_LABELS.has(label) || element.dataset.buttonAccessIgnore === 'true'
}

export function isSystemButtonAllowed(element: HTMLElement, state: SystemButtonAccessState) {
    if (isStructural(element) || state.unrestricted) {
        return true
    }
    if (!state.loaded) {
        return false
    }
    const explicitId = element.dataset.buttonId
    const names = declaredNames(element)
    if (explicitId || names.length) {
        return isSystemButtonDeclarationAllowed(explicitId, names.join('|'), false, state)
    }
    const label = normalize(element.getAttribute('aria-label') || element.textContent)
    if (!label) {
        return true
    }
    return state.buttons.some(button => matchesButtonName(normalize(button.name), label))
}

function apply(root: HTMLElement, state: SystemButtonAccessState) {
    root.querySelectorAll<HTMLElement>('button, a[href], [role="button"]').forEach((element) => {
        if (isSystemButtonAllowed(element, state)) {
            element.removeAttribute('data-button-access-hidden')
            element.style.removeProperty('display')
        } else {
            element.dataset.buttonAccessHidden = 'true'
            element.style.display = 'none'
        }
    })
}

export const vSystemButtonAccess: Directive<HTMLElement, SystemButtonAccessState> = {
    mounted(el, binding) {
        apply(el, binding.value)
        const stateful = el as HTMLElement & {
            _systemButtonObserver?: MutationObserver;
            _systemButtonState?: SystemButtonAccessState
        }
        stateful._systemButtonState = binding.value
        const observer = new MutationObserver(() => stateful._systemButtonState && apply(el, stateful._systemButtonState))
        observer.observe(el, {childList: true, subtree: true})
        stateful._systemButtonObserver = observer
    },
    updated(el, binding) {
        ;(el as HTMLElement & { _systemButtonState?: SystemButtonAccessState })._systemButtonState = binding.value
        apply(el, binding.value)
    },
    unmounted(el) {
        const stateful = el as HTMLElement & {
            _systemButtonObserver?: MutationObserver;
            _systemButtonState?: SystemButtonAccessState
        }
        stateful._systemButtonObserver?.disconnect()
        delete stateful._systemButtonState
    }
}

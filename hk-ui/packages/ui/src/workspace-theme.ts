import {computed, type Ref, shallowRef, watch} from 'vue'
import {
    getWorkspaceThemePreference,
    saveWorkspaceThemePreference,
    type WorkspaceThemePreference,
    type WorkspaceThemeTokens
} from '@hk/core'

export interface WorkspaceTheme extends WorkspaceThemeTokens {
    id: string
    name: string
}

export const WORKSPACE_THEMES: readonly WorkspaceTheme[] = [
    {
        id: 'default',
        name: '默认',
        pageBackground: 'radial-gradient(circle at 86% 8%, rgba(34, 197, 94, 0.15), transparent 30%), linear-gradient(180deg, #f8fbff 0%, #eef4f7 100%)',
        menuBackground: 'radial-gradient(circle at 18% 8%, rgba(34, 197, 94, 0.16), transparent 34%), linear-gradient(180deg, #07111f 0%, #0b1726 62%, #111827 100%)',
        buttonBackground: '#0788b5',
        buttonText: '#ffffff',
        accent: '#0788b5',
        sidebarText: '#dbeafe',
        sidebarTextSoft: 'rgba(219, 234, 254, .68)',
        sidebarBorder: 'rgba(226, 232, 240, .1)',
        sidebarHover: 'rgba(255, 255, 255, .1)',
        sidebarActive: 'rgba(255, 255, 255, .12)'
    },
    {
        id: 'sky',
        name: '天空蓝',
        pageBackground: '#f1f8fd',
        menuBackground: '#eef8fc',
        buttonBackground: '#2b9ec6',
        buttonText: '#ffffff',
        accent: '#1689b5',
        sidebarText: '#244254',
        sidebarTextSoft: '#475569',
        sidebarBorder: 'rgba(148, 163, 184, .22)',
        sidebarHover: 'rgba(7, 136, 181, .08)',
        sidebarActive: 'rgba(7, 136, 181, .14)'
    },
    {
        id: 'mint',
        name: '薄荷绿',
        pageBackground: '#f2faf7',
        menuBackground: '#effaf6',
        buttonBackground: '#249a78',
        buttonText: '#ffffff',
        accent: '#168569',
        sidebarText: '#244254',
        sidebarTextSoft: '#475569',
        sidebarBorder: 'rgba(148, 163, 184, .22)',
        sidebarHover: 'rgba(36, 154, 120, .08)',
        sidebarActive: 'rgba(36, 154, 120, .14)'
    },
    {
        id: 'lavender',
        name: '淡紫灰',
        pageBackground: '#f7f6fb',
        menuBackground: '#f5f3fb',
        buttonBackground: '#7568b6',
        buttonText: '#ffffff',
        accent: '#6659a6',
        sidebarText: '#244254',
        sidebarTextSoft: '#475569',
        sidebarBorder: 'rgba(148, 163, 184, .22)',
        sidebarHover: 'rgba(117, 104, 182, .08)',
        sidebarActive: 'rgba(117, 104, 182, .14)'
    },
    {
        id: 'warm',
        name: '暖灰白',
        pageBackground: '#faf9f6',
        menuBackground: '#f8f7f3',
        buttonBackground: '#9a7455',
        buttonText: '#ffffff',
        accent: '#826044',
        sidebarText: '#244254',
        sidebarTextSoft: '#475569',
        sidebarBorder: 'rgba(148, 163, 184, .22)',
        sidebarHover: 'rgba(154, 116, 85, .08)',
        sidebarActive: 'rgba(154, 116, 85, .14)'
    }
]

const DEFAULT_THEME = WORKSPACE_THEMES[0]
const STORAGE_PREFIX = 'hk-workspace-theme:'

function storageKey(userId: string | number | null | undefined) {
    return `${STORAGE_PREFIX}${userId == null || String(userId).length === 0 ? 'guest' : String(userId)}`
}

function findTheme(id: string | null | undefined) {
    return WORKSPACE_THEMES.find((theme) => theme.id === id) || DEFAULT_THEME
}

function supportsThemeValue(property: 'background' | 'color', value: unknown, maxLength: number) {
    if (typeof value !== 'string' || value.length === 0 || value.length > maxLength) {
        return false
    }
    if (/(?:url|var|expression)\s*\(|[;{}]/i.test(value)) {
        return false
    }
    return typeof CSS === 'undefined' || typeof CSS.supports !== 'function' || CSS.supports(property, value)
}

function hasValidTokens(tokens: Partial<WorkspaceThemeTokens> | null | undefined): tokens is WorkspaceThemeTokens {
    if (!tokens) {
        return false
    }
    return supportsThemeValue('background', tokens.pageBackground, 512)
        && supportsThemeValue('background', tokens.menuBackground, 512)
        && supportsThemeValue('color', tokens.buttonBackground, 64)
        && supportsThemeValue('color', tokens.buttonText, 64)
        && supportsThemeValue('color', tokens.accent, 64)
        && supportsThemeValue('color', tokens.sidebarText, 64)
        && supportsThemeValue('color', tokens.sidebarTextSoft, 64)
        && supportsThemeValue('color', tokens.sidebarBorder, 64)
        && supportsThemeValue('color', tokens.sidebarHover, 64)
        && supportsThemeValue('color', tokens.sidebarActive, 64)
}

function resolveTheme(preference: Partial<WorkspaceThemePreference> | null | undefined,
                      fallback: WorkspaceTheme) {
    if (!preference?.themeId) {
        return fallback
    }
    const preset = findTheme(preference.themeId)
    if (!hasValidTokens(preference.tokens)) {
        return preset
    }
    return {
        id: preference.themeId,
        name: preference.themeName || preset.name,
        ...preference.tokens
    }
}

function toPreference(theme: WorkspaceTheme): WorkspaceThemePreference {
    const {id, name, ...tokens} = theme
    return {
        version: 1,
        themeId: id,
        themeName: name,
        tokens
    }
}

function themeSignature(theme: WorkspaceTheme) {
    return JSON.stringify(toPreference(theme))
}

function readTheme(userId: string | number | null | undefined) {
    if (typeof window === 'undefined') {
        return DEFAULT_THEME
    }
    try {
        const storedValue = window.localStorage.getItem(storageKey(userId))
        if (!storedValue) {
            return DEFAULT_THEME
        }
        if (!storedValue.trim().startsWith('{')) {
            return findTheme(storedValue)
        }
        return resolveTheme(JSON.parse(storedValue) as Partial<WorkspaceThemePreference>, DEFAULT_THEME)
    } catch {
        return DEFAULT_THEME
    }
}

function applyTheme(theme: WorkspaceTheme) {
    if (typeof document === 'undefined') {
        return
    }
    const root = document.documentElement
    root.style.setProperty('--hk-bg-color', theme.pageBackground)
    root.style.setProperty('--hk-sidebar-bg', theme.menuBackground)
    root.style.setProperty('--hk-primary', theme.buttonBackground)
    root.style.setProperty('--hk-primary-text', theme.buttonText)
    root.style.setProperty('--hk-accent', theme.accent)
    // 标准按钮的查询色与幽灵按钮底色由当前主题动态派生，避免组件内写死蓝绿色。
    root.style.setProperty('--hk-query-background', `linear-gradient(135deg, ${theme.accent} 0%, ${theme.buttonBackground} 100%)`)
    root.style.setProperty('--hk-query-border', theme.accent)
    root.style.setProperty('--hk-query-shadow', `0 5px 14px color-mix(in srgb, ${theme.accent} 18%, transparent)`)
    root.style.setProperty('--hk-ghost-background', `color-mix(in srgb, ${theme.buttonBackground} 6%, #ffffff)`)
    root.style.setProperty('--hk-ghost-border', `color-mix(in srgb, ${theme.buttonBackground} 38%, #ffffff)`)
    const primarySoft = /^#[0-9a-f]{6}$/i.test(theme.buttonBackground)
        ? `${theme.buttonBackground}18`
        : `color-mix(in srgb, ${theme.buttonBackground} 10%, transparent)`
    root.style.setProperty('--hk-primary-soft', primarySoft)
    root.style.setProperty('--hk-sidebar-text', theme.sidebarText)
    root.style.setProperty('--hk-sidebar-text-soft', theme.sidebarTextSoft)
    root.style.setProperty('--hk-sidebar-border', theme.sidebarBorder)
    root.style.setProperty('--hk-sidebar-hover', theme.sidebarHover)
    root.style.setProperty('--hk-sidebar-active', theme.sidebarActive)
    root.dataset.hkTheme = theme.id
}

export function useWorkspaceTheme(userId: Ref<string | number | null | undefined>) {
    const theme = shallowRef<WorkspaceTheme>(readTheme(userId.value))
    const savedTheme = shallowRef<WorkspaceTheme>(theme.value)
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    let loadVersion = 0

    function previewTheme(next: WorkspaceTheme) {
        theme.value = next
        applyTheme(next)
    }

    async function saveTheme() {
        if (saving.value) {
            return
        }
        saving.value = true
        try {
            await saveWorkspaceThemePreference(toPreference(theme.value))
            savedTheme.value = theme.value
            if (typeof window !== 'undefined') {
                try {
                    window.localStorage.setItem(
                        storageKey(userId.value),
                        JSON.stringify(toPreference(theme.value))
                    )
                } catch {
                    /* 服务端已保存成功时，本地缓存写入失败不影响持久化结果。 */
                }
            }
        } finally {
            saving.value = false
        }
    }

    function resetPreview() {
        theme.value = savedTheme.value
        applyTheme(savedTheme.value)
    }

    watch(userId, async (value) => {
        const currentVersion = ++loadVersion
        const fallback = readTheme(value)
        theme.value = fallback
        savedTheme.value = fallback
        applyTheme(fallback)
        if (value == null || String(value).length === 0) {
            return
        }

        loading.value = true
        try {
            const response = await getWorkspaceThemePreference()
            if (currentVersion !== loadVersion) {
                return
            }
            const next = resolveTheme(response.data, fallback)
            theme.value = next
            savedTheme.value = next
            applyTheme(next)
            if (response.data?.themeId && typeof window !== 'undefined') {
                try {
                    window.localStorage.setItem(storageKey(value), JSON.stringify(toPreference(next)))
                } catch {
                    /* 本地缓存仅用于接口不可用时兜底。 */
                }
            }
        } catch {
            /* 服务端读取失败时保留当前用户的本地缓存主题。 */
        } finally {
            if (currentVersion === loadVersion) {
                loading.value = false
            }
        }
    }, {immediate: true})

    return {
        theme,
        savedTheme,
        themes: WORKSPACE_THEMES,
        previewTheme,
        saveTheme,
        resetPreview,
        loading,
        saving,
        changed: computed(() => themeSignature(theme.value) !== themeSignature(savedTheme.value)),
        themeId: computed(() => theme.value.id)
    }
}

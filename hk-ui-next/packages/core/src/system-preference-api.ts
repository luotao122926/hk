import {request} from './request'

export interface WorkspaceThemeTokens {
    pageBackground: string
    menuBackground: string
    buttonBackground: string
    buttonText: string
    accent: string
    sidebarText: string
    sidebarTextSoft: string
    sidebarBorder: string
    sidebarHover: string
    sidebarActive: string
}

export interface WorkspaceThemePreference {
    version: number
    themeId: string
    themeName: string
    tokens: WorkspaceThemeTokens
}

export function getWorkspaceThemePreference() {
    return request<{ data?: Partial<WorkspaceThemePreference> }>({
        path: '/system/preference/workspace-theme',
        method: 'GET'
    })
}

export function saveWorkspaceThemePreference(preference: WorkspaceThemePreference) {
    return request<unknown>({
        path: '/system/preference/workspace-theme',
        method: 'PUT',
        body: JSON.stringify(preference)
    })
}

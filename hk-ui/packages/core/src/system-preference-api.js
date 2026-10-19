import { request } from './request';
export function getWorkspaceThemePreference() {
    return request({
        path: '/system/preference/workspace-theme',
        method: 'GET'
    });
}
export function saveWorkspaceThemePreference(preference) {
    return request({
        path: '/system/preference/workspace-theme',
        method: 'PUT',
        body: JSON.stringify(preference)
    });
}

import { getAccessToken, getLockRedirectPath, getUserProfile, isScreenLocked, setLockRedirectPath, setScreenLocked } from './storage';
export function hasAccessToken() {
    return Boolean(getAccessToken());
}
export function isLocked() {
    return isScreenLocked();
}
export function lockScreen(currentPath) {
    setLockRedirectPath(currentPath || '/workspace');
    setScreenLocked(true);
}
export function unlockScreenState() {
    setScreenLocked(false);
    setLockRedirectPath('/workspace');
}
export function getUnlockRedirectPath() {
    return getLockRedirectPath();
}
export function getUserType(profile = getUserProfile()) {
    return profile?.userType || profile?.user_type || '';
}
export function isSystemAccount(profile = getUserProfile()) {
    return getUserType(profile) === '00';
}
export function resolveAccountHome(profile = getUserProfile()) {
    const isSystem = isSystemAccount(profile);
    return new URL(isSystem ? 'workspace' : '', getApplicationOrigin(isSystem ? 'system' : 'platform')).href;
}
function getApplicationOrigin(app) {
    const configured = app === 'system'
        ? import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system'
        : import.meta.env.VITE_PLATFORM_APP_ORIGIN || '/hk';
    const browserOrigin = typeof window === 'undefined' ? 'http://localhost' : window.location.origin;
    return new URL(`${configured.replace(/\/$/, '')}/`, browserOrigin);
}
function normalizeRoutePath(path) {
    if (!path.startsWith('/') || path.startsWith('//')) {
        return '';
    }
    const route = new URL(path, 'http://route.local');
    if (/\/(?:login|register)\/?$/.test(route.pathname)) {
        return '';
    }
    return `${route.pathname}${route.search}${route.hash}`;
}
export function createLoginRedirect(app, routePath) {
    const path = normalizeRoutePath(routePath);
    if (path === '/') {
        return '';
    }
    return path ? JSON.stringify({ app, path }) : '';
}
export function createCurrentLoginRedirect() {
    if (typeof window === 'undefined') {
        return '';
    }
    const systemOrigin = getApplicationOrigin('system');
    const app = systemOrigin.origin === window.location.origin
        && window.location.pathname.startsWith(systemOrigin.pathname.replace(/\/$/, ''))
        ? 'system'
        : 'platform';
    const applicationOrigin = getApplicationOrigin(app);
    const basePath = applicationOrigin.pathname.replace(/\/$/, '');
    const routePath = basePath && window.location.pathname.startsWith(basePath)
        ? window.location.pathname.slice(basePath.length) || '/'
        : window.location.pathname;
    return createLoginRedirect(app, `${routePath}${window.location.search}${window.location.hash}`);
}
export function resolveLoginRedirect(target, baseOrigin) {
    if (typeof target !== 'string' || !target.trim()) {
        return '';
    }
    try {
        const parsed = JSON.parse(target);
        if (parsed.app !== 'platform' && parsed.app !== 'system') {
            return '';
        }
        const path = normalizeRoutePath(String(parsed.path || ''));
        if (!path) {
            return '';
        }
        return new URL(path.replace(/^\//, ''), getApplicationOrigin(parsed.app)).href;
    }
    catch {
        // 部署期间兼容旧的相对跳转地址，但禁止包含来源域名的 URL。
        const path = normalizeRoutePath(target);
        if (!path) {
            return '';
        }
        const origin = baseOrigin
            ? new URL(`${baseOrigin.replace(/\/$/, '')}/`, window.location.origin)
            : getApplicationOrigin('platform');
        return new URL(path.replace(/^\//, ''), origin).href;
    }
}

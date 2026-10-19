/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted, ref, shallowRef} from 'vue';
import {SystemPromptHost} from '@hk/ui';
import {
    createCurrentLoginRedirect,
    getInfo,
    getUserProfile,
    hasAccessToken,
    isSystemAccount,
    logout as logoutApi
} from '@hk/core';
import PlatformHome from './components/PlatformHome.vue';

const loading = shallowRef(true);
const errorMessage = shallowRef('');
const profile = ref(getUserProfile());
const permissionResource = ref(null);
const renderPlatform = shallowRef(false);

function getAuthLoginUrl() {
    const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth';
    return `${authAppOrigin.replace(/\/$/, '')}/login`;
}

function redirectToLogin() {
    const loginUrl = new URL(getAuthLoginUrl(), window.location.origin);
    if (window.location.pathname === loginUrl.pathname) {
        window.location.replace(loginUrl.href);
        return;
    }
    const redirect = createCurrentLoginRedirect();
    if (redirect) {
        loginUrl.searchParams.set('redirect', redirect);
    }
    window.location.replace(loginUrl.href);
}

function redirectSystemAccount(user) {
    if (!isSystemAccount(user)) {
        return false;
    }
    const systemAppOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system';
    window.location.replace(`${systemAppOrigin.replace(/\/$/, '')}/workspace`);
    return true;
}

async function handleLogout() {
    try {
        await logoutApi();
    } finally {
        window.location.replace(getAuthLoginUrl());
    }
}

async function bootstrapShell() {
    if (!hasAccessToken()) {
        redirectToLogin();
        return;
    }
    try {
        const response = await getInfo();
        profile.value = response.user;
        permissionResource.value = response.permissionResource || null;
        if (!redirectSystemAccount(response.user)) {
            renderPlatform.value = true;
        }
    } catch (error) {
        if (!hasAccessToken()) {
            redirectToLogin();
            return;
        }
        errorMessage.value = error instanceof Error ? error.message : '获取当前用户信息失败';
        renderPlatform.value = true;
    } finally {
        loading.value = false;
    }
}

onMounted(bootstrapShell);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
if (__VLS_ctx.renderPlatform) {
    // @ts-ignore
    [renderPlatform,];
    /** @type {[typeof PlatformHome, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(PlatformHome, new PlatformHome({
        ...{'onLogout': {}},
        errorMessage: (__VLS_ctx.errorMessage),
        loading: (__VLS_ctx.loading),
        permissionResource: (__VLS_ctx.permissionResource),
        profile: (__VLS_ctx.profile),
    }));
    const __VLS_1 = __VLS_0({
        ...{'onLogout': {}},
        errorMessage: (__VLS_ctx.errorMessage),
        loading: (__VLS_ctx.loading),
        permissionResource: (__VLS_ctx.permissionResource),
        profile: (__VLS_ctx.profile),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({logout: {}},
        {onLogout: (__VLS_ctx.handleLogout)});
    // @ts-ignore
    [errorMessage, loading, permissionResource, profile, handleLogout,];
    var __VLS_2;
}
const __VLS_7 = {}.SystemPromptHost;
/** @type {[typeof __VLS_components.SystemPromptHost, ]} */
;
// @ts-ignore
SystemPromptHost;
// @ts-ignore
const __VLS_8 = __VLS_asFunctionalComponent(__VLS_7, new __VLS_7({}));
const __VLS_9 = __VLS_8({}, ...__VLS_functionalComponentArgsRest(__VLS_8));
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

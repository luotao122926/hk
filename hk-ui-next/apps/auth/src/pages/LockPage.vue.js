/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { getUnlockRedirectPath, getUserProfile, logout, unlockScreen, unlockScreenState } from '@hk/core';
const router = useRouter();
const profile = getUserProfile();
const password = ref('');
const loading = ref(false);
const errorMessage = ref('');
const currentTime = ref('');
const currentDate = ref('');
let timer;
const displayName = computed(() => profile?.nickName || profile?.userName || '当前用户');
function syncClock() {
    const now = new Date();
    currentTime.value = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    currentDate.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
}
async function handleUnlock() {
    if (!password.value) {
        errorMessage.value = '请输入密码';
        return;
    }
    loading.value = true;
    try {
        await unlockScreen(password.value);
        unlockScreenState();
        await router.replace(getUnlockRedirectPath());
    }
    catch (error) {
        errorMessage.value = error instanceof Error ? error.message : '解锁失败';
        password.value = '';
    }
    finally {
        loading.value = false;
    }
}
async function handleLogout() {
    try {
        await logout();
    }
    finally {
        await router.replace('/login');
    }
}
onMounted(() => {
    syncClock();
    timer = window.setInterval(syncClock, 1000);
});
onBeforeUnmount(() => {
    if (timer) {
        window.clearInterval(timer);
    }
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['lock-input']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-input']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-input']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-input']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-input']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-logout']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "lock-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "lock-card" },
});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "lock-time" },
});
(__VLS_ctx.currentTime);
// @ts-ignore
[currentTime,];
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "lock-date" },
});
(__VLS_ctx.currentDate);
// @ts-ignore
[currentDate,];
__VLS_asFunctionalElement(__VLS_elements.h1, __VLS_elements.h1)({
    ...{ class: "lock-title" },
});
(__VLS_ctx.displayName);
// @ts-ignore
[displayName,];
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "lock-desc" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "lock-input" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{ onKeyup: (__VLS_ctx.handleUnlock) },
    placeholder: "请输入登录密码",
    type: "password",
});
(__VLS_ctx.password);
// @ts-ignore
[handleUnlock, password,];
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.handleUnlock) },
    disabled: (__VLS_ctx.loading),
});
// @ts-ignore
[handleUnlock, loading,];
(__VLS_ctx.loading ? '解锁中...' : '解锁');
// @ts-ignore
[loading,];
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "lock-error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.handleLogout) },
    ...{ class: "lock-logout" },
    type: "button",
});
// @ts-ignore
[handleLogout,];
/** @type {__VLS_StyleScopedClasses['lock-page']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-card']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-time']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-date']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-title']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-desc']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-input']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-error']} */ ;
/** @type {__VLS_StyleScopedClasses['lock-logout']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

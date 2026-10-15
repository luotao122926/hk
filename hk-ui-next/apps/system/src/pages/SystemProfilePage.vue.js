/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from '../components/SystemSelectField.vue';
import SystemButton from '../components/SystemButton.vue';
import { onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { AppShell } from '@hk/ui/shell';
import { formatDisplayTime, showError } from '@hk/core';
import { getService, runtimeEnv } from '@hk/config/runtime';
import { useSystemProfile } from '../composables/useSystemProfile';
const route = useRoute();
const router = useRouter();
const service = getService('system');
const { loading, saving, passwordSaving, avatarSaving, errorMessage, successMessage, passwordMessage, avatarMessage, profile, roleGroup, postGroup, activeTab, profileForm, passwordForm, displayName, avatarUrl, fetchProfile, submitProfile, submitPassword, uploadAvatar } = useSystemProfile();
function syncTabFromRoute() {
    activeTab.value = route.params.activeTab === 'password' ? 'password' : 'info';
}
async function handleProfileSubmit() {
    try {
        await submitProfile();
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '保存基本资料失败');
    }
}
async function handlePasswordSubmit() {
    try {
        await submitPassword();
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '修改密码失败');
    }
}
async function handleAvatarChange(event) {
    const input = event.target;
    const file = input.files?.[0];
    if (!file) {
        return;
    }
    try {
        await uploadAvatar(file);
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '更新头像失败');
    }
    finally {
        input.value = '';
    }
}
function switchTab(tab) {
    activeTab.value = tab;
    router.replace({ path: tab === 'password' ? '/profile/password' : '/profile/info' });
}
watch(() => route.params.activeTab, syncTabFromRoute, { immediate: true });
onMounted(fetchProfile);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['profile-meta']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-meta']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-meta']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-tabs']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-layout']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-grid']} */ ;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 个人中心`),
    dataButtonAccessManaged: true,
    description: "个人中心继续归属到 system 子应用，当前已经覆盖头像上传、基本资料维护和密码修改。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 个人中心`),
    dataButtonAccessManaged: true,
    description: "个人中心继续归属到 system 子应用，当前已经覆盖头像上传、基本资料维护和密码修改。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "profile-layout" },
});
__VLS_asFunctionalElement(__VLS_elements.aside, __VLS_elements.aside)({
    ...{ class: "hk-panel profile-side" },
});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{ class: "hk-eyebrow" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "avatar-card" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{ onChange: (__VLS_ctx.handleAvatarChange) },
    accept: "image/*",
    ...{ class: "avatar-input" },
    type: "file",
});
// @ts-ignore
[handleAvatarChange,];
if (__VLS_ctx.avatarUrl) {
    // @ts-ignore
    [avatarUrl,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "avatar-image-wrap" },
    });
    __VLS_asFunctionalElement(__VLS_elements.img)({
        src: (__VLS_ctx.avatarUrl),
        alt: "头像",
        ...{ class: "avatar-image" },
    });
    // @ts-ignore
    [avatarUrl,];
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "avatar-fallback" },
    });
    (__VLS_ctx.displayName.slice(0, 1));
    // @ts-ignore
    [displayName,];
}
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "avatar-tip" },
});
(__VLS_ctx.avatarSaving ? '上传中...' : '点击更换头像');
// @ts-ignore
[avatarSaving,];
if (__VLS_ctx.avatarMessage) {
    // @ts-ignore
    [avatarMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "profile-success" },
    });
    (__VLS_ctx.avatarMessage);
    // @ts-ignore
    [avatarMessage,];
}
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "profile-error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
__VLS_asFunctionalElement(__VLS_elements.ul, __VLS_elements.ul)({
    ...{ class: "profile-meta" },
});
__VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.profile?.userName || '-');
// @ts-ignore
[profile,];
__VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.profile?.phonenumber || '-');
// @ts-ignore
[profile,];
__VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.profile?.email || '-');
// @ts-ignore
[profile,];
__VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.profile?.dept?.deptName || '-');
// @ts-ignore
[profile,];
if (__VLS_ctx.postGroup) {
    // @ts-ignore
    [postGroup,];
    (__VLS_ctx.postGroup);
    // @ts-ignore
    [postGroup,];
}
__VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.roleGroup || '-');
// @ts-ignore
[roleGroup,];
__VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
(__VLS_ctx.formatDisplayTime(__VLS_ctx.profile?.createTime, 'yyyy-MM-dd'));
// @ts-ignore
[profile, formatDisplayTime,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "profile-side-actions" },
});
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    dataButtonName: "进入用户管理",
    variant: "ghost",
}));
const __VLS_7 = __VLS_6({
    ...{ 'onClick': {} },
    dataButtonName: "进入用户管理",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.router.push('/users');
            // @ts-ignore
            [router,];
        } });
const { default: __VLS_12 } = __VLS_8.slots;
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel profile-main" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "profile-tabs" },
});
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    variant: (__VLS_ctx.activeTab === 'info' ? 'primary' : 'ghost'),
    ...{ class: "profile-tab" },
    dataButtonName: "基本资料",
}));
const __VLS_14 = __VLS_13({
    ...{ 'onClick': {} },
    variant: (__VLS_ctx.activeTab === 'info' ? 'primary' : 'ghost'),
    ...{ class: "profile-tab" },
    dataButtonName: "基本资料",
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
let __VLS_16;
let __VLS_17;
const __VLS_18 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.switchTab('info');
            // @ts-ignore
            [activeTab, switchTab,];
        } });
const { default: __VLS_19 } = __VLS_15.slots;
var __VLS_15;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
// @ts-ignore
const __VLS_20 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{ 'onClick': {} },
    variant: (__VLS_ctx.activeTab === 'password' ? 'primary' : 'ghost'),
    ...{ class: "profile-tab" },
    dataButtonName: "修改密码",
}));
const __VLS_21 = __VLS_20({
    ...{ 'onClick': {} },
    variant: (__VLS_ctx.activeTab === 'password' ? 'primary' : 'ghost'),
    ...{ class: "profile-tab" },
    dataButtonName: "修改密码",
}, ...__VLS_functionalComponentArgsRest(__VLS_20));
let __VLS_23;
let __VLS_24;
const __VLS_25 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.switchTab('password');
            // @ts-ignore
            [activeTab, switchTab,];
        } });
const { default: __VLS_26 } = __VLS_22.slots;
var __VLS_22;
if (__VLS_ctx.activeTab === 'info') {
    // @ts-ignore
    [activeTab,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-form-wrap" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-form-head" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "hk-eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
        ...{ class: "hk-card-title" },
    });
    if (__VLS_ctx.successMessage) {
        // @ts-ignore
        [successMessage,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "profile-success" },
        });
        (__VLS_ctx.successMessage);
        // @ts-ignore
        [successMessage,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-form-grid" },
    });
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.profileForm.nickName),
        maxlength: "30",
        placeholder: "请输入用户昵称",
        type: "text",
    });
    // @ts-ignore
    [profileForm,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.profileForm.phonenumber),
        maxlength: "11",
        placeholder: "请输入手机号码",
        type: "text",
    });
    // @ts-ignore
    [profileForm,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        maxlength: "50",
        placeholder: "请输入邮箱地址",
        type: "email",
    });
    (__VLS_ctx.profileForm.email);
    // @ts-ignore
    [profileForm,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_27 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.profileForm.sex),
        options: ([{ value: '0', label: '男' }, { value: '1', label: '女' }]),
        placeholder: "请选择",
    }));
    const __VLS_28 = __VLS_27({
        modelValue: (__VLS_ctx.profileForm.sex),
        options: ([{ value: '0', label: '男' }, { value: '1', label: '女' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_27));
    // @ts-ignore
    [profileForm,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-actions" },
    });
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_31 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.saving || __VLS_ctx.loading),
        dataButtonName: "保存资料",
        variant: "primary",
    }));
    const __VLS_32 = __VLS_31({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.saving || __VLS_ctx.loading),
        dataButtonName: "保存资料",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_31));
    let __VLS_34;
    let __VLS_35;
    const __VLS_36 = ({ click: {} },
        { onClick: (__VLS_ctx.handleProfileSubmit) });
    const { default: __VLS_37 } = __VLS_33.slots;
    // @ts-ignore
    [saving, loading, handleProfileSubmit,];
    (__VLS_ctx.saving ? '保存中...' : '保存资料');
    // @ts-ignore
    [saving,];
    var __VLS_33;
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-form-wrap" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-form-head" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "hk-eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
        ...{ class: "hk-card-title" },
    });
    if (__VLS_ctx.passwordMessage) {
        // @ts-ignore
        [passwordMessage,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "profile-success" },
        });
        (__VLS_ctx.passwordMessage);
        // @ts-ignore
        [passwordMessage,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-form-grid" },
    });
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field profile-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        placeholder: "请输入旧密码",
        type: "password",
    });
    (__VLS_ctx.passwordForm.oldPassword);
    // @ts-ignore
    [passwordForm,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field profile-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        placeholder: "请输入新密码",
        type: "password",
    });
    (__VLS_ctx.passwordForm.newPassword);
    // @ts-ignore
    [passwordForm,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "profile-field profile-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        placeholder: "请再次输入新密码",
        type: "password",
    });
    (__VLS_ctx.passwordForm.confirmPassword);
    // @ts-ignore
    [passwordForm,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "profile-actions" },
    });
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.passwordSaving || __VLS_ctx.loading),
        dataButtonName: "修改密码",
        variant: "primary",
    }));
    const __VLS_39 = __VLS_38({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.passwordSaving || __VLS_ctx.loading),
        dataButtonName: "修改密码",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_38));
    let __VLS_41;
    let __VLS_42;
    const __VLS_43 = ({ click: {} },
        { onClick: (__VLS_ctx.handlePasswordSubmit) });
    const { default: __VLS_44 } = __VLS_40.slots;
    // @ts-ignore
    [loading, passwordSaving, handlePasswordSubmit,];
    (__VLS_ctx.passwordSaving ? '提交中...' : '修改密码');
    // @ts-ignore
    [passwordSaving,];
    var __VLS_40;
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['profile-layout']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-side']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['avatar-card']} */ ;
/** @type {__VLS_StyleScopedClasses['avatar-input']} */ ;
/** @type {__VLS_StyleScopedClasses['avatar-image-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['avatar-image']} */ ;
/** @type {__VLS_StyleScopedClasses['avatar-fallback']} */ ;
/** @type {__VLS_StyleScopedClasses['avatar-tip']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-success']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-error']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-meta']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-side-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-main']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-tabs']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-tab']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-tab']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-head']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-card-title']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-success']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-head']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-card-title']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-success']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-form-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['profile-actions']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

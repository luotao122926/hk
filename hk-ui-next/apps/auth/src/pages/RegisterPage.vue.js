/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onMounted, reactive, shallowRef } from 'vue';
import { useRouter } from 'vue-router';
import { register } from '@hk/core';
import AuthErrorMessage from '../components/AuthErrorMessage.vue';
import AuthFrame from '../components/AuthFrame.vue';
import { useCaptcha } from '../composables/useCaptcha';
const router = useRouter();
const { captchaEnabled, captchaImage, captchaUuid, refreshCaptcha } = useCaptcha();
const form = reactive({
    username: '',
    password: '',
    confirmPassword: '',
    code: ''
});
const loading = shallowRef(false);
const errorMessage = shallowRef('');
const successMessage = shallowRef('');
function validateForm() {
    if (!form.username.trim()) {
        return '请输入账号';
    }
    if (form.username.trim().length < 2 || form.username.trim().length > 20) {
        return '账号长度需要在 2 到 20 个字符之间';
    }
    if (!form.password) {
        return '请输入密码';
    }
    if (form.password !== form.confirmPassword) {
        return '两次输入的密码不一致';
    }
    if (captchaEnabled.value && !form.code.trim()) {
        return '请输入验证码';
    }
    return '';
}
async function handleSubmit() {
    errorMessage.value = validateForm();
    successMessage.value = '';
    if (errorMessage.value) {
        return;
    }
    loading.value = true;
    try {
        await register({
            username: form.username.trim(),
            password: form.password,
            confirmPassword: form.confirmPassword,
            code: form.code.trim(),
            uuid: captchaUuid.value
        });
        successMessage.value = `账号 ${form.username.trim()} 注册成功，请继续登录。`;
        setTimeout(() => {
            router.push('/login');
        }, 1200);
    }
    catch (error) {
        errorMessage.value = error instanceof Error ? error.message : '注册失败';
        form.code = '';
        await refreshCaptcha();
    }
    finally {
        loading.value = false;
    }
}
onMounted(refreshCaptcha);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {[typeof AuthFrame, typeof AuthFrame, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(AuthFrame, new AuthFrame({
    title: "注册",
}));
const __VLS_1 = __VLS_0({
    title: "注册",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
var __VLS_3 = {};
const { default: __VLS_4 } = __VLS_2.slots;
__VLS_asFunctionalElement(__VLS_elements.form, __VLS_elements.form)({
    ...{ onSubmit: (__VLS_ctx.handleSubmit) },
    ...{ class: "auth-form" },
});
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "auth-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "auth-field__label" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.form.username),
    autocomplete: "username",
    ...{ class: "auth-field__input" },
    placeholder: "请输入账号",
    type: "text",
});
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "auth-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "auth-field__label" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    autocomplete: "new-password",
    ...{ class: "auth-field__input" },
    placeholder: "请输入密码",
    type: "password",
});
(__VLS_ctx.form.password);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "auth-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "auth-field__label" },
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    autocomplete: "new-password",
    ...{ class: "auth-field__input" },
    placeholder: "请再次输入密码",
    type: "password",
});
(__VLS_ctx.form.confirmPassword);
// @ts-ignore
[form,];
if (__VLS_ctx.captchaEnabled) {
    // @ts-ignore
    [captchaEnabled,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "auth-captcha" },
    });
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "auth-field" },
        ...{ style: {} },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "auth-field__label" },
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.code),
        ...{ class: "auth-field__input" },
        placeholder: "请输入验证码",
        type: "text",
    });
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.refreshCaptcha) },
        'aria-label': "刷新验证码",
        ...{ class: "auth-captcha__preview" },
        type: "button",
    });
    // @ts-ignore
    [refreshCaptcha,];
    if (__VLS_ctx.captchaImage) {
        // @ts-ignore
        [captchaImage,];
        __VLS_asFunctionalElement(__VLS_elements.img)({
            src: (__VLS_ctx.captchaImage),
            alt: "验证码",
            ...{ class: "auth-captcha__image" },
        });
        // @ts-ignore
        [captchaImage,];
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    }
}
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    /** @type {[typeof AuthErrorMessage, ]} */ ;
    // @ts-ignore
    const __VLS_5 = __VLS_asFunctionalComponent(AuthErrorMessage, new AuthErrorMessage({
        message: (__VLS_ctx.errorMessage),
    }));
    const __VLS_6 = __VLS_5({
        message: (__VLS_ctx.errorMessage),
    }, ...__VLS_functionalComponentArgsRest(__VLS_5));
    // @ts-ignore
    [errorMessage,];
}
if (__VLS_ctx.successMessage) {
    // @ts-ignore
    [successMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "auth-success" },
        role: "status",
    });
    (__VLS_ctx.successMessage);
    // @ts-ignore
    [successMessage,];
}
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    disabled: (__VLS_ctx.loading),
    ...{ class: "auth-submit" },
    type: "submit",
});
// @ts-ignore
[loading,];
(__VLS_ctx.loading ? '提交中...' : '注册');
// @ts-ignore
[loading,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "auth-links" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
const __VLS_9 = {}.RouterLink;
/** @type {[typeof __VLS_components.RouterLink, typeof __VLS_components.RouterLink, ]} */ ;
// @ts-ignore
RouterLink;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent(__VLS_9, new __VLS_9({
    ...{ class: "auth-link" },
    to: "/login",
}));
const __VLS_11 = __VLS_10({
    ...{ class: "auth-link" },
    to: "/login",
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
const { default: __VLS_13 } = __VLS_12.slots;
var __VLS_12;
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['auth-form']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__label']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__input']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__label']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__input']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__label']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__input']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-captcha']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__label']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-field__input']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-captcha__preview']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-captcha__image']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-success']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-submit']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-links']} */ ;
/** @type {__VLS_StyleScopedClasses['auth-link']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};

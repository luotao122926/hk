/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import { formatDisplayTime } from '@hk/core';
const props = defineProps();
const emit = defineEmits();
const sexLabel = computed(() => {
    const value = String(props.user?.sex ?? '');
    if (value === '0') {
        return '男';
    }
    if (value === '1') {
        return '女';
    }
    if (value === '2') {
        return '未知';
    }
    return '-';
});
const statusLabel = computed(() => String(props.user?.status ?? '1') === '0' ? '启用' : '停用');
const roleNames = computed(() => {
    const ids = new Set(props.user?.roleIds || []);
    const names = props.roleOptions.filter((item) => ids.has(item.roleId)).map((item) => item.roleName);
    return names.length ? names.join(' / ') : '-';
});
const postNames = computed(() => {
    const ids = new Set(props.user?.postIds || []);
    const names = props.postOptions.filter((item) => ids.has(item.postId)).map((item) => item.postName);
    return names.length ? names.join(' / ') : '-';
});
const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)));
function canShowField(...codes) {
    return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code));
}
const hasBasicFields = computed(() => [
    ['nickName'],
    ['deptId', 'deptName', 'dept'],
    ['phonenumber'],
    ['email'],
    ['userName'],
    ['status'],
    ['postIds', 'postName', 'posts'],
    ['sex'],
    ['roleIds', 'roleName', 'roles']
].some((codes) => canShowField(...codes)));
const hasOtherFields = computed(() => [
    'createBy',
    'createTime',
    'updateBy',
    'updateTime',
    'loginIp',
    'loginDate',
    'remark'
].some((code) => canShowField(code)));
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-grid']} */ ;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "drawer-mask" },
    });
    __VLS_asFunctionalElement(__VLS_elements.aside, __VLS_elements.aside)({
        ...{ class: "drawer-panel" },
        'data-column-access-managed': true,
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "drawer-header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "drawer-eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
        ...{ class: "drawer-title" },
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            } },
        ...{ class: "drawer-close" },
    });
    if (__VLS_ctx.user) {
        // @ts-ignore
        [user,];
        if (__VLS_ctx.hasBasicFields) {
            // @ts-ignore
            [hasBasicFields,];
            __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
                ...{ class: "drawer-section" },
            });
            __VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({
                ...{ class: "drawer-section-title" },
            });
            __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                ...{ class: "drawer-grid" },
            });
            if (__VLS_ctx.canShowField('nickName')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.nickName || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('deptId', 'deptName', 'dept')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.dept?.deptName || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('phonenumber')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.phonenumber || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('email')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.email || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('userName')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.userName || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('status')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.statusLabel);
                // @ts-ignore
                [statusLabel,];
            }
            if (__VLS_ctx.canShowField('postIds', 'postName', 'posts')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.postNames);
                // @ts-ignore
                [postNames,];
            }
            if (__VLS_ctx.canShowField('sex')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.sexLabel);
                // @ts-ignore
                [sexLabel,];
            }
            if (__VLS_ctx.canShowField('roleIds', 'roleName', 'roles')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.roleNames);
                // @ts-ignore
                [roleNames,];
            }
        }
        if (__VLS_ctx.hasOtherFields) {
            // @ts-ignore
            [hasOtherFields,];
            __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
                ...{ class: "drawer-section" },
            });
            __VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({
                ...{ class: "drawer-section-title" },
            });
            __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                ...{ class: "drawer-grid" },
            });
            if (__VLS_ctx.canShowField('createBy')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.createBy || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('createTime')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.formatDisplayTime(__VLS_ctx.user.createTime));
                // @ts-ignore
                [user, formatDisplayTime,];
            }
            if (__VLS_ctx.canShowField('updateBy')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.updateBy || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('updateTime')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.formatDisplayTime(__VLS_ctx.user.updateTime));
                // @ts-ignore
                [user, formatDisplayTime,];
            }
            if (__VLS_ctx.canShowField('loginIp')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.loginIp || '-');
                // @ts-ignore
                [user,];
            }
            if (__VLS_ctx.canShowField('loginDate')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.formatDisplayTime(__VLS_ctx.user.loginDate));
                // @ts-ignore
                [user, formatDisplayTime,];
            }
            if (__VLS_ctx.canShowField('remark')) {
                // @ts-ignore
                [canShowField,];
                __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                    ...{ class: "drawer-item" },
                });
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (__VLS_ctx.user.remark || '-');
                // @ts-ignore
                [user,];
            }
        }
        if (!__VLS_ctx.hasBasicFields && !__VLS_ctx.hasOtherFields) {
            // @ts-ignore
            [hasBasicFields, hasOtherFields,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
                ...{ class: "drawer-empty" },
            });
        }
    }
}
/** @type {__VLS_StyleScopedClasses['drawer-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-header']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-title']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-close']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-section']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-section-title']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-section']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-section-title']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-item']} */ ;
/** @type {__VLS_StyleScopedClasses['drawer-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

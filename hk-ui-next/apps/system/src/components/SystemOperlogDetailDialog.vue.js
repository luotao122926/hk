/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import { formatDisplayTime } from '@hk/core';
const props = defineProps();
const emit = defineEmits();
const businessTypeLabel = computed(() => {
    const value = String(props.modelValue?.businessType ?? '');
    const map = {
        '0': '其它',
        '1': '新增',
        '2': '修改',
        '3': '删除',
        '4': '授权',
        '5': '导出',
        '6': '导入',
        '7': '强退',
        '8': '生成代码',
        '9': '清空数据'
    };
    return map[value] || value || '-';
});
const allowedColumnCodes = computed(() => new Set(props.columnCodes.map(String)));
function canShowField(...codes) {
    return props.unrestricted || codes.some((code) => allowedColumnCodes.value.has(code));
}
const hasBasicFields = computed(() => ['title', 'businessType', 'operTime', 'status']
    .some((code) => canShowField(code)));
const hasOperatorFields = computed(() => ['operName', 'deptName', 'operIp', 'operLocation']
    .some((code) => canShowField(code)));
const hasRequestFields = computed(() => ['requestMethod', 'operUrl', 'method', 'costTime']
    .some((code) => canShowField(code)));
const hasAuditFields = computed(() => ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark']
    .some((code) => canShowField(code)));
const canShowError = computed(() => canShowField('errorMsg')
    && String(props.modelValue?.status ?? '0') !== '0');
const hasVisibleFields = computed(() => hasBasicFields.value
    || hasOperatorFields.value
    || hasRequestFields.value
    || hasAuditFields.value
    || ['operParam', 'jsonResult'].some((code) => canShowField(code))
    || canShowError.value);
function formatJson(value) {
    if (!value) {
        return '无数据';
    }
    try {
        return JSON.stringify(JSON.parse(value), null, 2);
    }
    catch {
        return value;
    }
}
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
/** @type {__VLS_StyleScopedClasses['dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-card']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "dialog-mask" },
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{ class: "dialog-card" },
        'data-column-access-managed': true,
    });
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{ class: "dialog-header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "dialog-eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            } },
        ...{ class: "dialog-close" },
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "detail-grid" },
    });
    if (__VLS_ctx.hasBasicFields) {
        // @ts-ignore
        [hasBasicFields,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        if (__VLS_ctx.canShowField('title')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.title || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('businessType')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.businessTypeLabel);
            // @ts-ignore
            [businessTypeLabel,];
        }
        if (__VLS_ctx.canShowField('operTime')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.formatDisplayTime(__VLS_ctx.modelValue?.operTime));
            // @ts-ignore
            [modelValue, formatDisplayTime,];
        }
        if (__VLS_ctx.canShowField('status')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (String(__VLS_ctx.modelValue?.status ?? '1') === '0' ? '正常' : '异常');
            // @ts-ignore
            [modelValue,];
        }
    }
    if (__VLS_ctx.hasOperatorFields) {
        // @ts-ignore
        [hasOperatorFields,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        if (__VLS_ctx.canShowField('operName')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.operName || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('deptName')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.deptName || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('operIp')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.operIp || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('operLocation')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.operLocation || '-');
            // @ts-ignore
            [modelValue,];
        }
    }
    if (__VLS_ctx.hasRequestFields) {
        // @ts-ignore
        [hasRequestFields,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel detail-panel--full" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        if (__VLS_ctx.canShowField('requestMethod')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.requestMethod || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('operUrl')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.operUrl || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('method')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.method || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('costTime')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.costTime ?? 0);
            // @ts-ignore
            [modelValue,];
        }
    }
    if (__VLS_ctx.hasAuditFields) {
        // @ts-ignore
        [hasAuditFields,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        if (__VLS_ctx.canShowField('createBy')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.createBy || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('createTime')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.formatDisplayTime(__VLS_ctx.modelValue?.createTime));
            // @ts-ignore
            [modelValue, formatDisplayTime,];
        }
        if (__VLS_ctx.canShowField('updateBy')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.updateBy || '-');
            // @ts-ignore
            [modelValue,];
        }
        if (__VLS_ctx.canShowField('updateTime')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.formatDisplayTime(__VLS_ctx.modelValue?.updateTime));
            // @ts-ignore
            [modelValue, formatDisplayTime,];
        }
        if (__VLS_ctx.canShowField('remark')) {
            // @ts-ignore
            [canShowField,];
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (__VLS_ctx.modelValue?.remark || '-');
            // @ts-ignore
            [modelValue,];
        }
    }
    if (__VLS_ctx.canShowField('operParam')) {
        // @ts-ignore
        [canShowField,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel detail-panel--full" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        __VLS_asFunctionalElement(__VLS_elements.pre, __VLS_elements.pre)({
            ...{ class: "detail-code" },
        });
        (__VLS_ctx.formatJson(__VLS_ctx.modelValue?.operParam));
        // @ts-ignore
        [modelValue, formatJson,];
    }
    if (__VLS_ctx.canShowField('jsonResult')) {
        // @ts-ignore
        [canShowField,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel detail-panel--full" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        __VLS_asFunctionalElement(__VLS_elements.pre, __VLS_elements.pre)({
            ...{ class: "detail-code" },
        });
        (__VLS_ctx.formatJson(__VLS_ctx.modelValue?.jsonResult));
        // @ts-ignore
        [modelValue, formatJson,];
    }
    if (__VLS_ctx.canShowError) {
        // @ts-ignore
        [canShowError,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            ...{ class: "detail-panel detail-panel--full detail-panel--error" },
        });
        __VLS_asFunctionalElement(__VLS_elements.h4, __VLS_elements.h4)({});
        __VLS_asFunctionalElement(__VLS_elements.pre, __VLS_elements.pre)({
            ...{ class: "detail-code" },
        });
        (__VLS_ctx.modelValue?.errorMsg || '-');
        // @ts-ignore
        [modelValue,];
    }
    if (!__VLS_ctx.hasVisibleFields) {
        // @ts-ignore
        [hasVisibleFields,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "detail-empty" },
        });
    }
}
/** @type {__VLS_StyleScopedClasses['dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-card']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel--full']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel--full']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-code']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel--full']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-code']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel--full']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-panel--error']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-code']} */ ;
/** @type {__VLS_StyleScopedClasses['detail-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

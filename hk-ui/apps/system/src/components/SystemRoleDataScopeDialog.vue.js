/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataPermissionOperator, DataPermissionValueType} from '@hk/core';
import {computed, ref, shallowRef, watch} from 'vue';
import SystemDialog from './SystemDialog.vue';
import SystemButton from './SystemButton.vue';
import SystemSelectField from './SystemSelectField.vue';
import SystemDataScopeRuleEditor from './SystemDataScopeRuleEditor.vue';

const props = defineProps();
const emit = defineEmits();
const draft = ref([]);
const selected = shallowRef(null);
const localError = shallowRef('');
watch(() => props.rules, value => {
    draft.value = JSON.parse(JSON.stringify(value));
    selected.value = value.length ? 0 : null;
    localError.value = '';
}, {immediate: true});
const ruleOptions = computed(() => draft.value.map((rule, index) => ({
    value: index,
    label: rule.scopeName || '未命名规则'
})));

function addRule() {
    draft.value.push({scopeName: '', dataScope: '5', deptIds: [], includeChildren: false, status: '0', columns: []});
    selected.value = draft.value.length - 1;
}

function removeRule() {
    if (selected.value == null || !window.confirm('移除此权限规则？保存后生效。')) {
        return;
    }
    draft.value.splice(selected.value, 1);
    selected.value = draft.value.length ? Math.min(selected.value, draft.value.length - 1) : null;
}

function submit() {
    localError.value = '';
    for (const rule of draft.value) {
        if (!rule.scopeName.trim() || (rule.dataScope === '2' && !rule.deptIds.length)) {
            localError.value = '请填写每条权限名称；自定义范围必须选择部门';
            return;
        }
        for (const condition of rule.columns) {
            if (!props.metadata.pages.some(page => String(page.pageId) === String(condition.pageId))
                || !props.metadata.columns.some(column => String(column.pageId) === String(condition.pageId)
                    && String(column.columnId) === String(condition.columnId))) {
                localError.value = '规则中的页面或字段已无角色授权或不支持过滤，请重新选择或明确移除条件后保存';
                return;
            }
            if (!condition.pageId || !condition.columnId || !condition.operator
                || (condition.valueType === DataPermissionValueType.FIXED && !new Set([DataPermissionOperator.IS_NULL, DataPermissionOperator.IS_NOT_NULL]).has(condition.operator)
                    && (!condition.valueContent.length || condition.valueContent.some(value => !value.trim())))) {
                localError.value = '请补齐页面、字段、运算符及过滤值';
                return;
            }
        }
    }
    if (!draft.value.length && !window.confirm('取消全部数据授权后，受保护接口将拒绝访问，是否保存？')) {
        return;
    }
    emit('submit', draft.value.map(rule => ({
        ...rule,
        columns: rule.columns.map((condition, orderNum) => ({...condition, orderNum}))
    })));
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
/** @type {__VLS_StyleScopedClasses['scope-toolbar']} */
;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    loading: (__VLS_ctx.loading || !__VLS_ctx.ready),
    title: "数据权限",
    eyebrow: (__VLS_ctx.modelValue.roleName || '角色管理'),
    width: "min(960px, 100%)",
    confirmText: "保存数据权限",
}));
const __VLS_1 = __VLS_0({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    loading: (__VLS_ctx.loading || !__VLS_ctx.ready),
    title: "数据权限",
    eyebrow: (__VLS_ctx.modelValue.roleName || '角色管理'),
    width: "min(960px, 100%)",
    confirmText: "保存数据权限",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({close: {}},
    {
        onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [open, loading, ready, modelValue, emit,];
        }
    });
const __VLS_6 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submit)});
var __VLS_7 = {};
const {default: __VLS_8} = __VLS_2.slots;
// @ts-ignore
[submit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "scope-editor"},
});
if (__VLS_ctx.errorMessage || __VLS_ctx.localError) {
    // @ts-ignore
    [errorMessage, localError,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        role: "alert",
        ...{class: "system-dialog-error"},
    });
    (__VLS_ctx.localError || __VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage, localError,];
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "scope-toolbar"},
});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selected),
    options: (__VLS_ctx.ruleOptions),
    clearable: (false),
    disabled: (__VLS_ctx.loading || !__VLS_ctx.ready),
    placeholder: "选择权限规则",
}));
const __VLS_10 = __VLS_9({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selected),
    options: (__VLS_ctx.ruleOptions),
    clearable: (false),
    disabled: (__VLS_ctx.loading || !__VLS_ctx.ready),
    placeholder: "选择权限规则",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.selected = $event == null ? null : Number($event);
            // @ts-ignore
            [loading, ready, selected, selected, ruleOptions,];
        }
    });
var __VLS_11;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    variant: "secondary",
    disabled: (__VLS_ctx.loading),
}));
const __VLS_17 = __VLS_16({
    ...{'onClick': {}},
    variant: "secondary",
    disabled: (__VLS_ctx.loading),
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
let __VLS_19;
let __VLS_20;
const __VLS_21 = ({click: {}},
    {onClick: (__VLS_ctx.addRule)});
const {default: __VLS_22} = __VLS_18.slots;
// @ts-ignore
[loading, addRule,];
var __VLS_18;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_23 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    variant: "danger",
    disabled: (__VLS_ctx.loading || !__VLS_ctx.ready || __VLS_ctx.selected == null),
}));
const __VLS_24 = __VLS_23({
    ...{'onClick': {}},
    variant: "danger",
    disabled: (__VLS_ctx.loading || !__VLS_ctx.ready || __VLS_ctx.selected == null),
}, ...__VLS_functionalComponentArgsRest(__VLS_23));
let __VLS_26;
let __VLS_27;
const __VLS_28 = ({click: {}},
    {onClick: (__VLS_ctx.removeRule)});
const {default: __VLS_29} = __VLS_25.slots;
// @ts-ignore
[loading, ready, selected, removeRule,];
var __VLS_25;
if (__VLS_ctx.selected != null && __VLS_ctx.draft[__VLS_ctx.selected]) {
    // @ts-ignore
    [selected, selected, draft,];
    /** @type {[typeof SystemDataScopeRuleEditor, ]} */
    ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemDataScopeRuleEditor, new SystemDataScopeRuleEditor({
        ...{'onUpdate:modelValue': {}},
        key: (String(__VLS_ctx.draft[__VLS_ctx.selected].id || __VLS_ctx.selected)),
        modelValue: (__VLS_ctx.draft[__VLS_ctx.selected]),
        metadata: (__VLS_ctx.metadata),
        deptOptions: (__VLS_ctx.deptOptions),
        disabled: (__VLS_ctx.loading),
    }));
    const __VLS_31 = __VLS_30({
        ...{'onUpdate:modelValue': {}},
        key: (String(__VLS_ctx.draft[__VLS_ctx.selected].id || __VLS_ctx.selected)),
        modelValue: (__VLS_ctx.draft[__VLS_ctx.selected]),
        metadata: (__VLS_ctx.metadata),
        deptOptions: (__VLS_ctx.deptOptions),
        disabled: (__VLS_ctx.loading),
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!(__VLS_ctx.selected != null && __VLS_ctx.draft[__VLS_ctx.selected]))
                    return;
                __VLS_ctx.draft[__VLS_ctx.selected] = $event;
                // @ts-ignore
                [loading, selected, selected, selected, selected, draft, draft, draft, metadata, deptOptions,];
            }
        });
    var __VLS_32;
} else {
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
}
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['scope-editor']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */
;
/** @type {__VLS_StyleScopedClasses['scope-toolbar']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

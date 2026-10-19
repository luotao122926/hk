/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataPermissionOperator, DataPermissionValueType} from '@hk/core';
import {computed, shallowRef} from 'vue';
import SystemSelectField from './SystemSelectField.vue';
import SystemBooleanSwitch from './SystemBooleanSwitch.vue';
import SystemButton from './SystemButton.vue';
import SystemDataScopeConditionEditor from './SystemDataScopeConditionEditor.vue';

const props = defineProps();
const emit = defineEmits();
const initialPage = props.modelValue.columns[0]?.pageId;
const selectedPage = shallowRef(props.metadata.pages.some(page => String(page.pageId) === String(initialPage))
    ? String(initialPage) : null);
const pageOptions = computed(() => props.metadata.pages.map(item => ({
    value: String(item.pageId),
    label: item.pageName
})));
const canAddCondition = computed(() => props.metadata.columns.some(item => String(item.pageId) === String(selectedPage.value)));
const departments = computed(() => {
    const result = [];

    function walk(nodes, prefix = '') {
        nodes.forEach(node => {
            const label = prefix ? prefix + ' / ' + node.label : node.label;
            result.push({value: node.id, label});
            walk(node.children || [], label);
        });
    }

    walk(props.deptOptions);
    return result;
});
const scopeOptions = computed(() => [
    {value: '1', label: '全部范围'}, {value: '2', label: '自定义部门'}, {value: '3', label: '本部门'},
    {value: '4', label: '本部门及下级'}, {value: '5', label: '仅本人'}
]);

function update(patch) {
    emit('update:modelValue', {...props.modelValue, ...patch});
}

function updateCondition(index, condition) {
    const columns = [...props.modelValue.columns];
    columns[index] = condition;
    update({columns});
}

function addCondition() {
    update({
        columns: [...props.modelValue.columns, {
            pageId: selectedPage.value || undefined,
            operator: DataPermissionOperator.EQ,
            valueType: DataPermissionValueType.FIXED,
            valueContent: [],
            valueLabels: []
        }]
    });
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "rule-editor"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-grid"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{
        onInput: (...[$event]) => {
            __VLS_ctx.update({scopeName: $event.target.value});
            // @ts-ignore
            [update,];
        }
    },
    value: (__VLS_ctx.modelValue.scopeName),
    disabled: (__VLS_ctx.disabled),
    maxlength: "100",
});
// @ts-ignore
[modelValue, disabled,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue.dataScope),
    options: (__VLS_ctx.scopeOptions),
    clearable: (false),
    disabled: (__VLS_ctx.disabled),
}));
const __VLS_1 = __VLS_0({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue.dataScope),
    options: (__VLS_ctx.scopeOptions),
    clearable: (false),
    disabled: (__VLS_ctx.disabled),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.update({dataScope: String($event)});
            // @ts-ignore
            [update, modelValue, disabled, scopeOptions,];
        }
    });
var __VLS_2;
if (__VLS_ctx.modelValue.dataScope === '2') {
    // @ts-ignore
    [modelValue,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "system-dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */
    ;
    // @ts-ignore
    const __VLS_7 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue.deptIds),
        options: (__VLS_ctx.departments),
        multiple: true,
        disabled: (__VLS_ctx.disabled),
    }));
    const __VLS_8 = __VLS_7({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue.deptIds),
        options: (__VLS_ctx.departments),
        multiple: true,
        disabled: (__VLS_ctx.disabled),
    }, ...__VLS_functionalComponentArgsRest(__VLS_7));
    let __VLS_10;
    let __VLS_11;
    const __VLS_12 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!(__VLS_ctx.modelValue.dataScope === '2'))
                    return;
                __VLS_ctx.update({deptIds: Array.isArray($event) ? $event : []});
                // @ts-ignore
                [update, modelValue, disabled, departments,];
            }
        });
    var __VLS_9;
}
if (__VLS_ctx.modelValue.dataScope === '2') {
    // @ts-ignore
    [modelValue,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "system-dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemBooleanSwitch, ]} */
    ;
    // @ts-ignore
    const __VLS_14 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue.includeChildren),
        activeValue: (true),
        inactiveValue: (false),
        disabled: (__VLS_ctx.disabled),
    }));
    const __VLS_15 = __VLS_14({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue.includeChildren),
        activeValue: (true),
        inactiveValue: (false),
        disabled: (__VLS_ctx.disabled),
    }, ...__VLS_functionalComponentArgsRest(__VLS_14));
    let __VLS_17;
    let __VLS_18;
    const __VLS_19 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!(__VLS_ctx.modelValue.dataScope === '2'))
                    return;
                __VLS_ctx.update({includeChildren: Boolean($event)});
                // @ts-ignore
                [update, modelValue, disabled,];
            }
        });
    var __VLS_16;
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */
;
// @ts-ignore
const __VLS_21 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue.status),
    activeValue: "0",
    inactiveValue: "1",
    activeLabel: "启用",
    inactiveLabel: "停用",
    disabled: (__VLS_ctx.disabled),
}));
const __VLS_22 = __VLS_21({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue.status),
    activeValue: "0",
    inactiveValue: "1",
    activeLabel: "启用",
    inactiveLabel: "停用",
    disabled: (__VLS_ctx.disabled),
}, ...__VLS_functionalComponentArgsRest(__VLS_21));
let __VLS_24;
let __VLS_25;
const __VLS_26 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.update({status: String($event)});
            // @ts-ignore
            [update, modelValue, disabled,];
        }
    });
var __VLS_23;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{
        onInput: (...[$event]) => {
            __VLS_ctx.update({remark: $event.target.value});
            // @ts-ignore
            [update,];
        }
    },
    value: (__VLS_ctx.modelValue.remark),
    disabled: (__VLS_ctx.disabled),
    maxlength: "500",
});
// @ts-ignore
[modelValue, disabled,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-grid"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_28 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selectedPage),
    options: (__VLS_ctx.pageOptions),
    disabled: (__VLS_ctx.disabled),
}));
const __VLS_29 = __VLS_28({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selectedPage),
    options: (__VLS_ctx.pageOptions),
    disabled: (__VLS_ctx.disabled),
}, ...__VLS_functionalComponentArgsRest(__VLS_28));
let __VLS_31;
let __VLS_32;
const __VLS_33 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.selectedPage = $event == null ? null : String($event);
            // @ts-ignore
            [disabled, selectedPage, selectedPage, pageOptions,];
        }
    });
var __VLS_30;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_35 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    variant: "secondary",
    disabled: (__VLS_ctx.disabled || !__VLS_ctx.canAddCondition),
}));
const __VLS_36 = __VLS_35({
    ...{'onClick': {}},
    variant: "secondary",
    disabled: (__VLS_ctx.disabled || !__VLS_ctx.canAddCondition),
}, ...__VLS_functionalComponentArgsRest(__VLS_35));
let __VLS_38;
let __VLS_39;
const __VLS_40 = ({click: {}},
    {onClick: (__VLS_ctx.addCondition)});
const {default: __VLS_41} = __VLS_37.slots;
// @ts-ignore
[disabled, canAddCondition, addCondition,];
var __VLS_37;
if (!__VLS_ctx.modelValue.columns.length) {
    // @ts-ignore
    [modelValue,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
}
if (__VLS_ctx.selectedPage && !__VLS_ctx.canAddCondition) {
    // @ts-ignore
    [selectedPage, canAddCondition,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
}
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
for (const [condition, index] of __VLS_getVForSourceType((__VLS_ctx.modelValue.columns))) {
    // @ts-ignore
    [modelValue,];
    /** @type {[typeof SystemDataScopeConditionEditor, ]} */
    ;
    // @ts-ignore
    const __VLS_42 = __VLS_asFunctionalComponent(SystemDataScopeConditionEditor, new SystemDataScopeConditionEditor({
        ...{'onUpdate:modelValue': {}},
        ...{'onRemove': {}},
        key: (condition.id || index),
        modelValue: (condition),
        metadata: (__VLS_ctx.metadata),
        disabled: (__VLS_ctx.disabled),
    }));
    const __VLS_43 = __VLS_42({
        ...{'onUpdate:modelValue': {}},
        ...{'onRemove': {}},
        key: (condition.id || index),
        modelValue: (condition),
        metadata: (__VLS_ctx.metadata),
        disabled: (__VLS_ctx.disabled),
    }, ...__VLS_functionalComponentArgsRest(__VLS_42));
    let __VLS_45;
    let __VLS_46;
    const __VLS_47 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                __VLS_ctx.updateCondition(index, $event);
                // @ts-ignore
                [disabled, metadata, updateCondition,];
            }
        });
    const __VLS_48 = ({remove: {}},
        {
            onRemove: (...[$event]) => {
                __VLS_ctx.update({columns: __VLS_ctx.modelValue.columns.filter((_, position) => position !== index)});
                // @ts-ignore
                [update, modelValue,];
            }
        });
    var __VLS_44;
}
/** @type {__VLS_StyleScopedClasses['rule-editor']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

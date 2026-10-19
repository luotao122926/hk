/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataType} from '@hk/core';
import {computed} from 'vue';
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue';
import WorkflowDynamicField from '../form/WorkflowDynamicField.vue';
import WorkflowUserSelect from './WorkflowUserSelect.vue';

const edges = defineModel('edges', {required: true});
const props = defineProps();
const branches = computed(() => edges.value.filter(edge => edge.source === props.node.nodeId && (!props.selectedEdgeId || edge.id === props.selectedEdgeId)));
const priorityOptions = computed(() => edges.value.filter(edge => edge.source === props.node.nodeId && !edge.defaultFlow).map((_, index) => ({
    value: index,
    label: `优先级${index + 1}`
})));

function priority(edge) {
    return edges.value.filter(item => item.source === edge.source && !item.defaultFlow).indexOf(edge);
}

function setPriority(edge, value) {
    const routes = edges.value.filter(item => item.source === edge.source);
    routes.splice(routes.indexOf(edge), 1);
    routes.splice(Number(value), 0, edge);
    let index = 0;
    edges.value = edges.value.map(item => item.source === edge.source ? routes[index++] : item);
}

const fieldOptions = computed(() => props.fields.filter(field => !['description', 'date-range', 'datetime-range'].includes(field.component))
    .map(field => ({value: field.key, label: field.label})));
const labels = {
    EQ: '等于',
    NE: '不等于',
    GT: '大于',
    GTE: '大于等于',
    LT: '小于',
    LTE: '小于等于',
    CONTAINS: '包含',
    NOT_CONTAINS: '不包含'
};

function field(edge) {
    return props.fields.find(item => item.key === edge.condition?.field);
}

function operators(edge) {
    const selected = field(edge);
    const values = selected && new Set([DataType.NUMBER, DataType.DATE, DataType.DATETIME]).has(selected.dataType)
        ? ['EQ', 'NE', 'GT', 'GTE', 'LT', 'LTE']
        : selected && (selected.dataType === DataType.STRING || ['user', 'users', 'checkbox', 'departments'].includes(selected.component))
            ? ['EQ', 'NE', 'CONTAINS', 'NOT_CONTAINS'] : ['EQ', 'NE'];
    return values.map(value => ({value, label: labels[value]}));
}

function update(edge, changes) {
    edges.value = edges.value.map(item => item === edge ? {...item, ...changes} : item);
}

function selectField(edge, key) {
    update(edge, {
        defaultFlow: false,
        condition: key ? {field: String(key), operator: 'EQ', value: undefined} : undefined
    });
}

function setCondition(edge, changes) {
    if (edge.condition) {
        update(edge, {condition: {...edge.condition, ...changes}});
    }
}

function valueField(edge) {
    const selected = field(edge);
    const component = ['users', 'user', 'checkbox', 'radio', 'departments', 'department'].includes(selected.component)
        ? 'select'
        : selected.component;
    return {
        key: selected.key,
        label: selected.label,
        dataType: selected.dataType,
        component,
        dataSource: selected.dataSource,
        props: {...selected.props, min: undefined, max: undefined, minLength: undefined, maxLength: undefined}
    };
}

function setDefault(edge, checked) {
    edges.value = edges.value.map(item => item.source === edge.source
        ? {
            ...item,
            defaultFlow: item === edge && checked,
            condition: item === edge && checked ? undefined : item.condition
        } : item);
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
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
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "workflow-branch-editor"},
});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
    ...{class: "workflow-branch-editor__hint"},
});
(__VLS_ctx.node.nodeType === 'PARALLEL' ? '执行所有匹配的分支；未配置条件的分支始终执行。' : '按连线顺序执行首个匹配分支；可设置一条默认分支。');
// @ts-ignore
[node,];
if (!__VLS_ctx.branches.length) {
    // @ts-ignore
    [branches,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "workflow-branch-editor__hint"},
    });
}
for (const [edge] of __VLS_getVForSourceType((__VLS_ctx.branches))) {
    // @ts-ignore
    [branches,];
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        key: (edge.target),
        ...{class: "workflow-branch-editor__route"},
    });
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    (__VLS_ctx.nodes.find(item => item.branchEdgeId === edge.id)?.label || edge.label || __VLS_ctx.nodes.find(item => item.nodeId === edge.target)?.label || edge.target);
    // @ts-ignore
    [nodes, nodes,];
    if (__VLS_ctx.node.nodeType === 'CONDITION' && !edge.defaultFlow) {
        // @ts-ignore
        [node,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{class: "workflow-field"},
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        /** @type {[typeof SystemSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.priority(edge)),
            options: (__VLS_ctx.priorityOptions),
            clearable: (false),
        }));
        const __VLS_1 = __VLS_0({
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.priority(edge)),
            options: (__VLS_ctx.priorityOptions),
            clearable: (false),
        }, ...__VLS_functionalComponentArgsRest(__VLS_0));
        let __VLS_3;
        let __VLS_4;
        const __VLS_5 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!(__VLS_ctx.node.nodeType === 'CONDITION' && !edge.defaultFlow))
                        return;
                    __VLS_ctx.setPriority(edge, $event);
                    // @ts-ignore
                    [priority, priorityOptions, setPriority,];
                }
            });
        var __VLS_2;
    }
    if (__VLS_ctx.node.nodeType === 'CONDITION') {
        // @ts-ignore
        [node,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{class: "workflow-branch-editor__default"},
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onChange: (...[$event]) => {
                    if (!(__VLS_ctx.node.nodeType === 'CONDITION'))
                        return;
                    __VLS_ctx.setDefault(edge, $event.target.checked);
                    // @ts-ignore
                    [setDefault,];
                }
            },
            type: "checkbox",
            checked: (edge.defaultFlow),
        });
    }
    if (!edge.defaultFlow) {
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{class: "workflow-field"},
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        /** @type {[typeof SystemSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_7 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            ...{'onUpdate:modelValue': {}},
            modelValue: (edge.condition?.field),
            options: (__VLS_ctx.fieldOptions),
            placeholder: "请选择判断字段",
        }));
        const __VLS_8 = __VLS_7({
            ...{'onUpdate:modelValue': {}},
            modelValue: (edge.condition?.field),
            options: (__VLS_ctx.fieldOptions),
            placeholder: "请选择判断字段",
        }, ...__VLS_functionalComponentArgsRest(__VLS_7));
        let __VLS_10;
        let __VLS_11;
        const __VLS_12 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!(!edge.defaultFlow))
                        return;
                    __VLS_ctx.selectField(edge, $event);
                    // @ts-ignore
                    [fieldOptions, selectField,];
                }
            });
        var __VLS_9;
        if (__VLS_ctx.field(edge)) {
            // @ts-ignore
            [field,];
            __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
                ...{class: "workflow-field"},
            });
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            /** @type {[typeof SystemSelectField, ]} */
            ;
            // @ts-ignore
            const __VLS_14 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
                ...{'onUpdate:modelValue': {}},
                modelValue: (edge.condition?.operator),
                options: (__VLS_ctx.operators(edge)),
                clearable: (false),
            }));
            const __VLS_15 = __VLS_14({
                ...{'onUpdate:modelValue': {}},
                modelValue: (edge.condition?.operator),
                options: (__VLS_ctx.operators(edge)),
                clearable: (false),
            }, ...__VLS_functionalComponentArgsRest(__VLS_14));
            let __VLS_17;
            let __VLS_18;
            const __VLS_19 = ({'update:modelValue': {}},
                {
                    'onUpdate:modelValue': (...[$event]) => {
                        if (!(!edge.defaultFlow))
                            return;
                        if (!(__VLS_ctx.field(edge)))
                            return;
                        __VLS_ctx.setCondition(edge, {operator: $event});
                        // @ts-ignore
                        [operators, setCondition,];
                    }
                });
            var __VLS_16;
            __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
                ...{class: "workflow-field"},
            });
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            if (['user', 'users'].includes(__VLS_ctx.field(edge).component)) {
                // @ts-ignore
                [field,];
                /** @type {[typeof WorkflowUserSelect, ]} */
                ;
                // @ts-ignore
                const __VLS_21 = __VLS_asFunctionalComponent(WorkflowUserSelect, new WorkflowUserSelect({
                    ...{'onUpdate:modelValue': {}},
                    modelValue: edge.condition?.value,
                }));
                const __VLS_22 = __VLS_21({
                    ...{'onUpdate:modelValue': {}},
                    modelValue: edge.condition?.value,
                }, ...__VLS_functionalComponentArgsRest(__VLS_21));
                let __VLS_24;
                let __VLS_25;
                const __VLS_26 = ({'update:modelValue': {}},
                    {
                        'onUpdate:modelValue': (...[$event]) => {
                            if (!(!edge.defaultFlow))
                                return;
                            if (!(__VLS_ctx.field(edge)))
                                return;
                            if (!(['user', 'users'].includes(__VLS_ctx.field(edge).component)))
                                return;
                            __VLS_ctx.setCondition(edge, {value: $event});
                            // @ts-ignore
                            [setCondition,];
                        }
                    });
                var __VLS_23;
            } else if (new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(__VLS_ctx.field(edge).dataType)) {
                // @ts-ignore
                [field, DataType, DataType,];
                /** @type {[typeof SystemDatePicker, ]} */
                ;
                // @ts-ignore
                const __VLS_28 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
                    ...{'onUpdate:modelValue': {}},
                    modelValue: (String(edge.condition?.value ?? '')),
                    type: (__VLS_ctx.field(edge).dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
                }));
                const __VLS_29 = __VLS_28({
                    ...{'onUpdate:modelValue': {}},
                    modelValue: (String(edge.condition?.value ?? '')),
                    type: (__VLS_ctx.field(edge).dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
                }, ...__VLS_functionalComponentArgsRest(__VLS_28));
                let __VLS_31;
                let __VLS_32;
                const __VLS_33 = ({'update:modelValue': {}},
                    {
                        'onUpdate:modelValue': (...[$event]) => {
                            if (!(!edge.defaultFlow))
                                return;
                            if (!(__VLS_ctx.field(edge)))
                                return;
                            if (!!(['user', 'users'].includes(__VLS_ctx.field(edge).component)))
                                return;
                            if (!(new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(__VLS_ctx.field(edge).dataType)))
                                return;
                            __VLS_ctx.setCondition(edge, {value: $event});
                            // @ts-ignore
                            [field, setCondition, DataType,];
                        }
                    });
                var __VLS_30;
            } else {
                /** @type {[typeof WorkflowDynamicField, ]} */
                ;
                // @ts-ignore
                const __VLS_35 = __VLS_asFunctionalComponent(WorkflowDynamicField, new WorkflowDynamicField({
                    ...{'onUpdate:modelValue': {}},
                    field: (__VLS_ctx.valueField(edge)),
                    modelValue: (edge.condition?.value),
                    enumServicePrefix: (__VLS_ctx.enumServicePrefix),
                }));
                const __VLS_36 = __VLS_35({
                    ...{'onUpdate:modelValue': {}},
                    field: (__VLS_ctx.valueField(edge)),
                    modelValue: (edge.condition?.value),
                    enumServicePrefix: (__VLS_ctx.enumServicePrefix),
                }, ...__VLS_functionalComponentArgsRest(__VLS_35));
                let __VLS_38;
                let __VLS_39;
                const __VLS_40 = ({'update:modelValue': {}},
                    {
                        'onUpdate:modelValue': (...[$event]) => {
                            if (!(!edge.defaultFlow))
                                return;
                            if (!(__VLS_ctx.field(edge)))
                                return;
                            if (!!(['user', 'users'].includes(__VLS_ctx.field(edge).component)))
                                return;
                            if (!!(new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(__VLS_ctx.field(edge).dataType)))
                                return;
                            __VLS_ctx.setCondition(edge, {value: $event});
                            // @ts-ignore
                            [setCondition, valueField, enumServicePrefix,];
                        }
                    });
                var __VLS_37;
            }
        }
    }
}
/** @type {__VLS_StyleScopedClasses['workflow-branch-editor']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-branch-editor__hint']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-branch-editor__hint']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-branch-editor__route']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-branch-editor__default']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

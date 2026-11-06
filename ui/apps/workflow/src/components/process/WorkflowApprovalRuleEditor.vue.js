import {computed, watch} from 'vue';
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';
import WorkflowUserSelect from './WorkflowUserSelect.vue';

const props = defineProps();
const userIds = computed(() => (props.node.assigneeRuleParams?.userIds || []).map(String));

function updateUsers(value) {
    if (!props.node.assigneeRuleParams) {
        props.node.assigneeRuleParams = {};
    }
    const ids = value == null ? [] : (Array.isArray(value) ? value : [value]).map(String);
    props.node.assigneeRuleParams.userIds = props.node.nodeType === 'APPROVAL' ? ids.slice(0, 1) : ids;
}

watch(() => [props.node, props.node.assigneeRuleCode], () => {
    if (props.node.nodeType === 'APPROVAL' && props.node.assigneeRuleCode === 'SPECIFIED_USERS' && userIds.value.length > 1) {
        updateUsers(userIds.value[0]);
    }
}, {immediate: true});

function changeRule() {
    const rule = props.rules.find(item => item.code === props.node.assigneeRuleCode);
    if (!rule) {
        return;
    }
    const params = {};
    Object.entries(rule.parameterSchema).forEach(([key, type]) => {
        params[key] = type === 'string[]' ? [] : type === 'integer' ? 1 : type === 'boolean' ? true
            : key === 'emptyStrategy' ? 'FAIL' : key === 'source' ? 'APPLICANT' : '';
    });
    props.node.assigneeRuleParams = params;
    props.node.assigneeDisplay = rule.name;
}

function updateArray(key, value) {
    if (!props.node.assigneeRuleParams) {
        props.node.assigneeRuleParams = {};
    }
    props.node.assigneeRuleParams[key] = value.split(',').map(item => item.trim()).filter(Boolean);
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-rule-editor"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "workflow-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onChange': {}},
    modelValue: (__VLS_ctx.node.assigneeRuleCode),
    options: (__VLS_ctx.rules.filter(item => item.supportedNodes.includes(__VLS_ctx.node.nodeType)).map(rule => ({
        value: rule.code,
        label: rule.name
    }))),
}));
const __VLS_1 = __VLS_0({
    ...{'onChange': {}},
    modelValue: (__VLS_ctx.node.assigneeRuleCode),
    options: (__VLS_ctx.rules.filter(item => item.supportedNodes.includes(__VLS_ctx.node.nodeType)).map(rule => ({
        value: rule.code,
        label: rule.name
    }))),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({change: {}},
    {onChange: (__VLS_ctx.changeRule)});
// @ts-ignore
[node, node, rules, changeRule,];
var __VLS_2;
for (const [type, key] of __VLS_getVForSourceType((__VLS_ctx.rules.find(item => item.code === __VLS_ctx.node.assigneeRuleCode)?.parameterSchema || {}))) {
    (key);
    // @ts-ignore
    [node, rules,];
    if (type === 'boolean') {
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{class: "workflow-rule-editor__check"},
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
        });
        (__VLS_ctx.node.assigneeRuleParams[key]);
        // @ts-ignore
        [node,];
        (key);
    } else {
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{class: "workflow-field"},
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (key === 'userIds' ? '指定人员' : key);
        if (key === 'userIds') {
            /** @type {[typeof WorkflowUserSelect, ]} */
            ;
            // @ts-ignore
            const __VLS_7 = __VLS_asFunctionalComponent(WorkflowUserSelect, new WorkflowUserSelect({
                ...{'onUpdate:modelValue': {}},
                modelValue: (__VLS_ctx.node.nodeType === 'APPROVAL' ? __VLS_ctx.userIds[0] || null : __VLS_ctx.userIds),
                multiple: (__VLS_ctx.node.nodeType !== 'APPROVAL'),
            }));
            const __VLS_8 = __VLS_7({
                ...{'onUpdate:modelValue': {}},
                modelValue: (__VLS_ctx.node.nodeType === 'APPROVAL' ? __VLS_ctx.userIds[0] || null : __VLS_ctx.userIds),
                multiple: (__VLS_ctx.node.nodeType !== 'APPROVAL'),
            }, ...__VLS_functionalComponentArgsRest(__VLS_7));
            let __VLS_10;
            let __VLS_11;
            const __VLS_12 = ({'update:modelValue': {}},
                {'onUpdate:modelValue': (__VLS_ctx.updateUsers)});
            // @ts-ignore
            [node, node, userIds, userIds, updateUsers,];
            var __VLS_9;
        } else if (type === 'integer') {
            __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
                ...{class: "workflow-input"},
                min: "0",
                type: "number",
            });
            (__VLS_ctx.node.assigneeRuleParams[key]);
            // @ts-ignore
            [node,];
        } else if (type === 'string[]') {
            __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
                ...{
                    onInput: (...[$event]) => {
                        if (!!(type === 'boolean'))
                            return;
                        if (!!(key === 'userIds'))
                            return;
                        if (!!(type === 'integer'))
                            return;
                        if (!(type === 'string[]'))
                            return;
                        __VLS_ctx.updateArray(String(key), $event.target.value);
                        // @ts-ignore
                        [updateArray,];
                    }
                },
                ...{class: "workflow-input"},
                placeholder: "多个值使用逗号分隔",
                value: ((__VLS_ctx.node.assigneeRuleParams?.[key] || []).join(',')),
            });
            // @ts-ignore
            [node,];
        } else if (key === 'emptyStrategy') {
            /** @type {[typeof SystemSelectField, ]} */
            ;
            // @ts-ignore
            const __VLS_14 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
                modelValue: (__VLS_ctx.node.assigneeRuleParams[key]),
                options: ([{value: 'FAIL', label: '无人时失败'}, {value: 'SKIP', label: '无人时跳过'}]),
            }));
            const __VLS_15 = __VLS_14({
                modelValue: (__VLS_ctx.node.assigneeRuleParams[key]),
                options: ([{value: 'FAIL', label: '无人时失败'}, {value: 'SKIP', label: '无人时跳过'}]),
            }, ...__VLS_functionalComponentArgsRest(__VLS_14));
            // @ts-ignore
            [node,];
        } else if (key === 'source') {
            /** @type {[typeof SystemSelectField, ]} */
            ;
            // @ts-ignore
            const __VLS_18 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
                modelValue: (__VLS_ctx.node.assigneeRuleParams[key]),
                options: ([{value: 'APPLICANT', label: '发起人'}, {
                    value: 'APPLICANT_DEPARTMENT',
                    label: '发起人部门'
                }]),
            }));
            const __VLS_19 = __VLS_18({
                modelValue: (__VLS_ctx.node.assigneeRuleParams[key]),
                options: ([{value: 'APPLICANT', label: '发起人'}, {
                    value: 'APPLICANT_DEPARTMENT',
                    label: '发起人部门'
                }]),
            }, ...__VLS_functionalComponentArgsRest(__VLS_18));
            // @ts-ignore
            [node,];
        } else {
            __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
                ...{class: "workflow-input"},
            });
            (__VLS_ctx.node.assigneeRuleParams[key]);
            // @ts-ignore
            [node,];
        }
    }
}
/** @type {__VLS_StyleScopedClasses['workflow-rule-editor']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-rule-editor__check']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};

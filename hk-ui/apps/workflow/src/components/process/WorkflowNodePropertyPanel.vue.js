/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed} from 'vue';
import {SystemButton} from '@hk/ui';
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';
import WorkflowBranchConditionEditor from './WorkflowBranchConditionEditor.vue';
import WorkflowApprovalRuleEditor from './WorkflowApprovalRuleEditor.vue';
import WorkflowNodePermissionEditor from './WorkflowNodePermissionEditor.vue';

const node = defineModel('node');
const edges = defineModel('edges', {required: true});
const props = defineProps();
const __VLS_emit = defineEmits();
const personnelNode = computed(() => node.value && ['APPROVAL', 'COUNTERSIGN', 'CC'].includes(node.value.nodeType));
const approvalNode = computed(() => node.value && ['APPROVAL', 'COUNTERSIGN'].includes(node.value.nodeType));
const branchNode = computed(() => node.value?.gatewayRole === 'ROUTE' ? props.nodes.find(item => item.nodeId === node.value?.branchOwnerId) : node.value);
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
/** @type {__VLS_StyleScopedClasses['workflow-node-actions']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-notification']} */
;
__VLS_asFunctionalElement(__VLS_elements.aside, __VLS_elements.aside)({
    ...{class: "workflow-designer-pane"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-designer-pane__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
if (__VLS_ctx.node && !['START', 'END'].includes(__VLS_ctx.node.nodeType) && __VLS_ctx.node.gatewayRole !== 'JOIN') {
    // @ts-ignore
    [node, node, node,];
    const __VLS_0 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
        ...{'onClick': {}},
        variant: "danger",
    }));
    const __VLS_2 = __VLS_1({
        ...{'onClick': {}},
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    let __VLS_4;
    let __VLS_5;
    const __VLS_6 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.node && !['START', 'END'].includes(__VLS_ctx.node.nodeType) && __VLS_ctx.node.gatewayRole !== 'JOIN'))
                    return;
                __VLS_ctx.$emit('remove');
                // @ts-ignore
                [$emit,];
            }
        });
    const {default: __VLS_7} = __VLS_3.slots;
    var __VLS_3;
}
if (__VLS_ctx.node) {
    // @ts-ignore
    [node,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-node-properties"},
    });
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "workflow-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
        value: (__VLS_ctx.node.nodeId),
        ...{class: "workflow-input"},
        readonly: true,
    });
    // @ts-ignore
    [node,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "workflow-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
        ...{class: "workflow-input"},
        maxlength: "100",
    });
    (__VLS_ctx.node.label);
    // @ts-ignore
    [node,];
    if (__VLS_ctx.personnelNode) {
        // @ts-ignore
        [personnelNode,];
        /** @type {[typeof WorkflowApprovalRuleEditor, ]} */
        ;
        // @ts-ignore
        const __VLS_8 = __VLS_asFunctionalComponent(WorkflowApprovalRuleEditor, new WorkflowApprovalRuleEditor({
            node: (__VLS_ctx.node),
            rules: (__VLS_ctx.rules),
        }));
        const __VLS_9 = __VLS_8({
            node: (__VLS_ctx.node),
            rules: (__VLS_ctx.rules),
        }, ...__VLS_functionalComponentArgsRest(__VLS_8));
        // @ts-ignore
        [node, rules,];
    }
    if (__VLS_ctx.branchNode && ['CONDITION', 'PARALLEL'].includes(__VLS_ctx.node.nodeType) && __VLS_ctx.node.gatewayRole !== 'JOIN') {
        // @ts-ignore
        [node, node, branchNode,];
        /** @type {[typeof WorkflowBranchConditionEditor, ]} */
        ;
        // @ts-ignore
        const __VLS_12 = __VLS_asFunctionalComponent(WorkflowBranchConditionEditor, new WorkflowBranchConditionEditor({
            edges: (__VLS_ctx.edges),
            node: (__VLS_ctx.branchNode),
            selectedEdgeId: (__VLS_ctx.node.gatewayRole === 'ROUTE' ? __VLS_ctx.node.branchEdgeId : undefined),
            nodes: (__VLS_ctx.nodes),
            fields: (__VLS_ctx.fields),
            enumServicePrefix: (__VLS_ctx.enumServicePrefix),
        }));
        const __VLS_13 = __VLS_12({
            edges: (__VLS_ctx.edges),
            node: (__VLS_ctx.branchNode),
            selectedEdgeId: (__VLS_ctx.node.gatewayRole === 'ROUTE' ? __VLS_ctx.node.branchEdgeId : undefined),
            nodes: (__VLS_ctx.nodes),
            fields: (__VLS_ctx.fields),
            enumServicePrefix: (__VLS_ctx.enumServicePrefix),
        }, ...__VLS_functionalComponentArgsRest(__VLS_12));
        // @ts-ignore
        [node, node, branchNode, edges, nodes, fields, enumServicePrefix,];
    }
    if (__VLS_ctx.approvalNode) {
        // @ts-ignore
        [approvalNode,];
        if (__VLS_ctx.node.nodeType === 'COUNTERSIGN') {
            // @ts-ignore
            [node,];
            __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
                ...{class: "workflow-field"},
            });
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            /** @type {[typeof SystemSelectField, ]} */
            ;
            // @ts-ignore
            const __VLS_16 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
                modelValue: (__VLS_ctx.node.approvalMode),
                options: ([{value: 'ALL', label: '全部通过'}, {value: 'ANY', label: '任一通过'}]),
            }));
            const __VLS_17 = __VLS_16({
                modelValue: (__VLS_ctx.node.approvalMode),
                options: ([{value: 'ALL', label: '全部通过'}, {value: 'ANY', label: '任一通过'}]),
            }, ...__VLS_functionalComponentArgsRest(__VLS_16));
            // @ts-ignore
            [node,];
        }
        __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
            ...{class: "workflow-node-actions"},
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
            value: "APPROVE",
        });
        (__VLS_ctx.node.allowedActions);
        // @ts-ignore
        [node,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
            value: "REJECT_END",
        });
        (__VLS_ctx.node.allowedActions);
        // @ts-ignore
        [node,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
            value: "TRANSFER",
        });
        (__VLS_ctx.node.allowedActions);
        // @ts-ignore
        [node,];
        /** @type {[typeof WorkflowNodePermissionEditor, ]} */
        ;
        // @ts-ignore
        const __VLS_20 = __VLS_asFunctionalComponent(WorkflowNodePermissionEditor, new WorkflowNodePermissionEditor({
            fields: (__VLS_ctx.fields),
            node: (__VLS_ctx.node),
        }));
        const __VLS_21 = __VLS_20({
            fields: (__VLS_ctx.fields),
            node: (__VLS_ctx.node),
        }, ...__VLS_functionalComponentArgsRest(__VLS_20));
        // @ts-ignore
        [node, fields,];
    }
    if (__VLS_ctx.personnelNode) {
        // @ts-ignore
        [personnelNode,];
        __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
            ...{class: "workflow-node-notification"},
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
        });
        (__VLS_ctx.node.notificationPolicy.onEnter);
        // @ts-ignore
        [node,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
            value: "MAIL",
        });
        (__VLS_ctx.node.notificationPolicy.channels);
        // @ts-ignore
        [node,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
            value: "SMS",
        });
        (__VLS_ctx.node.notificationPolicy.channels);
        // @ts-ignore
        [node,];
    }
} else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-empty"},
    });
}
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane__header']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-properties']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-actions']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-notification']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
const __VLS_emit = defineEmits();
const nodes = [
    {type: 'APPROVAL', label: '审批节点'},
    {type: 'COUNTERSIGN', label: '会签节点'},
    {type: 'CC', label: '抄送节点'},
    {type: 'CONDITION', label: '条件分支'},
    {type: 'PARALLEL', label: '并行分支'}
];

function startDrag(event, type) {
    if (!event.dataTransfer) {
        return;
    }
    event.dataTransfer.effectAllowed = 'copy';
    event.dataTransfer.setData('application/x-hk-workflow-node', type);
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
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
__VLS_asFunctionalElement(__VLS_elements.aside, __VLS_elements.aside)({
    ...{class: "workflow-designer-pane"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-designer-pane__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-node-palette"},
    'data-button-access-managed': true,
});
for (const [node] of __VLS_getVForSourceType((__VLS_ctx.nodes))) {
    // @ts-ignore
    [nodes,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.$emit('add', node.type);
                // @ts-ignore
                [$emit,];
            }
        },
        ...{
            onDragstart: (...[$event]) => {
                __VLS_ctx.startDrag($event, node.type);
                // @ts-ignore
                [startDrag,];
            }
        },
        key: (node.type),
        ...{class: "workflow-node-palette__item"},
        draggable: "true",
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.i, __VLS_elements.i)({
        'aria-hidden': "true",
    });
    (node.label);
    __VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
    (node.type);
}
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane__header']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-node-palette__item']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
});
export default {};

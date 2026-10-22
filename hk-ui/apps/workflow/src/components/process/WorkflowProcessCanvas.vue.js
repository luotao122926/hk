/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, nextTick, shallowRef, useId, useTemplateRef} from 'vue';
import {SystemButton} from '@hk/ui';
import {nodeHeight, PROCESS_CARD_WIDTH} from '../../utils/workflow-process-graph';
import WorkflowConnectionMenu from './WorkflowConnectionMenu.vue';

const props = defineProps();
const emit = defineEmits();
const canvasRef = useTemplateRef('canvasRef');
const arrowId = `workflow-arrow-${useId()}`;
const zoom = shallowRef(100);
const scale = computed(() => zoom.value / 100);
const dropActive = shallowRef(false);
const dragging = shallowRef(null);
const connecting = shallowRef(false);
const connectSource = shallowRef();
const menu = shallowRef(null);
const nodeMap = computed(() => new Map(props.nodes.map(node => [node.nodeId, node])));
const bounds = computed(() => ({
    width: Math.max(640, ...props.nodes.map(node => position(node).x + PROCESS_CARD_WIDTH + 80)),
    height: Math.max(540, ...props.nodes.map(node => position(node).y + nodeHeight(node) + 100))
}));
const connections = computed(() => props.edges.flatMap((edge, index) => {
    const source = nodeMap.value.get(edge.source), target = nodeMap.value.get(edge.target);
    if (!source || !target) {
        return [];
    }
    const a = position(source), b = position(target);
    const x1 = a.x + PROCESS_CARD_WIDTH / 2, y1 = a.y + nodeHeight(source);
    const x2 = b.x + PROCESS_CARD_WIDTH / 2, y2 = b.y;
    const middle = (y1 + y2) / 2;
    const split = source.gatewayRole === 'SPLIT', join = target.gatewayRole === 'JOIN';
    const turn = split ? y1 + 24 : join ? y2 - 24 : middle;
    return [{
        edge, index, path: `M ${x1} ${y1} V ${turn} H ${x2} V ${y2}`,
        x: split ? x2 : join ? x1 : (x1 + x2) / 2,
        y: split ? (turn + y2) / 2 : join ? (y1 + turn) / 2 : middle
    }];
}));
const names = {
    START: '申请人',
    END: '流程结束',
    APPROVAL: '审批人',
    COUNTERSIGN: '会签',
    CC: '抄送人',
    CONDITION: '条件分支',
    PARALLEL: '并行分支'
};
const operators = {
    EQ: '等于',
    NE: '不等于',
    GT: '大于',
    GTE: '大于等于',
    LT: '小于',
    LTE: '小于等于',
    CONTAINS: '包含',
    NOT_CONTAINS: '不包含'
};

function position(node) {
    return node.position || {x: 40, y: 40};
}

function point(event) {
    const element = canvasRef.value, rect = element.getBoundingClientRect();
    return {
        x: (event.clientX - rect.left + element.scrollLeft) / scale.value,
        y: (event.clientY - rect.top + element.scrollTop) / scale.value
    };
}

async function changeZoom(value) {
    const element = canvasRef.value, oldScale = scale.value;
    const center = element ? {
        x: (element.scrollLeft + element.clientWidth / 2) / oldScale,
        y: (element.scrollTop + element.clientHeight / 2) / oldScale
    } : null;
    zoom.value = Math.max(25, Math.min(200, value));
    menu.value = null;
    await nextTick();
    if (element && center) {
        element.scrollTo(Math.max(0, center.x * scale.value - element.clientWidth / 2), Math.max(0, center.y * scale.value - element.clientHeight / 2));
    }
}

function activateDrop(event) {
    if (props.readOnly || !Array.from(event.dataTransfer?.types || []).includes('application/x-hk-workflow-node')) {
        return;
    }
    event.preventDefault();
    dropActive.value = true;
}

function dropNode(event) {
    if (props.readOnly || !canvasRef.value) {
        return;
    }
    const type = event.dataTransfer?.getData('application/x-hk-workflow-node');
    if (!['APPROVAL', 'COUNTERSIGN', 'CC', 'CONDITION', 'PARALLEL'].includes(type)) {
        return;
    }
    event.preventDefault();
    const p = point(event);
    emit('add-node', {type, position: {x: Math.max(8, p.x - 100), y: Math.max(8, p.y - 42)}});
    dropActive.value = false;
}

function beginDrag(event, node) {
    if (props.readOnly || connecting.value || event.button !== 0 || !canvasRef.value) {
        return;
    }
    const p = point(event), current = position(node), element = event.currentTarget;
    dragging.value = {nodeId: node.nodeId, offsetX: p.x - current.x, offsetY: p.y - current.y, element};
    element.setPointerCapture(event.pointerId);
}

function drag(event) {
    if (!dragging.value || !canvasRef.value) {
        return;
    }
    const p = point(event), state = dragging.value;
    emit('update:nodes', props.nodes.map(node => node.nodeId === state.nodeId ? {
        ...node,
        position: {x: Math.max(8, p.x - state.offsetX), y: Math.max(8, p.y - state.offsetY)}
    } : node));
}

function endDrag(event) {
    if (dragging.value?.element.hasPointerCapture(event.pointerId)) {
        dragging.value.element.releasePointerCapture(event.pointerId);
    }
    dragging.value = null;
}

function selectNode(index, node) {
    menu.value = null;
    if (connecting.value) {
        if (!connectSource.value) {
            connectSource.value = node.nodeId;
            emit('select', index);
            return;
        }
        if (connectSource.value !== node.nodeId && !props.edges.some(edge => edge.source === connectSource.value && edge.target === node.nodeId)) {
            emit('update-edges', [...props.edges, {source: connectSource.value, target: node.nodeId}]);
        }
        connecting.value = false;
        connectSource.value = undefined;
    }
    emit('select', index);
}

function summary(node) {
    if (props.overview) {
        return props.progress?.[node.nodeId]?.participants || props.progress?.[node.nodeId]?.label || '';
    }
    if (node.gatewayRole === 'ROUTE') {
        const edge = props.edges.find(item => item.id === node.branchEdgeId);
        if (edge?.defaultFlow) {
            return '其他条件未满足时进入此路径';
        }
        return edge?.condition ? `${edge.condition.field} ${operators[edge.condition.operator]} ${String(edge.condition.value ?? '')}` : '请设置条件';
    }
    return props.rules.find(rule => rule.code === node.assigneeRuleCode)?.name || node.assigneeDisplay || '点击配置';
}

function openMenu(event, edgeIndex) {
    if (props.readOnly) {
        return;
    }
    const rect = event.currentTarget.getBoundingClientRect();
    menu.value = {edgeIndex, x: rect.right + 8, y: rect.top};
}

function routePriority(node) {
    const routes = props.edges.filter(edge => edge.source === node.branchOwnerId);
    const index = routes.findIndex(edge => edge.id === node.branchEdgeId);
    return routes[index]?.defaultFlow ? '默认' : `优先级${index + 1}`;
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
/** @type {__VLS_StyleScopedClasses['workflow-process-zoom']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-zoom']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-canvas__edges']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node__heading']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node__body']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-add']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-add']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-add']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane--overview']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane--overview']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane--overview']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane--overview']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node--join']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node--current']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-join-label']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane--overview']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node--join']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node--visited']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-join-label']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "workflow-designer-pane"},
    ...{class: ({'workflow-designer-pane--overview': __VLS_ctx.overview})},
});
// @ts-ignore
[overview,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-designer-pane__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
(__VLS_ctx.overview ? '审批路径' : '流程画布');
// @ts-ignore
[overview,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-process-canvas__tools"},
    'data-button-access-managed': true,
});
const __VLS_0 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    ...{'onClick': {}},
    size: "compact",
    disabled: (__VLS_ctx.zoom <= 25),
    'aria-label': "缩小画布",
}));
const __VLS_2 = __VLS_1({
    ...{'onClick': {}},
    size: "compact",
    disabled: (__VLS_ctx.zoom <= 25),
    'aria-label': "缩小画布",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_4;
let __VLS_5;
const __VLS_6 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.changeZoom(__VLS_ctx.zoom - 10);
            // @ts-ignore
            [zoom, zoom, changeZoom,];
        }
    });
const {default: __VLS_7} = __VLS_3.slots;
var __VLS_3;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "workflow-process-zoom"},
});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{
        onChange: (...[$event]) => {
            __VLS_ctx.changeZoom(Number($event.target.value) || 100);
            // @ts-ignore
            [changeZoom,];
        }
    },
    value: (__VLS_ctx.zoom),
    type: "number",
    min: "25",
    max: "200",
    'aria-label': "画布缩放百分比",
});
// @ts-ignore
[zoom,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
const __VLS_8 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({
    ...{'onClick': {}},
    size: "compact",
    disabled: (__VLS_ctx.zoom >= 200),
    'aria-label': "放大画布",
}));
const __VLS_10 = __VLS_9({
    ...{'onClick': {}},
    size: "compact",
    disabled: (__VLS_ctx.zoom >= 200),
    'aria-label': "放大画布",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.changeZoom(__VLS_ctx.zoom + 10);
            // @ts-ignore
            [zoom, zoom, changeZoom,];
        }
    });
const {default: __VLS_15} = __VLS_11.slots;
var __VLS_11;
const __VLS_16 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_17 = __VLS_asFunctionalComponent(__VLS_16, new __VLS_16({
    ...{'onClick': {}},
    size: "compact",
    variant: "ghost",
}));
const __VLS_18 = __VLS_17({
    ...{'onClick': {}},
    size: "compact",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_17));
let __VLS_20;
let __VLS_21;
const __VLS_22 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.changeZoom(100);
            // @ts-ignore
            [changeZoom,];
        }
    });
const {default: __VLS_23} = __VLS_19.slots;
var __VLS_19;
if (!__VLS_ctx.overview) {
    // @ts-ignore
    [overview,];
    const __VLS_24 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({
        ...{'onClick': {}},
        size: "compact",
        variant: "ghost",
        disabled: (__VLS_ctx.readOnly),
    }));
    const __VLS_26 = __VLS_25({
        ...{'onClick': {}},
        size: "compact",
        variant: "ghost",
        disabled: (__VLS_ctx.readOnly),
    }, ...__VLS_functionalComponentArgsRest(__VLS_25));
    let __VLS_28;
    let __VLS_29;
    const __VLS_30 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!(!__VLS_ctx.overview))
                    return;
                __VLS_ctx.emit('layout');
                // @ts-ignore
                [readOnly, emit,];
            }
        });
    const {default: __VLS_31} = __VLS_27.slots;
    var __VLS_27;
}
if (!__VLS_ctx.overview) {
    // @ts-ignore
    [overview,];
    const __VLS_32 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_33 = __VLS_asFunctionalComponent(__VLS_32, new __VLS_32({
        ...{'onClick': {}},
        size: "compact",
        disabled: (__VLS_ctx.readOnly),
        variant: (__VLS_ctx.connecting ? 'primary' : 'ghost'),
    }));
    const __VLS_34 = __VLS_33({
        ...{'onClick': {}},
        size: "compact",
        disabled: (__VLS_ctx.readOnly),
        variant: (__VLS_ctx.connecting ? 'primary' : 'ghost'),
    }, ...__VLS_functionalComponentArgsRest(__VLS_33));
    let __VLS_36;
    let __VLS_37;
    const __VLS_38 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!(!__VLS_ctx.overview))
                    return;
                __VLS_ctx.connecting = !__VLS_ctx.connecting;
                __VLS_ctx.connectSource = undefined;
                // @ts-ignore
                [readOnly, connecting, connecting, connecting, connectSource,];
            }
        });
    const {default: __VLS_39} = __VLS_35.slots;
    (__VLS_ctx.connecting ? '取消连线' : '连线模式');
    // @ts-ignore
    [connecting,];
    var __VLS_35;
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{onDragenter: (__VLS_ctx.activateDrop)},
    ...{onDragover: (__VLS_ctx.activateDrop)},
    ...{
        onDragleave: (...[$event]) => {
            __VLS_ctx.dropActive = false;
            // @ts-ignore
            [activateDrop, activateDrop, dropActive,];
        }
    },
    ...{onDrop: (__VLS_ctx.dropNode)},
    ...{onPointermove: (__VLS_ctx.drag)},
    ...{onPointerup: (__VLS_ctx.endDrag)},
    ...{onPointercancel: (__VLS_ctx.endDrag)},
    ...{
        onScroll: (...[$event]) => {
            __VLS_ctx.menu = null;
            // @ts-ignore
            [dropNode, drag, endDrag, endDrag, menu,];
        }
    },
    ref: "canvasRef",
    ...{class: "workflow-process-canvas"},
    ...{class: ({'workflow-process-canvas--drop-active': __VLS_ctx.dropActive})},
});
/** @type {typeof __VLS_ctx.canvasRef} */
;
// @ts-ignore
[dropActive, canvasRef,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-process-space"},
    'data-button-access-managed': true,
    ...{
        style: ({
            width: `${__VLS_ctx.bounds.width * __VLS_ctx.scale}px`,
            height: `${__VLS_ctx.bounds.height * __VLS_ctx.scale}px`
        })
    },
});
// @ts-ignore
[bounds, bounds, scale, scale,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-process-stage"},
    ...{
        style: ({
            width: `${__VLS_ctx.bounds.width}px`,
            height: `${__VLS_ctx.bounds.height}px`,
            transform: `scale(${__VLS_ctx.scale})`
        })
    },
});
// @ts-ignore
[bounds, bounds, scale,];
__VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
    ...{class: "workflow-process-canvas__edges"},
    'aria-hidden': "true",
});
__VLS_asFunctionalElement(__VLS_elements.defs, __VLS_elements.defs)({});
__VLS_asFunctionalElement(__VLS_elements.marker, __VLS_elements.marker)({
    id: (__VLS_ctx.arrowId),
    markerHeight: "8",
    markerWidth: "8",
    orient: "auto",
    refX: "6",
    refY: "3",
});
// @ts-ignore
[arrowId,];
__VLS_asFunctionalElement(__VLS_elements.path)({
    d: "M0,0 L0,6 L6,3 z",
    fill: "currentColor",
});
for (const [connection] of __VLS_getVForSourceType((__VLS_ctx.connections))) {
    // @ts-ignore
    [connections,];
    __VLS_asFunctionalElement(__VLS_elements.path)({
        key: (`${connection.edge.source}-${connection.edge.target}`),
        d: (connection.path),
        'marker-end': (`url(#${__VLS_ctx.arrowId})`),
    });
    // @ts-ignore
    [arrowId,];
}
if (!__VLS_ctx.readOnly) {
    // @ts-ignore
    [readOnly,];
    for (const [connection] of __VLS_getVForSourceType((__VLS_ctx.connections))) {
        // @ts-ignore
        [connections,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    if (!(!__VLS_ctx.readOnly))
                        return;
                    __VLS_ctx.openMenu($event, connection.index);
                    // @ts-ignore
                    [openMenu,];
                }
            },
            key: (`insert-${connection.edge.source}-${connection.edge.target}`),
            ...{class: "workflow-connection-add"},
            ...{style: ({left: `${connection.x}px`, top: `${connection.y}px`})},
            'aria-label': (`在${__VLS_ctx.nodeMap.get(connection.edge.source)?.label}之后插入节点`),
        });
        // @ts-ignore
        [nodeMap,];
    }
}
for (const [node, index] of __VLS_getVForSourceType((__VLS_ctx.nodes))) {
    // @ts-ignore
    [nodes,];
    __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
        ...{
            onPointerdown: (...[$event]) => {
                __VLS_ctx.beginDrag($event, node);
                // @ts-ignore
                [beginDrag,];
            }
        },
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.selectNode(index, node);
                // @ts-ignore
                [selectNode,];
            }
        },
        ...{
            onKeydown: (...[$event]) => {
                __VLS_ctx.selectNode(index, node);
                // @ts-ignore
                [selectNode,];
            }
        },
        key: (node.nodeId),
        ...{class: "workflow-process-node"},
        ...{
            style: ({
                left: `${__VLS_ctx.position(node).x}px`,
                top: `${__VLS_ctx.position(node).y}px`,
                height: `${__VLS_ctx.nodeHeight(node)}px`
            })
        },
        ...{class: ([`workflow-process-node--${node.nodeType.toLowerCase()}`, `workflow-process-node--${node.gatewayRole?.toLowerCase() || 'task'}`, {'workflow-process-node--selected': __VLS_ctx.selectedIndex === index}, __VLS_ctx.overview && `workflow-process-node--${__VLS_ctx.progress?.[node.nodeId]?.state.toLowerCase()}`])},
        role: (__VLS_ctx.overview ? 'group' : 'button'),
        tabindex: (__VLS_ctx.overview ? -1 : 0),
        'aria-label': (__VLS_ctx.overview ? `${node.label}，${__VLS_ctx.progress?.[node.nodeId]?.label || ''}，${__VLS_ctx.progress?.[node.nodeId]?.participants || ''}` : undefined),
    });
    // @ts-ignore
    [overview, overview, overview, overview, position, position, nodeHeight, selectedIndex, progress, progress, progress,];
    if (node.gatewayRole === 'SPLIT') {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (node.label);
        if (__VLS_ctx.overview) {
            // @ts-ignore
            [overview,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{class: "workflow-process-node__status"},
            });
            (__VLS_ctx.progress?.[node.nodeId]?.label);
            // @ts-ignore
            [progress,];
        } else if (!__VLS_ctx.readOnly) {
            // @ts-ignore
            [readOnly,];
            __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
                ...{
                    onPointerdown: () => {
                    }
                },
                ...{
                    onClick: (...[$event]) => {
                        if (!(node.gatewayRole === 'SPLIT'))
                            return;
                        if (!!(__VLS_ctx.overview))
                            return;
                        if (!(!__VLS_ctx.readOnly))
                            return;
                        __VLS_ctx.emit('add-branch', node.nodeId);
                        // @ts-ignore
                        [emit,];
                    }
                },
                ...{class: "workflow-branch-add"},
            });
            (node.nodeType === 'CONDITION' ? '条件' : '路径');
        }
    } else if (node.gatewayRole === 'JOIN') {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "workflow-join-label"},
        });
        if (__VLS_ctx.overview) {
            // @ts-ignore
            [overview,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            (__VLS_ctx.progress?.[node.nodeId]?.label);
            // @ts-ignore
            [progress,];
        }
    } else {
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "workflow-process-node__heading"},
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        (['START', 'END'].includes(node.nodeType) ? __VLS_ctx.names[node.nodeType] : node.label);
        // @ts-ignore
        [names,];
        if (__VLS_ctx.overview) {
            // @ts-ignore
            [overview,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            (__VLS_ctx.progress?.[node.nodeId]?.label);
            // @ts-ignore
            [progress,];
        } else if (node.gatewayRole === 'ROUTE') {
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            (__VLS_ctx.routePriority(node));
            // @ts-ignore
            [routePriority,];
        }
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "workflow-process-node__body"},
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (!__VLS_ctx.overview && ['START', 'END'].includes(node.nodeType) ? node.label : __VLS_ctx.summary(node));
        // @ts-ignore
        [overview, summary,];
        if (!__VLS_ctx.overview && node.nodeType !== 'END') {
            // @ts-ignore
            [overview,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                'aria-hidden': "true",
            });
        }
    }
}
if (__VLS_ctx.menu && !__VLS_ctx.readOnly) {
    // @ts-ignore
    [readOnly, menu,];
    /** @type {[typeof WorkflowConnectionMenu, ]} */
    ;
    // @ts-ignore
    const __VLS_40 = __VLS_asFunctionalComponent(WorkflowConnectionMenu, new WorkflowConnectionMenu({
        ...{'onClose': {}},
        ...{'onSelect': {}},
        x: (__VLS_ctx.menu.x),
        y: (__VLS_ctx.menu.y),
    }));
    const __VLS_41 = __VLS_40({
        ...{'onClose': {}},
        ...{'onSelect': {}},
        x: (__VLS_ctx.menu.x),
        y: (__VLS_ctx.menu.y),
    }, ...__VLS_functionalComponentArgsRest(__VLS_40));
    let __VLS_43;
    let __VLS_44;
    const __VLS_45 = ({close: {}},
        {
            onClose: (...[$event]) => {
                if (!(__VLS_ctx.menu && !__VLS_ctx.readOnly))
                    return;
                __VLS_ctx.menu = null;
                // @ts-ignore
                [menu, menu, menu,];
            }
        });
    const __VLS_46 = ({select: {}},
        {
            onSelect: (...[$event]) => {
                if (!(__VLS_ctx.menu && !__VLS_ctx.readOnly))
                    return;
                __VLS_ctx.emit('insert-node', {edgeIndex: __VLS_ctx.menu.edgeIndex, ...$event});
                __VLS_ctx.menu = null;
                // @ts-ignore
                [emit, menu, menu,];
            }
        });
    var __VLS_42;
}
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane--overview']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-pane__header']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-canvas__tools']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-zoom']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-canvas']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-canvas--drop-active']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-space']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-stage']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-canvas__edges']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-add']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node--selected']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node__status']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-branch-add']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-join-label']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node__heading']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-node__body']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

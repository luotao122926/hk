/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {reactive} from 'vue';
import SystemTreeToggleButton from './SystemTreeToggleButton.vue';

const props = withDefaults(defineProps(), {
    readonly: false,
    depth: 0
});
const emit = defineEmits();
const expandedIds = reactive(new Set());

function nodeKey(nodeId) {
    return String(nodeId);
}

function hasChildren(node) {
    return Boolean(node.children?.length);
}

function isExpanded(nodeId) {
    return expandedIds.has(nodeKey(nodeId));
}

function toggleExpanded(nodeId) {
    const key = nodeKey(nodeId);
    if (expandedIds.has(key)) {
        expandedIds.delete(key);
    } else {
        expandedIds.add(key);
    }
}

function isChecked(nodeId) {
    return props.checkedKeys.some((checkedKey) => String(checkedKey) === String(nodeId));
}

function menuTypeLabel(menuType) {
    if (menuType === 'M') {
        return '菜单';
    }
    if (menuType === 'C') {
        return '页面';
    }
    if (menuType === 'F') {
        return '按钮';
    }
    return '节点';
}

function handleChange(node, event) {
    if (props.readonly) {
        return;
    }
    emit('toggle', node, event.target.checked);
}

function forwardToggle(node, checked) {
    emit('toggle', node, checked);
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    readonly: false,
    depth: 0
};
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
/** @type {__VLS_StyleScopedClasses['system-menu-tree']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__type']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__type']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__type']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__selection']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__selection']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__row']} */
;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: ({'is-nested': __VLS_ctx.depth > 0})},
    ...{class: "system-menu-tree"},
});
// @ts-ignore
[depth,];
for (const [node] of __VLS_getVForSourceType((__VLS_ctx.nodes))) {
    (node.id);
    // @ts-ignore
    [nodes,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{style: ({paddingLeft: `${__VLS_ctx.depth * 22 + 10}px`})},
        ...{class: "system-menu-tree__row"},
    });
    // @ts-ignore
    [depth,];
    if (__VLS_ctx.hasChildren(node)) {
        // @ts-ignore
        [hasChildren,];
        /** @type {[typeof SystemTreeToggleButton, ]} */
        ;
        // @ts-ignore
        const __VLS_0 = __VLS_asFunctionalComponent(SystemTreeToggleButton, new SystemTreeToggleButton({
            ...{'onToggle': {}},
            expanded: (__VLS_ctx.isExpanded(node.id)),
            label: (node.label),
            ...{class: "system-menu-tree__toggle"},
        }));
        const __VLS_1 = __VLS_0({
            ...{'onToggle': {}},
            expanded: (__VLS_ctx.isExpanded(node.id)),
            label: (node.label),
            ...{class: "system-menu-tree__toggle"},
        }, ...__VLS_functionalComponentArgsRest(__VLS_0));
        let __VLS_3;
        let __VLS_4;
        const __VLS_5 = ({toggle: {}},
            {
                onToggle: (...[$event]) => {
                    if (!(__VLS_ctx.hasChildren(node)))
                        return;
                    __VLS_ctx.toggleExpanded(node.id);
                    // @ts-ignore
                    [isExpanded, toggleExpanded,];
                }
            });
        var __VLS_2;
    } else {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            'aria-hidden': "true",
            ...{class: "system-menu-tree__toggle-placeholder"},
        });
    }
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "system-menu-tree__label"},
    });
    (node.label);
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (`is-${node.menuType || 'unknown'}`)},
        ...{class: "system-menu-tree__type"},
    });
    (__VLS_ctx.menuTypeLabel(node.menuType));
    // @ts-ignore
    [menuTypeLabel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: ({'is-disabled': node.disabled || __VLS_ctx.readonly})},
        ...{class: "system-menu-tree__selection"},
    });
    // @ts-ignore
    [readonly,];
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                __VLS_ctx.handleChange(node, $event);
                // @ts-ignore
                [handleChange,];
            }
        },
        checked: (__VLS_ctx.isChecked(node.id)),
        disabled: (node.disabled || __VLS_ctx.readonly),
        type: "checkbox",
    });
    // @ts-ignore
    [readonly, isChecked,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (node.disabled ? '继承' : '关联');
    if (__VLS_ctx.hasChildren(node) && __VLS_ctx.isExpanded(node.id)) {
        // @ts-ignore
        [hasChildren, isExpanded,];
        const __VLS_7 = {}.SystemMenuTreeList;
        /** @type {[typeof __VLS_components.SystemMenuTreeList, ]} */
        ;
        // @ts-ignore
        SystemMenuTreeList;
        // @ts-ignore
        const __VLS_8 = __VLS_asFunctionalComponent(__VLS_7, new __VLS_7({
            ...{'onToggle': {}},
            checkedKeys: (__VLS_ctx.checkedKeys),
            depth: (__VLS_ctx.depth + 1),
            nodes: (node.children || []),
            readonly: (__VLS_ctx.readonly),
        }));
        const __VLS_9 = __VLS_8({
            ...{'onToggle': {}},
            checkedKeys: (__VLS_ctx.checkedKeys),
            depth: (__VLS_ctx.depth + 1),
            nodes: (node.children || []),
            readonly: (__VLS_ctx.readonly),
        }, ...__VLS_functionalComponentArgsRest(__VLS_8));
        let __VLS_11;
        let __VLS_12;
        const __VLS_13 = ({toggle: {}},
            {onToggle: (__VLS_ctx.forwardToggle)});
        // @ts-ignore
        [depth, readonly, checkedKeys, forwardToggle,];
        var __VLS_10;
    }
}
/** @type {__VLS_StyleScopedClasses['is-nested']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__toggle']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__toggle-placeholder']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__label']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__type']} */
;
/** @type {__VLS_StyleScopedClasses['is-disabled']} */
;
/** @type {__VLS_StyleScopedClasses['system-menu-tree__selection']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

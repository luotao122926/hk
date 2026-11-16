import {computed, reactive, watch} from 'vue';
import SystemIcon from './SystemIcon.vue';
import SystemTreeToggleButton from './SystemTreeToggleButton.vue';

const props = withDefaults(defineProps(), {
    level: 0,
    groupResources: true
});
const emit = defineEmits();
const expandedKeys = reactive(new Set());
const selectedKeySet = computed(() => new Set(props.selectedKeys));
const ordinaryNodes = computed(() => props.groupResources
    ? props.nodes.filter((node) => !isResourceNode(node))
    : props.nodes);
const resourceGroups = computed(() => {
    if (!props.groupResources) {
        return [];
    }
    return [
        {
            type: 'BTN',
            label: '按钮权限',
            icon: 'btn',
            nodes: props.nodes.filter((node) => normalizedNodeType(node) === 'BTN')
        },
        {
            type: 'COLUMN',
            label: '列展示权限',
            icon: 'column',
            nodes: props.nodes.filter((node) => normalizedNodeType(node) === 'COLUMN')
        }
    ].filter((group) => group.nodes.length > 0);
});
watch(() => props.nodes, (nodes) => {
    nodes.forEach((node) => {
        if (node.children?.length) {
            expandedKeys.add(String(node.id));
        }
    });
    if (props.groupResources) {
        if (nodes.some((node) => normalizedNodeType(node) === 'BTN')) {
            expandedKeys.add(groupKey('BTN'));
        }
        if (nodes.some((node) => normalizedNodeType(node) === 'COLUMN')) {
            expandedKeys.add(groupKey('COLUMN'));
        }
    }
}, {immediate: true});

function normalizedNodeType(node) {
    return String(node.menuType || '').toUpperCase();
}

function resourceNodeClass(node) {
    const type = normalizedNodeType(node);
    return type === 'BTN' ? 'is-button-resource' : `is-${type.toLowerCase()}`;
}

function isResourceNode(node) {
    const type = normalizedNodeType(node);
    return type === 'BTN' || type === 'COLUMN';
}

function groupKey(type) {
    return `resource-group:${type}`;
}

function isExpanded(node) {
    return expandedKeys.has(String(node.id));
}

function toggleExpanded(node) {
    const key = String(node.id);
    if (expandedKeys.has(key)) {
        expandedKeys.delete(key);
    } else {
        expandedKeys.add(key);
    }
}

function isGroupExpanded(group) {
    return expandedKeys.has(groupKey(group.type));
}

function toggleGroupExpanded(group) {
    const key = groupKey(group.type);
    if (expandedKeys.has(key)) {
        expandedKeys.delete(key);
    } else {
        expandedKeys.add(key);
    }
}

function selectedGroupCount(group) {
    return group.nodes.filter((node) => selectedKeySet.value.has(String(node.id))).length;
}

function isGroupSelected(group) {
    return selectedGroupCount(group) === group.nodes.length;
}

function isGroupPartiallySelected(group) {
    const selectedCount = selectedGroupCount(group);
    return selectedCount > 0 && selectedCount < group.nodes.length;
}

function handleGroupCheckbox(group, event) {
    const checked = event.target.checked;
    group.nodes.forEach((node) => emit('toggle', node, checked));
}

function handleCheckbox(node, event) {
    emit('toggle', node, event.target.checked);
}

function handleChildToggle(node, checked) {
    emit('toggle', node, checked);
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    level: 0,
    groupResources: true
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
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group-check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group-check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group-check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['is-column']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group-check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['is-column']} */
;
/** @type {__VLS_StyleScopedClasses['system-icon']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree--nested']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-button-resource']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-button-resource']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-column']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree--resources']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-button-resource']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-column']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree--resources']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__item']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree--resources']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__item']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-button-resource']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-column']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['is-column']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
__VLS_asFunctionalElement(__VLS_elements.ul, __VLS_elements.ul)({
    ...{
        class: ({
            'resource-tree--nested': __VLS_ctx.level > 0,
            'resource-tree--resources': !__VLS_ctx.groupResources
        })
    },
    ...{class: "resource-tree"},
});
// @ts-ignore
[level, groupResources,];
for (const [node] of __VLS_getVForSourceType((__VLS_ctx.ordinaryNodes))) {
    // @ts-ignore
    [ordinaryNodes,];
    __VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({
        key: (String(node.id)),
        ...{class: "resource-tree__item"},
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: (__VLS_ctx.resourceNodeClass(node))},
        ...{class: "resource-tree__row"},
    });
    // @ts-ignore
    [resourceNodeClass,];
    if (node.children?.length) {
        /** @type {[typeof SystemTreeToggleButton, ]} */
        ;
        // @ts-ignore
        const __VLS_0 = __VLS_asFunctionalComponent(SystemTreeToggleButton, new SystemTreeToggleButton({
            ...{'onToggle': {}},
            expanded: (__VLS_ctx.isExpanded(node)),
            label: (node.label),
            ...{class: "resource-tree__expand"},
        }));
        const __VLS_1 = __VLS_0({
            ...{'onToggle': {}},
            expanded: (__VLS_ctx.isExpanded(node)),
            label: (node.label),
            ...{class: "resource-tree__expand"},
        }, ...__VLS_functionalComponentArgsRest(__VLS_0));
        let __VLS_3;
        let __VLS_4;
        const __VLS_5 = ({toggle: {}},
            {
                onToggle: (...[$event]) => {
                    if (!(node.children?.length))
                        return;
                    __VLS_ctx.toggleExpanded(node);
                    // @ts-ignore
                    [isExpanded, toggleExpanded,];
                }
            });
        var __VLS_2;
    } else {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "resource-tree__spacer"},
        });
    }
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "resource-tree__check"},
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                __VLS_ctx.handleCheckbox(node, $event);
                // @ts-ignore
                [handleCheckbox,];
            }
        },
        checked: (__VLS_ctx.selectedKeySet.has(String(node.id))),
        disabled: (node.disabled),
        type: "checkbox",
    });
    // @ts-ignore
    [selectedKeySet,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (node.label);
    if (node.children?.length && __VLS_ctx.isExpanded(node)) {
        // @ts-ignore
        [isExpanded,];
        const __VLS_7 = {}.SystemRoleResourceTree;
        /** @type {[typeof __VLS_components.SystemRoleResourceTree, ]} */
        ;
        // @ts-ignore
        SystemRoleResourceTree;
        // @ts-ignore
        const __VLS_8 = __VLS_asFunctionalComponent(__VLS_7, new __VLS_7({
            ...{'onToggle': {}},
            level: (__VLS_ctx.level + 1),
            nodes: (node.children),
            selectedKeys: (__VLS_ctx.selectedKeys),
        }));
        const __VLS_9 = __VLS_8({
            ...{'onToggle': {}},
            level: (__VLS_ctx.level + 1),
            nodes: (node.children),
            selectedKeys: (__VLS_ctx.selectedKeys),
        }, ...__VLS_functionalComponentArgsRest(__VLS_8));
        let __VLS_11;
        let __VLS_12;
        const __VLS_13 = ({toggle: {}},
            {onToggle: (__VLS_ctx.handleChildToggle)});
        // @ts-ignore
        [level, selectedKeys, handleChildToggle,];
        var __VLS_10;
    }
}
for (const [group] of __VLS_getVForSourceType((__VLS_ctx.resourceGroups))) {
    // @ts-ignore
    [resourceGroups,];
    __VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({
        key: (__VLS_ctx.groupKey(group.type)),
        ...{class: (group.type === 'BTN' ? 'is-button-resource' : 'is-column')},
        ...{class: "resource-tree__item resource-tree__group"},
    });
    // @ts-ignore
    [groupKey,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "resource-tree__group-header"},
    });
    /** @type {[typeof SystemTreeToggleButton, ]} */
    ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemTreeToggleButton, new SystemTreeToggleButton({
        ...{'onToggle': {}},
        expanded: (__VLS_ctx.isGroupExpanded(group)),
        label: (group.label),
        ...{class: "resource-tree__expand"},
    }));
    const __VLS_16 = __VLS_15({
        ...{'onToggle': {}},
        expanded: (__VLS_ctx.isGroupExpanded(group)),
        label: (group.label),
        ...{class: "resource-tree__expand"},
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({toggle: {}},
        {
            onToggle: (...[$event]) => {
                __VLS_ctx.toggleGroupExpanded(group);
                // @ts-ignore
                [isGroupExpanded, toggleGroupExpanded,];
            }
        });
    var __VLS_17;
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "resource-tree__group-check"},
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                __VLS_ctx.handleGroupCheckbox(group, $event);
                // @ts-ignore
                [handleGroupCheckbox,];
            }
        },
        checked: (__VLS_ctx.isGroupSelected(group)),
        indeterminate: (__VLS_ctx.isGroupPartiallySelected(group)),
        type: "checkbox",
    });
    // @ts-ignore
    [isGroupSelected, isGroupPartiallySelected,];
    /** @type {[typeof SystemIcon, ]} */
    ;
    // @ts-ignore
    const __VLS_22 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
        value: (group.icon),
    }));
    const __VLS_23 = __VLS_22({
        value: (group.icon),
    }, ...__VLS_functionalComponentArgsRest(__VLS_22));
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    (group.label);
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (__VLS_ctx.selectedGroupCount(group));
    (group.nodes.length);
    // @ts-ignore
    [selectedGroupCount,];
    if (__VLS_ctx.isGroupExpanded(group)) {
        // @ts-ignore
        [isGroupExpanded,];
        const __VLS_26 = {}.SystemRoleResourceTree;
        /** @type {[typeof __VLS_components.SystemRoleResourceTree, ]} */
        ;
        // @ts-ignore
        SystemRoleResourceTree;
        // @ts-ignore
        const __VLS_27 = __VLS_asFunctionalComponent(__VLS_26, new __VLS_26({
            ...{'onToggle': {}},
            groupResources: (false),
            level: (__VLS_ctx.level + 1),
            nodes: (group.nodes),
            selectedKeys: (__VLS_ctx.selectedKeys),
        }));
        const __VLS_28 = __VLS_27({
            ...{'onToggle': {}},
            groupResources: (false),
            level: (__VLS_ctx.level + 1),
            nodes: (group.nodes),
            selectedKeys: (__VLS_ctx.selectedKeys),
        }, ...__VLS_functionalComponentArgsRest(__VLS_27));
        let __VLS_30;
        let __VLS_31;
        const __VLS_32 = ({toggle: {}},
            {onToggle: (__VLS_ctx.handleChildToggle)});
        // @ts-ignore
        [level, selectedKeys, handleChildToggle,];
        var __VLS_29;
    }
}
/** @type {__VLS_StyleScopedClasses['resource-tree--nested']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree--resources']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__item']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__row']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__expand']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__spacer']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__check']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__item']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group-header']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__expand']} */
;
/** @type {__VLS_StyleScopedClasses['resource-tree__group-check']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

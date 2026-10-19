import {watch} from 'vue';
import {SystemButton} from '@hk/ui';
import WorkflowNodePalette from './WorkflowNodePalette.vue';
import WorkflowNodePropertyPanel from './WorkflowNodePropertyPanel.vue';
import WorkflowProcessCanvas from './WorkflowProcessCanvas.vue';
import {useWorkflowProcessDesigner} from '../../composables/useWorkflowProcessDesigner';

const props = defineProps();
const emit = defineEmits();
const {
    rules,
    model,
    selected,
    formFields,
    refreshFields,
    selectedIndex,
    currentVersionLabel,
    loading,
    loadFailed,
    saving,
    publishing,
    readOnly,
    isPublished,
    createDraftFromSelected,
    loadWorkspace,
    save,
    publish,
    addNode,
    insertNode,
    addBranch,
    autoLayout,
    removeSelected,
    updateEdges
} = useWorkflowProcessDesigner();
watch(() => [props.business.definitionCode, props.startNew, props.initialVersionNo], () => void loadWorkspace(props.business, props.startNew, props.initialVersionNo), {immediate: true});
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
/** @type {__VLS_StyleScopedClasses['workflow-page']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-special-page']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-page']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-special-page']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-designer']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-designer']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-designer']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-designer']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-designer']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "workflow-page workflow-special-page"},
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "workflow-designer-filter system-standard-filter-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-designer-filter__fields"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-filter-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-filter-value"},
});
(__VLS_ctx.business.definitionName);
(__VLS_ctx.business.definitionCode);
// @ts-ignore
[business, business,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "workflow-filter-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{class: "workflow-input"},
    disabled: (__VLS_ctx.readOnly),
    placeholder: "已注册的专用页面编码",
});
(__VLS_ctx.model.detailPageCode);
// @ts-ignore
[readOnly, model,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-filter-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-filter-value"},
});
(__VLS_ctx.currentVersionLabel);
// @ts-ignore
[currentVersionLabel,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-standard-actions"},
});
if (__VLS_ctx.business.extensionService) {
    // @ts-ignore
    [business,];
    const __VLS_0 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
        ...{'onClick': {}},
        dataButtonAccessIgnore: "true",
        variant: "secondary",
        disabled: (__VLS_ctx.readOnly || __VLS_ctx.loading || __VLS_ctx.loadFailed),
    }));
    const __VLS_2 = __VLS_1({
        ...{'onClick': {}},
        dataButtonAccessIgnore: "true",
        variant: "secondary",
        disabled: (__VLS_ctx.readOnly || __VLS_ctx.loading || __VLS_ctx.loadFailed),
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    let __VLS_4;
    let __VLS_5;
    const __VLS_6 = ({click: {}},
        {onClick: (__VLS_ctx.refreshFields)});
    const {default: __VLS_7} = __VLS_3.slots;
    // @ts-ignore
    [readOnly, loading, loadFailed, refreshFields,];
    var __VLS_3;
}
const __VLS_8 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({
    ...{'onClick': {}},
    dataButtonAccessIgnore: "true",
    variant: "secondary",
}));
const __VLS_10 = __VLS_9({
    ...{'onClick': {}},
    dataButtonAccessIgnore: "true",
    variant: "secondary",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.emit('back');
            // @ts-ignore
            [emit,];
        }
    });
const {default: __VLS_15} = __VLS_11.slots;
var __VLS_11;
if (__VLS_ctx.readOnly || __VLS_ctx.isPublished) {
    // @ts-ignore
    [readOnly, isPublished,];
    const __VLS_16 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_17 = __VLS_asFunctionalComponent(__VLS_16, new __VLS_16({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.loading || __VLS_ctx.loadFailed),
        dataButtonName: "新增",
        variant: "secondary",
    }));
    const __VLS_18 = __VLS_17({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.loading || __VLS_ctx.loadFailed),
        dataButtonName: "新增",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_17));
    let __VLS_20;
    let __VLS_21;
    const __VLS_22 = ({click: {}},
        {onClick: (__VLS_ctx.createDraftFromSelected)});
    const {default: __VLS_23} = __VLS_19.slots;
    // @ts-ignore
    [loading, loadFailed, createDraftFromSelected,];
    var __VLS_19;
}
const __VLS_24 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading || __VLS_ctx.loadFailed || __VLS_ctx.saving || __VLS_ctx.publishing || __VLS_ctx.readOnly),
    dataButtonName: "保存草稿",
    variant: "secondary",
}));
const __VLS_26 = __VLS_25({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading || __VLS_ctx.loadFailed || __VLS_ctx.saving || __VLS_ctx.publishing || __VLS_ctx.readOnly),
    dataButtonName: "保存草稿",
    variant: "secondary",
}, ...__VLS_functionalComponentArgsRest(__VLS_25));
let __VLS_28;
let __VLS_29;
const __VLS_30 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.save();
            // @ts-ignore
            [readOnly, loading, loadFailed, saving, publishing, save,];
        }
    });
const {default: __VLS_31} = __VLS_27.slots;
(__VLS_ctx.saving ? '保存中...' : '保存草稿');
// @ts-ignore
[saving,];
var __VLS_27;
const __VLS_32 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_33 = __VLS_asFunctionalComponent(__VLS_32, new __VLS_32({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading || __VLS_ctx.loadFailed || __VLS_ctx.publishing || __VLS_ctx.saving || __VLS_ctx.readOnly),
    dataButtonName: "发布",
    variant: "primary",
}));
const __VLS_34 = __VLS_33({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading || __VLS_ctx.loadFailed || __VLS_ctx.publishing || __VLS_ctx.saving || __VLS_ctx.readOnly),
    dataButtonName: "发布",
    variant: "primary",
}, ...__VLS_functionalComponentArgsRest(__VLS_33));
let __VLS_36;
let __VLS_37;
const __VLS_38 = ({click: {}},
    {onClick: (__VLS_ctx.publish)});
const {default: __VLS_39} = __VLS_35.slots;
// @ts-ignore
[readOnly, loading, loadFailed, saving, publishing, publish,];
(__VLS_ctx.publishing ? '发布中...' : '发布');
// @ts-ignore
[publishing,];
var __VLS_35;
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-panel workflow-empty"},
    });
} else if (__VLS_ctx.loadFailed) {
    // @ts-ignore
    [loadFailed,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-panel workflow-empty"},
    });
    const __VLS_40 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
    ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(__VLS_40, new __VLS_40({
        ...{'onClick': {}},
        dataButtonAccessIgnore: "true",
        variant: "secondary",
    }));
    const __VLS_42 = __VLS_41({
        ...{'onClick': {}},
        dataButtonAccessIgnore: "true",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    let __VLS_44;
    let __VLS_45;
    const __VLS_46 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!!(__VLS_ctx.loading))
                    return;
                if (!(__VLS_ctx.loadFailed))
                    return;
                __VLS_ctx.loadWorkspace(__VLS_ctx.business, __VLS_ctx.startNew, __VLS_ctx.initialVersionNo);
                // @ts-ignore
                [business, loadWorkspace, startNew, initialVersionNo,];
            }
        });
    const {default: __VLS_47} = __VLS_43.slots;
    var __VLS_43;
} else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-process-designer"},
    });
    /** @type {[typeof WorkflowNodePalette, ]} */
    ;
    // @ts-ignore
    const __VLS_48 = __VLS_asFunctionalComponent(WorkflowNodePalette, new WorkflowNodePalette({
        ...{'onAdd': {}},
        inert: (__VLS_ctx.readOnly),
    }));
    const __VLS_49 = __VLS_48({
        ...{'onAdd': {}},
        inert: (__VLS_ctx.readOnly),
    }, ...__VLS_functionalComponentArgsRest(__VLS_48));
    let __VLS_51;
    let __VLS_52;
    const __VLS_53 = ({add: {}},
        {onAdd: (__VLS_ctx.addNode)});
    // @ts-ignore
    [readOnly, addNode,];
    var __VLS_50;
    /** @type {[typeof WorkflowProcessCanvas, ]} */
    ;
    // @ts-ignore
    const __VLS_55 = __VLS_asFunctionalComponent(WorkflowProcessCanvas, new WorkflowProcessCanvas({
        ...{'onAddNode': {}},
        ...{'onInsertNode': {}},
        ...{'onAddBranch': {}},
        ...{'onLayout': {}},
        ...{'onSelect': {}},
        ...{'onUpdateEdges': {}},
        ...{'onUpdate:nodes': {}},
        edges: (__VLS_ctx.model.edges),
        nodes: (__VLS_ctx.model.nodes),
        rules: (__VLS_ctx.rules),
        selectedIndex: (__VLS_ctx.selectedIndex),
        readOnly: (__VLS_ctx.readOnly),
    }));
    const __VLS_56 = __VLS_55({
        ...{'onAddNode': {}},
        ...{'onInsertNode': {}},
        ...{'onAddBranch': {}},
        ...{'onLayout': {}},
        ...{'onSelect': {}},
        ...{'onUpdateEdges': {}},
        ...{'onUpdate:nodes': {}},
        edges: (__VLS_ctx.model.edges),
        nodes: (__VLS_ctx.model.nodes),
        rules: (__VLS_ctx.rules),
        selectedIndex: (__VLS_ctx.selectedIndex),
        readOnly: (__VLS_ctx.readOnly),
    }, ...__VLS_functionalComponentArgsRest(__VLS_55));
    let __VLS_58;
    let __VLS_59;
    const __VLS_60 = ({addNode: {}},
        {
            onAddNode: (...[$event]) => {
                if (!!(__VLS_ctx.loading))
                    return;
                if (!!(__VLS_ctx.loadFailed))
                    return;
                __VLS_ctx.addNode($event.type, $event.position);
                // @ts-ignore
                [readOnly, model, model, addNode, rules, selectedIndex,];
            }
        });
    const __VLS_61 = ({insertNode: {}},
        {
            onInsertNode: (...[$event]) => {
                if (!!(__VLS_ctx.loading))
                    return;
                if (!!(__VLS_ctx.loadFailed))
                    return;
                __VLS_ctx.insertNode($event.edgeIndex, $event.type, $event.label);
                // @ts-ignore
                [insertNode,];
            }
        });
    const __VLS_62 = ({addBranch: {}},
        {onAddBranch: (__VLS_ctx.addBranch)});
    const __VLS_63 = ({layout: {}},
        {onLayout: (__VLS_ctx.autoLayout)});
    const __VLS_64 = ({select: {}},
        {
            onSelect: (...[$event]) => {
                if (!!(__VLS_ctx.loading))
                    return;
                if (!!(__VLS_ctx.loadFailed))
                    return;
                __VLS_ctx.selectedIndex = $event;
                // @ts-ignore
                [selectedIndex, addBranch, autoLayout,];
            }
        });
    const __VLS_65 = ({updateEdges: {}},
        {onUpdateEdges: (__VLS_ctx.updateEdges)});
    const __VLS_66 = ({'update:nodes': {}},
        {
            'onUpdate:nodes': (...[$event]) => {
                if (!!(__VLS_ctx.loading))
                    return;
                if (!!(__VLS_ctx.loadFailed))
                    return;
                __VLS_ctx.model.nodes = $event;
                // @ts-ignore
                [model, updateEdges,];
            }
        });
    var __VLS_57;
    /** @type {[typeof WorkflowNodePropertyPanel, ]} */
    ;
    // @ts-ignore
    const __VLS_68 = __VLS_asFunctionalComponent(WorkflowNodePropertyPanel, new WorkflowNodePropertyPanel({
        ...{'onRemove': {}},
        node: (__VLS_ctx.selected),
        edges: (__VLS_ctx.model.edges),
        nodes: (__VLS_ctx.model.nodes),
        enumServicePrefix: (`/${__VLS_ctx.business.extensionService || 'system'}`),
        fields: (__VLS_ctx.formFields),
        rules: (__VLS_ctx.rules),
        inert: (__VLS_ctx.readOnly),
    }));
    const __VLS_69 = __VLS_68({
        ...{'onRemove': {}},
        node: (__VLS_ctx.selected),
        edges: (__VLS_ctx.model.edges),
        nodes: (__VLS_ctx.model.nodes),
        enumServicePrefix: (`/${__VLS_ctx.business.extensionService || 'system'}`),
        fields: (__VLS_ctx.formFields),
        rules: (__VLS_ctx.rules),
        inert: (__VLS_ctx.readOnly),
    }, ...__VLS_functionalComponentArgsRest(__VLS_68));
    let __VLS_71;
    let __VLS_72;
    const __VLS_73 = ({remove: {}},
        {onRemove: (__VLS_ctx.removeSelected)});
    // @ts-ignore
    [business, readOnly, model, model, rules, selected, formFields, removeSelected,];
    var __VLS_70;
}
/** @type {__VLS_StyleScopedClasses['workflow-page']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-special-page']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-filter']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-designer-filter__fields']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-filter-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-filter-value']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-filter-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-filter-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-filter-value']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-standard-actions']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-process-designer']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

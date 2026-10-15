import SystemSelectField from './SystemSelectField.vue';
import SystemMenuTreeList from './SystemMenuTreeList.vue';
import SystemBooleanSwitch from './SystemBooleanSwitch.vue';
import SystemButton from './SystemButton.vue';
import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    menuId: undefined,
    systemId: '',
    parentId: 0,
    menuName: '',
    icon: '',
    orderNum: 0,
    isFrame: '1',
    path: '',
    isCache: '0',
    visible: '0',
    status: '0',
    remark: ''
});
const localPageCheckedKeys = reactive([]);
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        menuId: undefined,
        systemId: '',
        parentId: 0,
        menuName: '',
        icon: '',
        orderNum: 0,
        isFrame: '1',
        path: '',
        isCache: '0',
        visible: '0',
        status: '0',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
watch(() => props.pageCheckedKeys, (value) => {
    localPageCheckedKeys.splice(0, localPageCheckedKeys.length, ...value.map(String));
}, { immediate: true, deep: true });
function collectKeys(node, keys = []) {
    keys.push(String(node.id));
    for (const child of node.children || []) {
        collectKeys(child, keys);
    }
    return keys;
}
function togglePageNode(node, checked) {
    const next = new Set(localPageCheckedKeys);
    for (const key of collectKeys(node)) {
        if (checked) {
            next.add(key);
        }
        else {
            next.delete(key);
        }
    }
    localPageCheckedKeys.splice(0, localPageCheckedKeys.length, ...next);
}
function extractPageIds() {
    return localPageCheckedKeys
        .filter((key) => key.startsWith('page:'))
        .map((key) => key.replace(/^page:/, ''));
}
function handleSubmit() {
    emit('submit', {
        ...localModel,
        menuName: localModel.menuName.trim(),
        path: localModel.path?.trim(),
        remark: localModel.remark?.trim(),
        pageIds: extractPageIds()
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
/** @type {__VLS_StyleScopedClasses['dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['menu-page-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-card']} */ ;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "dialog-mask" },
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{ class: "dialog-card" },
    });
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{ class: "dialog-header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "dialog-eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
    (__VLS_ctx.title);
    // @ts-ignore
    [title,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            } },
        ...{ class: "dialog-close" },
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "dialog-grid" },
    });
    if (!__VLS_ctx.localModel.menuId) {
        // @ts-ignore
        [localModel,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        /** @type {[typeof SystemSelectField, ]} */ ;
        // @ts-ignore
        const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            modelValue: (__VLS_ctx.localModel.systemId),
            options: (__VLS_ctx.systems),
            disabled: true,
            optionLabel: "systemName",
            optionValue: "systemId",
            placeholder: "请选择",
        }));
        const __VLS_1 = __VLS_0({
            modelValue: (__VLS_ctx.localModel.systemId),
            options: (__VLS_ctx.systems),
            disabled: true,
            optionLabel: "systemName",
            optionValue: "systemId",
            placeholder: "请选择",
        }, ...__VLS_functionalComponentArgsRest(__VLS_0));
        // @ts-ignore
        [localModel, systems,];
    }
    if (__VLS_ctx.parentOptions.length) {
        // @ts-ignore
        [parentOptions,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        /** @type {[typeof SystemSelectField, ]} */ ;
        // @ts-ignore
        const __VLS_4 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            modelValue: (__VLS_ctx.localModel.parentId),
            options: (__VLS_ctx.parentOptions),
            optionLabel: "label",
            optionValue: "value",
            placeholder: "请选择",
        }));
        const __VLS_5 = __VLS_4({
            modelValue: (__VLS_ctx.localModel.parentId),
            options: (__VLS_ctx.parentOptions),
            optionLabel: "label",
            optionValue: "value",
            placeholder: "请选择",
        }, ...__VLS_functionalComponentArgsRest(__VLS_4));
        // @ts-ignore
        [localModel, parentOptions,];
    }
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.localModel.menuName),
        placeholder: "请输入菜单名称",
        type: "text",
    });
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.localModel.icon),
        placeholder: "请输入图标标识",
        type: "text",
    });
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        min: "0",
        type: "number",
    });
    (__VLS_ctx.localModel.orderNum);
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.localModel.path),
        placeholder: "请输入路由地址",
        type: "text",
    });
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemBooleanSwitch, ]} */ ;
    // @ts-ignore
    const __VLS_8 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
        modelValue: (__VLS_ctx.localModel.isFrame),
        activeValue: "0",
        'aria-label': "是否外链",
        inactiveValue: "1",
    }));
    const __VLS_9 = __VLS_8({
        modelValue: (__VLS_ctx.localModel.isFrame),
        activeValue: "0",
        'aria-label': "是否外链",
        inactiveValue: "1",
    }, ...__VLS_functionalComponentArgsRest(__VLS_8));
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_12 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.localModel.visible),
        options: ([{ value: '0', label: '显示' }, { value: '1', label: '隐藏' }]),
        placeholder: "请选择",
    }));
    const __VLS_13 = __VLS_12({
        modelValue: (__VLS_ctx.localModel.visible),
        options: ([{ value: '0', label: '显示' }, { value: '1', label: '隐藏' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_12));
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_16 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.localModel.status),
        options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
        placeholder: "请选择",
    }));
    const __VLS_17 = __VLS_16({
        modelValue: (__VLS_ctx.localModel.status),
        options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_16));
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "dialog-field dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.textarea)({
        value: (__VLS_ctx.localModel.remark),
        placeholder: "请输入备注",
        rows: "3",
    });
    // @ts-ignore
    [localModel,];
    __VLS_asFunctionalElement(__VLS_elements.fieldset, __VLS_elements.fieldset)({
        ...{ class: "menu-page-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.legend, __VLS_elements.legend)({});
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "menu-page-list" },
    });
    if (__VLS_ctx.pageOptions.length) {
        // @ts-ignore
        [pageOptions,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "menu-page-list__header" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    }
    if (__VLS_ctx.pageOptions.length) {
        // @ts-ignore
        [pageOptions,];
        /** @type {[typeof SystemMenuTreeList, ]} */ ;
        // @ts-ignore
        const __VLS_20 = __VLS_asFunctionalComponent(SystemMenuTreeList, new SystemMenuTreeList({
            ...{ 'onToggle': {} },
            checkedKeys: (__VLS_ctx.localPageCheckedKeys),
            nodes: (__VLS_ctx.pageOptions),
        }));
        const __VLS_21 = __VLS_20({
            ...{ 'onToggle': {} },
            checkedKeys: (__VLS_ctx.localPageCheckedKeys),
            nodes: (__VLS_ctx.pageOptions),
        }, ...__VLS_functionalComponentArgsRest(__VLS_20));
        let __VLS_23;
        let __VLS_24;
        const __VLS_25 = ({ toggle: {} },
            { onToggle: (__VLS_ctx.togglePageNode) });
        // @ts-ignore
        [pageOptions, localPageCheckedKeys, togglePageNode,];
        var __VLS_22;
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "menu-page-empty" },
        });
    }
    __VLS_asFunctionalElement(__VLS_elements.footer, __VLS_elements.footer)({
        ...{ class: "dialog-footer" },
    });
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_27 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        ...{ class: "dialog-btn--ghost" },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_28 = __VLS_27({
        ...{ 'onClick': {} },
        ...{ class: "dialog-btn--ghost" },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_27));
    let __VLS_30;
    let __VLS_31;
    const __VLS_32 = ({ click: {} },
        { onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            } });
    const { default: __VLS_33 } = __VLS_29.slots;
    var __VLS_29;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_35 = __VLS_34({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    let __VLS_37;
    let __VLS_38;
    const __VLS_39 = ({ click: {} },
        { onClick: (__VLS_ctx.handleSubmit) });
    const { default: __VLS_40 } = __VLS_36.slots;
    // @ts-ignore
    [loading, handleSubmit,];
    (__VLS_ctx.loading ? '保存中...' : '保存');
    // @ts-ignore
    [loading,];
    var __VLS_36;
}
/** @type {__VLS_StyleScopedClasses['dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-card']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['menu-page-field']} */ ;
/** @type {__VLS_StyleScopedClasses['menu-page-list']} */ ;
/** @type {__VLS_StyleScopedClasses['menu-page-list__header']} */ ;
/** @type {__VLS_StyleScopedClasses['menu-page-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-footer']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-btn--ghost']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

import SystemSelectField from './SystemSelectField.vue';
import { reactive, watch } from 'vue';
import SystemMenuTreeList from './SystemMenuTreeList.vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    systemId: undefined,
    systemCode: '',
    systemName: '',
    systemType: '1',
    icon: '',
    path: '',
    orderNum: 0,
    status: '0',
    menuIds: [],
    remark: ''
});
const localCheckedKeys = reactive([]);
watch(() => props.modelValue, (value) => {
    Object.assign(form, {
        systemId: undefined,
        systemCode: '',
        systemName: '',
        systemType: '1',
        icon: '',
        path: '',
        orderNum: 0,
        status: '0',
        menuIds: [],
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
watch(() => props.checkedKeys, (value) => {
    localCheckedKeys.splice(0, localCheckedKeys.length, ...value.map(String));
}, { immediate: true, deep: true });
function collectKeys(node, keys = []) {
    keys.push(String(node.id));
    for (const child of node.children || []) {
        collectKeys(child, keys);
    }
    return keys;
}
function toggleNode(node, checked) {
    const next = new Set(localCheckedKeys);
    for (const key of collectKeys(node)) {
        if (checked) {
            next.add(key);
        }
        else {
            next.delete(key);
        }
    }
    localCheckedKeys.splice(0, localCheckedKeys.length, ...next);
}
function extractMenuIds() {
    return localCheckedKeys
        .filter((key) => key.startsWith('menu:'))
        .map((key) => key.replace(/^menu:/, ''));
}
function handleSubmit() {
    emit('submit', {
        ...form,
        systemCode: form.systemCode.trim(),
        systemName: form.systemName.trim(),
        icon: form.icon?.trim(),
        path: form.path?.trim(),
        remark: form.remark?.trim(),
        menuIds: extractMenuIds()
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
/** @type {__VLS_StyleScopedClasses['module-dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-menu-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-menu-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-cancel']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-submit']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-submit']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-grid']} */ ;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "module-dialog-mask" },
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{ class: "module-dialog-panel" },
    });
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{ class: "module-dialog-header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "module-dialog-eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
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
        ...{ class: "module-dialog-close" },
        type: "button",
    });
    if (__VLS_ctx.errorMessage) {
        // @ts-ignore
        [errorMessage,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "module-dialog-error" },
        });
        (__VLS_ctx.errorMessage);
        // @ts-ignore
        [errorMessage,];
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "module-dialog-grid" },
    });
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.systemCode),
        maxlength: "64",
        placeholder: "请输入系统编码",
        type: "text",
    });
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.systemName),
        maxlength: "100",
        placeholder: "请输入系统名称",
        type: "text",
    });
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.systemType),
        options: ([{ value: '0', label: '系统管理' }, { value: '1', label: '业务平台' }]),
        placeholder: "请选择",
    }));
    const __VLS_1 = __VLS_0({
        modelValue: (__VLS_ctx.form.systemType),
        options: ([{ value: '0', label: '系统管理' }, { value: '1', label: '业务平台' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.icon),
        maxlength: "100",
        placeholder: "请输入图标标识",
        type: "text",
    });
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.form.path),
        maxlength: "255",
        placeholder: "例如 /system",
        type: "text",
    });
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        min: "0",
        type: "number",
    });
    (__VLS_ctx.form.orderNum);
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_4 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.status),
        options: ([{ value: '0', label: '正常' }, { value: '1', label: '停用' }]),
        placeholder: "请选择",
    }));
    const __VLS_5 = __VLS_4({
        modelValue: (__VLS_ctx.form.status),
        options: ([{ value: '0', label: '正常' }, { value: '1', label: '停用' }]),
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_4));
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.fieldset, __VLS_elements.fieldset)({
        ...{ class: "module-menu-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.legend, __VLS_elements.legend)({});
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "module-menu-list" },
    });
    if (__VLS_ctx.menuOptions.length) {
        // @ts-ignore
        [menuOptions,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "module-menu-list__header" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    }
    if (__VLS_ctx.menuOptions.length) {
        // @ts-ignore
        [menuOptions,];
        /** @type {[typeof SystemMenuTreeList, ]} */ ;
        // @ts-ignore
        const __VLS_8 = __VLS_asFunctionalComponent(SystemMenuTreeList, new SystemMenuTreeList({
            ...{ 'onToggle': {} },
            checkedKeys: (__VLS_ctx.localCheckedKeys),
            nodes: (__VLS_ctx.menuOptions),
        }));
        const __VLS_9 = __VLS_8({
            ...{ 'onToggle': {} },
            checkedKeys: (__VLS_ctx.localCheckedKeys),
            nodes: (__VLS_ctx.menuOptions),
        }, ...__VLS_functionalComponentArgsRest(__VLS_8));
        let __VLS_11;
        let __VLS_12;
        const __VLS_13 = ({ toggle: {} },
            { onToggle: (__VLS_ctx.toggleNode) });
        // @ts-ignore
        [menuOptions, localCheckedKeys, toggleNode,];
        var __VLS_10;
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "module-menu-empty" },
        });
    }
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "module-dialog-field module-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.textarea, __VLS_elements.textarea)({
        value: (__VLS_ctx.form.remark),
        maxlength: "500",
        placeholder: "请输入备注",
        rows: "4",
    });
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.footer, __VLS_elements.footer)({
        ...{ class: "module-dialog-actions" },
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            } },
        ...{ class: "module-dialog-cancel" },
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.handleSubmit) },
        disabled: (__VLS_ctx.loading),
        ...{ class: "module-dialog-submit" },
        type: "button",
    });
    // @ts-ignore
    [handleSubmit, loading,];
    (__VLS_ctx.loading ? '保存中...' : '保存');
    // @ts-ignore
    [loading,];
}
/** @type {__VLS_StyleScopedClasses['module-dialog-mask']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-error']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-menu-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-menu-list']} */ ;
/** @type {__VLS_StyleScopedClasses['module-menu-list__header']} */ ;
/** @type {__VLS_StyleScopedClasses['module-menu-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-cancel']} */ ;
/** @type {__VLS_StyleScopedClasses['module-dialog-submit']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

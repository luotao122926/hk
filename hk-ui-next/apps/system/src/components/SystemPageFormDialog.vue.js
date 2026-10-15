import SystemSelectField from './SystemSelectField.vue';
import SystemBooleanSwitch from './SystemBooleanSwitch.vue';
import SystemButton from './SystemButton.vue';
import SystemDialog from './SystemDialog.vue';
import { computed, reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    pageName: '',
    systemId: undefined,
    menuId: undefined,
    parentId: 0,
    orderNum: 0,
    path: '',
    component: '',
    routeName: '',
    isFrame: '1',
    isCache: '0',
    visible: '0',
    status: '0',
    icon: '',
    remark: ''
});
const parentPageOptions = computed(() => {
    const excludedIds = new Set();
    const currentId = form.pageId == null ? '' : String(form.pageId);
    function excludeDescendants(pageId) {
        if (!pageId || excludedIds.has(pageId)) {
            return;
        }
        excludedIds.add(pageId);
        props.pages
            .filter((page) => String(page.parentId ?? 0) === pageId)
            .forEach((page) => excludeDescendants(String(page.pageId ?? '')));
    }
    excludeDescendants(currentId);
    const availablePages = props.pages.filter((page) => !excludedIds.has(String(page.pageId ?? '')));
    if (!availablePages.length) {
        return [];
    }
    const availableIds = new Set(availablePages.map((page) => String(page.pageId ?? '')));
    const childrenByParent = new Map();
    availablePages.forEach((page) => {
        const parentId = String(page.parentId ?? 0);
        const siblings = childrenByParent.get(parentId) || [];
        siblings.push(page);
        childrenByParent.set(parentId, siblings);
    });
    childrenByParent.forEach((siblings) => siblings.sort((a, b) => (a.orderNum ?? 0) - (b.orderNum ?? 0)));
    const result = [{ pageId: 0, pageName: '顶级页面' }];
    function append(page, level) {
        if (page.pageId == null) {
            return;
        }
        result.push({
            pageId: page.pageId,
            pageName: `${level > 0 ? `${'\u00a0\u00a0'.repeat(level)}- ` : ''}${page.pageName}`
        });
        (childrenByParent.get(String(page.pageId)) || []).forEach((child) => append(child, level + 1));
    }
    availablePages
        .filter((page) => {
        const parentId = String(page.parentId ?? 0);
        return parentId === '0' || !availableIds.has(parentId);
    })
        .forEach((page) => append(page, 0));
    return result;
});
watch(() => props.modelValue, (value) => {
    Object.assign(form, {
        pageName: '',
        systemId: undefined,
        menuId: undefined,
        parentId: 0,
        orderNum: 0,
        path: '',
        component: '',
        routeName: '',
        isFrame: '1',
        isCache: '0',
        visible: '0',
        status: '0',
        icon: '',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
function handleMenuChange(value) {
    const menuId = Array.isArray(value) ? null : value;
    form.menuId = menuId ?? undefined;
    form.parentId = 0;
    emit('menuChange', menuId);
}
function handleSubmit() {
    emit('submit', {
        ...form,
        pageName: form.pageName.trim(),
        path: form.path.trim(),
        component: form.component?.trim(),
        routeName: form.routeName?.trim(),
        remark: form.remark?.trim()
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
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "页面管理",
    width: "min(980px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "页面管理",
    width: "min(980px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
if (__VLS_ctx.form.pageId == null) {
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.systemId),
        options: (__VLS_ctx.systems),
        disabled: true,
        optionLabel: "systemName",
        optionValue: "systemId",
        placeholder: "请选择",
    }));
    const __VLS_10 = __VLS_9({
        modelValue: (__VLS_ctx.form.systemId),
        options: (__VLS_ctx.systems),
        disabled: true,
        optionLabel: "systemName",
        optionValue: "systemId",
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_9));
    // @ts-ignore
    [form, systems,];
}
if (__VLS_ctx.form.pageId == null) {
    // @ts-ignore
    [form,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_13 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        ...{ 'onChange': {} },
        modelValue: (__VLS_ctx.form.menuId),
        disabled: (__VLS_ctx.menus.length === 0),
        options: (__VLS_ctx.menus),
        placeholder: (__VLS_ctx.menus.length ? '请选择' : '当前系统暂无菜单'),
        optionLabel: "label",
        optionValue: "value",
    }));
    const __VLS_14 = __VLS_13({
        ...{ 'onChange': {} },
        modelValue: (__VLS_ctx.form.menuId),
        disabled: (__VLS_ctx.menus.length === 0),
        options: (__VLS_ctx.menus),
        placeholder: (__VLS_ctx.menus.length ? '请选择' : '当前系统暂无菜单'),
        optionLabel: "label",
        optionValue: "value",
    }, ...__VLS_functionalComponentArgsRest(__VLS_13));
    let __VLS_16;
    let __VLS_17;
    const __VLS_18 = ({ change: {} },
        { onChange: (__VLS_ctx.handleMenuChange) });
    // @ts-ignore
    [form, menus, menus, menus, handleMenuChange,];
    var __VLS_15;
}
if (__VLS_ctx.parentPageOptions.length) {
    // @ts-ignore
    [parentPageOptions,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_20 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.parentId),
        options: (__VLS_ctx.parentPageOptions),
        optionLabel: "pageName",
        optionValue: "pageId",
        placeholder: "请选择",
    }));
    const __VLS_21 = __VLS_20({
        modelValue: (__VLS_ctx.form.parentId),
        options: (__VLS_ctx.parentPageOptions),
        optionLabel: "pageName",
        optionValue: "pageId",
        placeholder: "请选择",
    }, ...__VLS_functionalComponentArgsRest(__VLS_20));
    // @ts-ignore
    [form, parentPageOptions,];
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    placeholder: "请输入页面名称",
});
(__VLS_ctx.form.pageName);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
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
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    placeholder: "例如 users",
});
(__VLS_ctx.form.path);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    placeholder: "例如 hk-system/user/index",
});
(__VLS_ctx.form.component);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    placeholder: "请输入路由名称",
});
(__VLS_ctx.form.routeName);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    placeholder: "请输入图标标识",
});
(__VLS_ctx.form.icon);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_24 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}));
const __VLS_25 = __VLS_24({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_24));
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_28 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.visible),
    options: ([{ value: '0', label: '显示' }, { value: '1', label: '隐藏' }]),
    placeholder: "请选择",
}));
const __VLS_29 = __VLS_28({
    modelValue: (__VLS_ctx.form.visible),
    options: ([{ value: '0', label: '显示' }, { value: '1', label: '隐藏' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_28));
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_32 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.form.isCache),
    activeLabel: "缓存",
    activeValue: "0",
    'aria-label': "页面缓存",
    inactiveLabel: "不缓存",
    inactiveValue: "1",
}));
const __VLS_33 = __VLS_32({
    modelValue: (__VLS_ctx.form.isCache),
    activeLabel: "缓存",
    activeValue: "0",
    'aria-label': "页面缓存",
    inactiveLabel: "不缓存",
    inactiveValue: "1",
}, ...__VLS_functionalComponentArgsRest(__VLS_32));
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.form.remark),
    rows: "3",
});
// @ts-ignore
[form,];
{
    const { footer: __VLS_36 } = __VLS_2.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_36);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_37 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_38 = __VLS_37({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_37));
    let __VLS_40;
    let __VLS_41;
    const __VLS_42 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_43 } = __VLS_39.slots;
    var __VLS_39;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_44 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_45 = __VLS_44({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_44));
    let __VLS_47;
    let __VLS_48;
    const __VLS_49 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_50 } = __VLS_46.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '保存中...' : '保存');
    // @ts-ignore
    [loading,];
    var __VLS_46;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

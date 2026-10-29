/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {shallowRef, useTemplateRef} from 'vue';
import {exportCommonExcelData, exportCommonExcelTemplate, importCommonExcelData, showWarn} from '@hk/core';
import SystemButton from './SystemButton.vue';
import SystemMoreActions from './SystemMoreActions.vue';

const {defineProps, defineEmits, defineSlots, withDefaults,} = {};
const props = withDefaults(defineProps(), {
    hasRows: false,
    updateSupport: false,
    ignorePermission: false,
    embedded: false
});
const emit = defineEmits();
const __VLS_slots = defineSlots();
void __VLS_slots;
const exportingScope = shallowRef(null);
const exportingTemplate = shallowRef(false);
const importing = shallowRef(false);
const exportMenuOpen = shallowRef(false);
const fileInput = useTemplateRef('fileInput');

function accessIgnoreValue() {
    return props.ignorePermission ? 'true' : undefined;
}

async function handleExport(scope) {
    if (exportingScope.value || exportingTemplate.value || importing.value) {
        return;
    }
    exportingScope.value = scope;
    try {
        await exportCommonExcelData(props.serviceName, props.businessType, props.query, props.filename, scope);
    } catch (error) {
        console.error(error);
    } finally {
        exportingScope.value = null;
    }
}

async function handleExportTemplate() {
    if (exportingScope.value || exportingTemplate.value || importing.value) {
        return;
    }
    exportingTemplate.value = true;
    try {
        await exportCommonExcelTemplate(props.serviceName, props.businessType, props.filename.replace(/\.xlsx$/i, '-模板.xlsx'));
    } catch (error) {
        console.error(error);
    } finally {
        exportingTemplate.value = false;
    }
}

function chooseImportFile() {
    if (importing.value) {
        return;
    }
    fileInput.value?.click();
}

function closeExportMenu(event) {
    const currentTarget = event.currentTarget;
    if (event.relatedTarget instanceof Node && currentTarget.contains(event.relatedTarget)) {
        return;
    }
    exportMenuOpen.value = false;
}

async function handleImportFile(event) {
    const input = event.target;
    const file = input.files?.[0];
    input.value = '';
    if (!file || importing.value) {
        return;
    }
    if (!/\.(xlsx|xls)$/i.test(file.name)) {
        await showWarn('请选择 .xls 或 .xlsx 格式的 Excel 文件');
        return;
    }
    importing.value = true;
    try {
        const response = await importCommonExcelData(props.serviceName, props.businessType, file, props.updateSupport);
        emit('imported');
        await showWarn(response.data?.message || response.msg || '导入完成', {title: '导入结果', confirmText: '确认'});
    } catch (error) {
        console.error(error);
    } finally {
        importing.value = false;
    }
}

const __VLS_defaults = {
    hasRows: false,
    updateSupport: false,
    ignorePermission: false,
    embedded: false
};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(exportMenuOpen, {});
// @ts-ignore
__VLS_withDotValue(exportingScope, {});
// @ts-ignore
__VLS_withDotValue(exportingTemplate, {});
// @ts-ignore
__VLS_withDotValue(importing, {});
void {};
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-group']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-group']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    ...{class: ({'system-excel-actions--embedded': __VLS_ctx.embedded})},
    ...{class: "system-excel-actions"},
});
/** @type {__VLS_StyleScopedClasses['system-excel-actions--embedded']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions']} */
;
if (!__VLS_ctx.embedded) {
    const __VLS_0 = SystemMoreActions || SystemMoreActions;
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
        // @ts-ignore
    }));
    const __VLS_2 = __VLS_1({}, ...__VLS_functionalComponentArgsRest(__VLS_1));
    const {default: __VLS_5} = __VLS_nonNull(__VLS_3.slots);
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{
            onFocusin: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(!__VLS_ctx.embedded))
                        throw 0;
                    return (exportMenuOpen.value = true);
                    // @ts-ignore
                    [embedded, embedded, exportMenuOpen,];
                }
        },
        ...{onFocusout: (closeExportMenu)},
        ...{
            onMouseenter: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(!__VLS_ctx.embedded))
                        throw 0;
                    return (exportMenuOpen.value = true);
                    // @ts-ignore
                    [exportMenuOpen,];
                }
        },
        ...{
            onMouseleave: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(!__VLS_ctx.embedded))
                        throw 0;
                    return (exportMenuOpen.value = false);
                    // @ts-ignore
                    [exportMenuOpen,];
                }
        },
        'data-button-access-ignore': (accessIgnoreValue()),
        ...{class: "system-excel-actions__export-group"},
        'data-button-name': "导出当前|导出全部|导出模板",
    });
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__export-group']} */
    ;
    const __VLS_7 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_8 = __VLS_asFunctionalComponent1(__VLS_7, new __VLS_7({
        // @ts-ignore
        ...{'onClick': {}},
        'aria-expanded': (exportMenuOpen.value),
        dataButtonAccessIgnore: (accessIgnoreValue()),
        'aria-haspopup': "menu", ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_9 = __VLS_8({
        ...{'onClick': {}},
        'aria-expanded': (exportMenuOpen.value),
        dataButtonAccessIgnore: (accessIgnoreValue()),
        'aria-haspopup': "menu",
        ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_8));
    let __VLS_12;
    const __VLS_13 = {
        /** @type {typeof __VLS_12.click} */
        onClick: () => {
        },
    };
    void __VLS_13;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__export-trigger']} */
    ;
    const {default: __VLS_14} = __VLS_nonNull(__VLS_10.slots);
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        'aria-hidden': "true",
        ...{class: "system-excel-actions__chevron"},
    });
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__chevron']} */
    ;
    // @ts-ignore
    [exportMenuOpen,];
    var __VLS_10;
    var __VLS_11;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "system-excel-actions__export-menu"},
        role: "menu",
    });
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
    ;
    const __VLS_15 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_16 = __VLS_asFunctionalComponent1(__VLS_15, new __VLS_15({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_17 = __VLS_16({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_16));
    let __VLS_20;
    const __VLS_21 = {
        /** @type {typeof __VLS_20.click} */
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                if (!(!__VLS_ctx.embedded))
                    throw 0;
                return (handleExport('CURRENT'));
                // @ts-ignore
                [hasRows, exportingScope, exportingTemplate, importing,];
            },
    };
    void __VLS_21;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
    ;
    const {default: __VLS_22} = __VLS_nonNull(__VLS_18.slots);
    (exportingScope.value === 'CURRENT' ? '导出中...' : '导出当前');
    // @ts-ignore
    [exportingScope,];
    var __VLS_18;
    var __VLS_19;
    const __VLS_23 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_24 = __VLS_asFunctionalComponent1(__VLS_23, new __VLS_23({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_25 = __VLS_24({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_24));
    let __VLS_28;
    const __VLS_29 = {
        /** @type {typeof __VLS_28.click} */
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                if (!(!__VLS_ctx.embedded))
                    throw 0;
                return (handleExport('ALL'));
                // @ts-ignore
                [hasRows, exportingScope, exportingTemplate, importing,];
            },
    };
    void __VLS_29;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
    ;
    const {default: __VLS_30} = __VLS_nonNull(__VLS_26.slots);
    (exportingScope.value === 'ALL' ? '导出中...' : '导出全部');
    // @ts-ignore
    [exportingScope,];
    var __VLS_26;
    var __VLS_27;
    const __VLS_31 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_32 = __VLS_asFunctionalComponent1(__VLS_31, new __VLS_31({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_33 = __VLS_32({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_32));
    let __VLS_36;
    const __VLS_37 = {
        /** @type {typeof __VLS_36.click} */
        onClick: (handleExportTemplate),
    };
    void __VLS_37;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
    ;
    const {default: __VLS_38} = __VLS_nonNull(__VLS_34.slots);
    (exportingTemplate.value ? '导出中...' : '导出模板');
    // @ts-ignore
    [exportingScope, exportingTemplate, exportingTemplate, importing,];
    var __VLS_34;
    var __VLS_35;
    const __VLS_39 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_40 = __VLS_asFunctionalComponent1(__VLS_39, new __VLS_39({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_41 = __VLS_40({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_40));
    let __VLS_44;
    const __VLS_45 = {
        /** @type {typeof __VLS_44.click} */
        onClick: (chooseImportFile),
    };
    void __VLS_45;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__import-trigger']} */
    ;
    const {default: __VLS_46} = __VLS_nonNull(__VLS_42.slots);
    (importing.value ? '导入中...' : '导入');
    // @ts-ignore
    [exportingScope, exportingTemplate, importing, importing,];
    var __VLS_42;
    var __VLS_43;
    // @ts-ignore
    [];
    var __VLS_3;
} else {
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{
            onFocusin: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!!(!__VLS_ctx.embedded))
                        throw 0;
                    return (exportMenuOpen.value = true);
                    // @ts-ignore
                    [exportMenuOpen,];
                }
        },
        ...{onFocusout: (closeExportMenu)},
        ...{
            onMouseenter: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!!(!__VLS_ctx.embedded))
                        throw 0;
                    return (exportMenuOpen.value = true);
                    // @ts-ignore
                    [exportMenuOpen,];
                }
        },
        ...{
            onMouseleave: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!!(!__VLS_ctx.embedded))
                        throw 0;
                    return (exportMenuOpen.value = false);
                    // @ts-ignore
                    [exportMenuOpen,];
                }
        },
        'data-button-access-ignore': (accessIgnoreValue()),
        ...{class: "system-excel-actions__export-group"},
        'data-button-name': "导出当前|导出全部|导出模板",
    });
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__export-group']} */
    ;
    const __VLS_48 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_49 = __VLS_asFunctionalComponent1(__VLS_48, new __VLS_48({
        // @ts-ignore
        ...{'onClick': {}},
        'aria-expanded': (exportMenuOpen.value),
        dataButtonAccessIgnore: (accessIgnoreValue()),
        'aria-haspopup': "menu", ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_50 = __VLS_49({
        ...{'onClick': {}},
        'aria-expanded': (exportMenuOpen.value),
        dataButtonAccessIgnore: (accessIgnoreValue()),
        'aria-haspopup': "menu",
        ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_49));
    let __VLS_53;
    const __VLS_54 = {
        /** @type {typeof __VLS_53.click} */
        onClick: () => {
        },
    };
    void __VLS_54;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__export-trigger']} */
    ;
    const {default: __VLS_55} = __VLS_nonNull(__VLS_51.slots);
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        'aria-hidden': "true",
        ...{class: "system-excel-actions__chevron"},
    });
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__chevron']} */
    ;
    // @ts-ignore
    [exportMenuOpen,];
    var __VLS_51;
    var __VLS_52;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "system-excel-actions__export-menu"},
        role: "menu",
    });
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
    ;
    const __VLS_56 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_57 = __VLS_asFunctionalComponent1(__VLS_56, new __VLS_56({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_58 = __VLS_57({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_57));
    let __VLS_61;
    const __VLS_62 = {
        /** @type {typeof __VLS_61.click} */
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                if (!!(!__VLS_ctx.embedded))
                    throw 0;
                return (handleExport('CURRENT'));
                // @ts-ignore
                [hasRows, exportingScope, exportingTemplate, importing,];
            },
    };
    void __VLS_62;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
    ;
    const {default: __VLS_63} = __VLS_nonNull(__VLS_59.slots);
    (exportingScope.value === 'CURRENT' ? '导出中...' : '导出当前');
    // @ts-ignore
    [exportingScope,];
    var __VLS_59;
    var __VLS_60;
    const __VLS_64 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_65 = __VLS_asFunctionalComponent1(__VLS_64, new __VLS_64({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_66 = __VLS_65({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_65));
    let __VLS_69;
    const __VLS_70 = {
        /** @type {typeof __VLS_69.click} */
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                if (!!(!__VLS_ctx.embedded))
                    throw 0;
                return (handleExport('ALL'));
                // @ts-ignore
                [hasRows, exportingScope, exportingTemplate, importing,];
            },
    };
    void __VLS_70;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
    ;
    const {default: __VLS_71} = __VLS_nonNull(__VLS_67.slots);
    (exportingScope.value === 'ALL' ? '导出中...' : '导出全部');
    // @ts-ignore
    [exportingScope,];
    var __VLS_67;
    var __VLS_68;
    const __VLS_72 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_73 = __VLS_asFunctionalComponent1(__VLS_72, new __VLS_72({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_74 = __VLS_73({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_73));
    let __VLS_77;
    const __VLS_78 = {
        /** @type {typeof __VLS_77.click} */
        onClick: (handleExportTemplate),
    };
    void __VLS_78;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
    ;
    const {default: __VLS_79} = __VLS_nonNull(__VLS_75.slots);
    (exportingTemplate.value ? '导出中...' : '导出模板');
    // @ts-ignore
    [exportingScope, exportingTemplate, exportingTemplate, importing,];
    var __VLS_75;
    var __VLS_76;
    const __VLS_80 = SystemButton || SystemButton;
    // @ts-ignore
    const __VLS_81 = __VLS_asFunctionalComponent1(__VLS_80, new __VLS_80({
        // @ts-ignore
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value), ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_82 = __VLS_81({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (accessIgnoreValue()),
        disabled: (exportingScope.value !== null || exportingTemplate.value || importing.value),
        ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_81));
    let __VLS_85;
    const __VLS_86 = {
        /** @type {typeof __VLS_85.click} */
        onClick: (chooseImportFile),
    };
    void __VLS_86;
    /** @type {__VLS_StyleScopedClasses['system-excel-actions__import-trigger']} */
    ;
    const {default: __VLS_87} = __VLS_nonNull(__VLS_83.slots);
    (importing.value ? '导入中...' : '导入');
    // @ts-ignore
    [exportingScope, exportingTemplate, importing, importing,];
    var __VLS_83;
    var __VLS_84;
}
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    ...{onChange: (handleImportFile)},
    ref: "fileInput",
    accept: ".xls,.xlsx,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    ...{class: "system-excel-actions__file"},
    type: "file",
});
/** @type {__VLS_StyleScopedClasses['system-excel-actions__file']} */
;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};

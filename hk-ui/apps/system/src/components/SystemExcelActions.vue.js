/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {shallowRef, useTemplateRef} from 'vue';
import {exportCommonExcelData, exportCommonExcelTemplate, importCommonExcelData, showWarn} from '@hk/core';
import SystemButton from './SystemButton.vue';
import SystemMoreActions from './SystemMoreActions.vue';

const props = withDefaults(defineProps(), {
    hasRows: false,
    updateSupport: false,
    ignorePermission: false,
    embedded: false
});
const emit = defineEmits();
const __VLS_slots = defineSlots();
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

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    hasRows: false,
    updateSupport: false,
    ignorePermission: false,
    embedded: false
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
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{class: ({'system-excel-actions--embedded': __VLS_ctx.embedded})},
    ...{class: "system-excel-actions"},
});
// @ts-ignore
[embedded,];
if (!__VLS_ctx.embedded) {
    // @ts-ignore
    [embedded,];
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_1 = __VLS_0({}, ...__VLS_functionalComponentArgsRest(__VLS_0));
    const {default: __VLS_3} = __VLS_2.slots;
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{
            onFocusin: (...[$event]) => {
                if (!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.exportMenuOpen = true;
                // @ts-ignore
                [exportMenuOpen,];
            }
        },
        ...{onFocusout: (__VLS_ctx.closeExportMenu)},
        ...{
            onMouseenter: (...[$event]) => {
                if (!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.exportMenuOpen = true;
                // @ts-ignore
                [exportMenuOpen, closeExportMenu,];
            }
        },
        ...{
            onMouseleave: (...[$event]) => {
                if (!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.exportMenuOpen = false;
                // @ts-ignore
                [exportMenuOpen,];
            }
        },
        'data-button-access-ignore': (__VLS_ctx.accessIgnoreValue()),
        ...{class: "system-excel-actions__export-group"},
        'data-button-name': "导出当前|导出全部|导出模板",
    });
    // @ts-ignore
    [accessIgnoreValue,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_5 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        'aria-expanded': (__VLS_ctx.exportMenuOpen),
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        'aria-haspopup': "menu",
        ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_6 = __VLS_5({
        ...{'onClick': {}},
        'aria-expanded': (__VLS_ctx.exportMenuOpen),
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        'aria-haspopup': "menu",
        ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_5));
    let __VLS_8;
    let __VLS_9;
    const __VLS_10 = ({click: {}},
        {
            onClick: () => {
            }
        });
    const {default: __VLS_11} = __VLS_7.slots;
    // @ts-ignore
    [exportMenuOpen, accessIgnoreValue,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{class: "system-excel-actions__chevron"},
    });
    var __VLS_7;
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "system-excel-actions__export-menu"},
        role: "menu",
    });
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_12 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_13 = __VLS_12({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_12));
    let __VLS_15;
    let __VLS_16;
    const __VLS_17 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.handleExport('CURRENT');
                // @ts-ignore
                [accessIgnoreValue, hasRows, exportingScope, exportingTemplate, importing, handleExport,];
            }
        });
    const {default: __VLS_18} = __VLS_14.slots;
    (__VLS_ctx.exportingScope === 'CURRENT' ? '导出中...' : '导出当前');
    // @ts-ignore
    [exportingScope,];
    var __VLS_14;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_19 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_20 = __VLS_19({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_19));
    let __VLS_22;
    let __VLS_23;
    const __VLS_24 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.handleExport('ALL');
                // @ts-ignore
                [accessIgnoreValue, hasRows, exportingScope, exportingTemplate, importing, handleExport,];
            }
        });
    const {default: __VLS_25} = __VLS_21.slots;
    (__VLS_ctx.exportingScope === 'ALL' ? '导出中...' : '导出全部');
    // @ts-ignore
    [exportingScope,];
    var __VLS_21;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_26 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_27 = __VLS_26({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_26));
    let __VLS_29;
    let __VLS_30;
    const __VLS_31 = ({click: {}},
        {onClick: (__VLS_ctx.handleExportTemplate)});
    const {default: __VLS_32} = __VLS_28.slots;
    // @ts-ignore
    [accessIgnoreValue, exportingScope, exportingTemplate, importing, handleExportTemplate,];
    (__VLS_ctx.exportingTemplate ? '导出中...' : '导出模板');
    // @ts-ignore
    [exportingTemplate,];
    var __VLS_28;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_33 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_34 = __VLS_33({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_33));
    let __VLS_36;
    let __VLS_37;
    const __VLS_38 = ({click: {}},
        {onClick: (__VLS_ctx.chooseImportFile)});
    const {default: __VLS_39} = __VLS_35.slots;
    // @ts-ignore
    [accessIgnoreValue, exportingScope, exportingTemplate, importing, chooseImportFile,];
    (__VLS_ctx.importing ? '导入中...' : '导入');
    // @ts-ignore
    [importing,];
    var __VLS_35;
    var __VLS_2;
} else {
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{
            onFocusin: (...[$event]) => {
                if (!!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.exportMenuOpen = true;
                // @ts-ignore
                [exportMenuOpen,];
            }
        },
        ...{onFocusout: (__VLS_ctx.closeExportMenu)},
        ...{
            onMouseenter: (...[$event]) => {
                if (!!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.exportMenuOpen = true;
                // @ts-ignore
                [exportMenuOpen, closeExportMenu,];
            }
        },
        ...{
            onMouseleave: (...[$event]) => {
                if (!!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.exportMenuOpen = false;
                // @ts-ignore
                [exportMenuOpen,];
            }
        },
        'data-button-access-ignore': (__VLS_ctx.accessIgnoreValue()),
        ...{class: "system-excel-actions__export-group"},
        'data-button-name': "导出当前|导出全部|导出模板",
    });
    // @ts-ignore
    [accessIgnoreValue,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        'aria-expanded': (__VLS_ctx.exportMenuOpen),
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        'aria-haspopup': "menu",
        ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_42 = __VLS_41({
        ...{'onClick': {}},
        'aria-expanded': (__VLS_ctx.exportMenuOpen),
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        'aria-haspopup': "menu",
        ...{class: "system-excel-actions__export-trigger"},
        dataButtonName: "导出当前|导出全部|导出模板",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    let __VLS_44;
    let __VLS_45;
    const __VLS_46 = ({click: {}},
        {
            onClick: () => {
            }
        });
    const {default: __VLS_47} = __VLS_43.slots;
    // @ts-ignore
    [exportMenuOpen, accessIgnoreValue,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{class: "system-excel-actions__chevron"},
    });
    var __VLS_43;
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "system-excel-actions__export-menu"},
        role: "menu",
    });
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_48 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_49 = __VLS_48({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出当前",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_48));
    let __VLS_51;
    let __VLS_52;
    const __VLS_53 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.handleExport('CURRENT');
                // @ts-ignore
                [accessIgnoreValue, hasRows, exportingScope, exportingTemplate, importing, handleExport,];
            }
        });
    const {default: __VLS_54} = __VLS_50.slots;
    (__VLS_ctx.exportingScope === 'CURRENT' ? '导出中...' : '导出当前');
    // @ts-ignore
    [exportingScope,];
    var __VLS_50;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_55 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_56 = __VLS_55({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (!__VLS_ctx.hasRows || __VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出全部",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_55));
    let __VLS_58;
    let __VLS_59;
    const __VLS_60 = ({click: {}},
        {
            onClick: (...[$event]) => {
                if (!!(!__VLS_ctx.embedded))
                    return;
                __VLS_ctx.handleExport('ALL');
                // @ts-ignore
                [accessIgnoreValue, hasRows, exportingScope, exportingTemplate, importing, handleExport,];
            }
        });
    const {default: __VLS_61} = __VLS_57.slots;
    (__VLS_ctx.exportingScope === 'ALL' ? '导出中...' : '导出全部');
    // @ts-ignore
    [exportingScope,];
    var __VLS_57;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_62 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }));
    const __VLS_63 = __VLS_62({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__menu-item"},
        dataButtonName: "导出模板",
        role: "menuitem",
        type: "button",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_62));
    let __VLS_65;
    let __VLS_66;
    const __VLS_67 = ({click: {}},
        {onClick: (__VLS_ctx.handleExportTemplate)});
    const {default: __VLS_68} = __VLS_64.slots;
    // @ts-ignore
    [accessIgnoreValue, exportingScope, exportingTemplate, importing, handleExportTemplate,];
    (__VLS_ctx.exportingTemplate ? '导出中...' : '导出模板');
    // @ts-ignore
    [exportingTemplate,];
    var __VLS_64;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_69 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }));
    const __VLS_70 = __VLS_69({
        ...{'onClick': {}},
        dataButtonAccessIgnore: (__VLS_ctx.accessIgnoreValue()),
        disabled: (__VLS_ctx.exportingScope !== null || __VLS_ctx.exportingTemplate || __VLS_ctx.importing),
        ...{class: "system-excel-actions__import-trigger"},
        dataButtonName: "导入",
        type: "button",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_69));
    let __VLS_72;
    let __VLS_73;
    const __VLS_74 = ({click: {}},
        {onClick: (__VLS_ctx.chooseImportFile)});
    const {default: __VLS_75} = __VLS_71.slots;
    // @ts-ignore
    [accessIgnoreValue, exportingScope, exportingTemplate, importing, chooseImportFile,];
    (__VLS_ctx.importing ? '导入中...' : '导入');
    // @ts-ignore
    [importing,];
    var __VLS_71;
}
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{onChange: (__VLS_ctx.handleImportFile)},
    ref: "fileInput",
    accept: ".xls,.xlsx,application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    ...{class: "system-excel-actions__file"},
    type: "file",
});
/** @type {typeof __VLS_ctx.fileInput} */
;
// @ts-ignore
[handleImportFile, fileInput,];
/** @type {__VLS_StyleScopedClasses['system-excel-actions--embedded']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-group']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__import-trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-group']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__export-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__menu-item']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__import-trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-excel-actions__file']} */
;
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};

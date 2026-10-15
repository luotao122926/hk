/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { ref, shallowRef, useTemplateRef, watch } from 'vue';
import { useWorkspaceTheme } from './workspace-theme';
import { useWorkspaceFloatingMenu } from './useWorkspaceFloatingMenu';
const props = defineProps();
const userIdRef = ref(props.userId);
const triggerRef = useTemplateRef('trigger');
const panelRef = useTemplateRef('panel');
const { open, panelStyle, close, toggle } = useWorkspaceFloatingMenu(triggerRef, panelRef, 350);
const { theme, themes, changed, loading, saving, previewTheme, resetPreview, saveTheme } = useWorkspaceTheme(userIdRef);
const saveFailed = shallowRef(false);
watch(() => props.userId, (value) => {
    userIdRef.value = value;
});
function chooseTheme(next) {
    previewTheme(next);
}
async function save() {
    saveFailed.value = false;
    try {
        await saveTheme();
        close();
    }
    catch {
        saveFailed.value = true;
    }
}
watch(open, (visible) => {
    if (!visible) {
        resetPreview();
    }
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['hk-header-tool']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-tool']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__close']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option__preview']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-token']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "hk-appearance-menu" },
});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.toggle) },
    ref: "trigger",
    'aria-expanded': (__VLS_ctx.open),
    'aria-haspopup': "dialog",
    ...{ class: "hk-header-tool" },
    type: "button",
});
/** @type {typeof __VLS_ctx.trigger} */ ;
// @ts-ignore
[toggle, open, trigger,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "hk-header-tool__icon" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
const __VLS_0 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */ ;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const { default: __VLS_4 } = __VLS_3.slots;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ref: "panel",
        ...{ style: (__VLS_ctx.panelStyle) },
        'aria-label': "个性化设置",
        ...{ class: "hk-appearance-panel" },
        role: "dialog",
    });
    /** @type {typeof __VLS_ctx.panel} */ ;
    // @ts-ignore
    [panelStyle, panel,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-appearance-panel__header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "hk-appearance-panel__eyebrow" },
    });
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.close) },
        'aria-label': "关闭个性化设置",
        ...{ class: "hk-appearance-panel__close" },
        type: "button",
    });
    // @ts-ignore
    [close,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "hk-appearance-panel__hint" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-appearance-panel__section" },
    });
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "hk-appearance-panel__label" },
    });
    for (const [item] of __VLS_getVForSourceType((__VLS_ctx.themes))) {
        // @ts-ignore
        [themes,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{ onClick: (...[$event]) => {
                    if (!(__VLS_ctx.open))
                        return;
                    __VLS_ctx.chooseTheme(item);
                    // @ts-ignore
                    [chooseTheme,];
                } },
            key: (item.id),
            ...{ class: ({ 'is-selected': item.id === __VLS_ctx.theme.id }) },
            disabled: (__VLS_ctx.loading || __VLS_ctx.saving),
            ...{ class: "hk-theme-option" },
            type: "button",
        });
        // @ts-ignore
        [theme, loading, saving,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "hk-theme-option__preview" },
        });
        __VLS_asFunctionalElement(__VLS_elements.i)({
            ...{ style: ({ background: item.menuBackground }) },
        });
        __VLS_asFunctionalElement(__VLS_elements.i)({
            ...{ style: ({ background: item.pageBackground }) },
        });
        __VLS_asFunctionalElement(__VLS_elements.i)({
            ...{ style: ({ background: item.buttonBackground }) },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "hk-theme-option__name" },
        });
        (item.name);
        if (item.id === __VLS_ctx.theme.id) {
            // @ts-ignore
            [theme,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                'aria-hidden': "true",
                ...{ class: "hk-theme-option__check" },
            });
        }
    }
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-appearance-panel__section hk-appearance-panel__tokens" },
    });
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "hk-appearance-panel__label" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-theme-token" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.code, __VLS_elements.code)({});
    (__VLS_ctx.theme.pageBackground);
    // @ts-ignore
    [theme,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-theme-token" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.code, __VLS_elements.code)({});
    (__VLS_ctx.theme.menuBackground);
    // @ts-ignore
    [theme,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-theme-token" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.code, __VLS_elements.code)({
        ...{ style: ({ backgroundColor: __VLS_ctx.theme.buttonBackground, color: __VLS_ctx.theme.buttonText }) },
    });
    // @ts-ignore
    [theme, theme,];
    (__VLS_ctx.theme.buttonBackground);
    // @ts-ignore
    [theme,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "hk-appearance-panel__footer" },
    });
    if (__VLS_ctx.saveFailed) {
        // @ts-ignore
        [saveFailed,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    }
    else if (__VLS_ctx.loading) {
        // @ts-ignore
        [loading,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    }
    else {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (__VLS_ctx.changed ? '当前修改尚未保存' : '当前设置已保存');
        // @ts-ignore
        [changed,];
    }
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.save) },
        disabled: (!__VLS_ctx.changed || __VLS_ctx.loading || __VLS_ctx.saving),
        ...{ class: "hk-appearance-panel__save" },
        type: "button",
    });
    // @ts-ignore
    [loading, saving, changed, save,];
    (__VLS_ctx.saving ? '保存中...' : '保存设置');
    // @ts-ignore
    [saving,];
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['hk-appearance-menu']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-tool']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-header-tool__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__header']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__eyebrow']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__close']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__hint']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__label']} */ ;
/** @type {__VLS_StyleScopedClasses['is-selected']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option__preview']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option__name']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-option__check']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__tokens']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__label']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-token']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-token']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-theme-token']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};

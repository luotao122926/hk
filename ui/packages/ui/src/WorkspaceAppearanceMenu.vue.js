/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {ref, shallowRef, useTemplateRef, watch} from 'vue';
import {useWorkspaceTheme} from './workspace-theme';
import {useWorkspaceFloatingMenu} from './useWorkspaceFloatingMenu';

const {defineProps,} = {};
const props = defineProps();
const userIdRef = ref(props.userId);
const triggerRef = useTemplateRef('trigger');
const panelRef = useTemplateRef('panel');
const {open, panelStyle, close, toggle} = useWorkspaceFloatingMenu(triggerRef, panelRef, 350);
const {theme, themes, changed, loading, saving, previewTheme, resetPreview, saveTheme} = useWorkspaceTheme(userIdRef);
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
    } catch {
        saveFailed.value = true;
    }
}

watch(open, (visible) => {
    if (!visible) {
        resetPreview();
    }
});
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(open, {});
// @ts-ignore
__VLS_withDotValue(theme, {});
// @ts-ignore
__VLS_withDotValue(loading, {});
// @ts-ignore
__VLS_withDotValue(saveFailed, {});
// @ts-ignore
__VLS_withDotValue(changed, {});
// @ts-ignore
__VLS_withDotValue(saving, {});
void {};
/** @type {__VLS_StyleScopedClasses['hk-header-tool']} */
;
/** @type {__VLS_StyleScopedClasses['hk-header-tool']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__close']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */
;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */
;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */
;
/** @type {__VLS_StyleScopedClasses['hk-theme-option']} */
;
/** @type {__VLS_StyleScopedClasses['hk-theme-option__preview']} */
;
/** @type {__VLS_StyleScopedClasses['hk-theme-token']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__footer']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */
;
/** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "hk-appearance-menu"},
});
/** @type {__VLS_StyleScopedClasses['hk-appearance-menu']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
    ...{onClick: (__VLS_unwrap(toggle, {}))},
    ref: "trigger",
    'aria-expanded': (open.value),
    'aria-haspopup': "dialog",
    ...{class: "hk-header-tool"},
    type: "button",
});
/** @type {__VLS_StyleScopedClasses['hk-header-tool']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    'aria-hidden': "true",
    ...{class: "hk-header-tool__icon"},
});
/** @type {__VLS_StyleScopedClasses['hk-header-tool__icon']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
let __VLS_0;
/** @ts-ignore @type { | typeof __VLS_components.Teleport | typeof __VLS_components.Teleport} */
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_5} = __VLS_nonNull(__VLS_3.slots);
if (open.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ref: "panel",
        ...{style: (__VLS_unwrap(panelStyle, {}))},
        'aria-label': "个性化设置",
        ...{class: "hk-appearance-panel"},
        role: "dialog",
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-appearance-panel__header"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__header']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
        ...{class: "hk-appearance-panel__eyebrow"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__eyebrow']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.h2, __VLS_intrinsics.h2)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (__VLS_unwrap(close, {}))},
        'aria-label': "关闭个性化设置",
        ...{class: "hk-appearance-panel__close"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__close']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
        ...{class: "hk-appearance-panel__hint"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__hint']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-appearance-panel__section"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
        ...{class: "hk-appearance-panel__label"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__label']} */
    ;
    const __VLS_6 = __VLS_tryAsConstant((__VLS_unwrap(themes, {})));
    for (const [item] of __VLS_vFor(__VLS_nonNull(__VLS_6))) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
            ...{
                onClick: // @ts-ignore
                    (...[$event]) => {
                        void $event;
                        if (!(open.value))
                            throw 0;
                        return (chooseTheme(item));
                        // @ts-ignore
                        [toggle, open, open, panelStyle, close, themes,];
                    }
            },
            key: (item.id),
            ...{class: ({'is-selected': item.id === theme.value.id})},
            disabled: (loading.value || saving.value),
            ...{class: "hk-theme-option"},
            type: "button",
        });
        /** @type {__VLS_StyleScopedClasses['is-selected']} */
        ;
        /** @type {__VLS_StyleScopedClasses['hk-theme-option']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            ...{class: "hk-theme-option__preview"},
        });
        /** @type {__VLS_StyleScopedClasses['hk-theme-option__preview']} */
        ;
        __VLS_asFunctionalElement1(__VLS_intrinsics.i)({
            ...{style: ({background: item.menuBackground})},
        });
        __VLS_asFunctionalElement1(__VLS_intrinsics.i)({
            ...{style: ({background: item.pageBackground})},
        });
        __VLS_asFunctionalElement1(__VLS_intrinsics.i)({
            ...{style: ({background: item.buttonBackground})},
        });
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            ...{class: "hk-theme-option__name"},
        });
        /** @type {__VLS_StyleScopedClasses['hk-theme-option__name']} */
        ;
        (item.name);
        if (item.id === theme.value.id) {
            __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
                'aria-hidden': "true",
                ...{class: "hk-theme-option__check"},
            });
            /** @type {__VLS_StyleScopedClasses['hk-theme-option__check']} */
            ;
        }
        // @ts-ignore
        [theme, theme, loading, saving,];
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-appearance-panel__section hk-appearance-panel__tokens"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__section']} */
    ;
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__tokens']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.p, __VLS_intrinsics.p)({
        ...{class: "hk-appearance-panel__label"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__label']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-theme-token"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-theme-token']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.code, __VLS_intrinsics.code)({});
    (theme.value.pageBackground);
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-theme-token"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-theme-token']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.code, __VLS_intrinsics.code)({});
    (theme.value.menuBackground);
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-theme-token"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-theme-token']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    __VLS_asFunctionalElement1(__VLS_intrinsics.code, __VLS_intrinsics.code)({
        ...{style: ({backgroundColor: theme.value.buttonBackground, color: theme.value.buttonText})},
    });
    (theme.value.buttonBackground);
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{class: "hk-appearance-panel__footer"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__footer']} */
    ;
    if (saveFailed.value) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    } else if (loading.value) {
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
    } else {
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
        (changed.value ? '当前修改尚未保存' : '当前设置已保存');
    }
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (save)},
        disabled: (!changed.value || loading.value || saving.value),
        ...{class: "hk-appearance-panel__save"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['hk-appearance-panel__save']} */
    ;
    (saving.value ? '保存中...' : '保存设置');
}
// @ts-ignore
[theme, theme, theme, theme, theme, loading, loading, saving, saving, saveFailed, changed, changed,];
var __VLS_3;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};

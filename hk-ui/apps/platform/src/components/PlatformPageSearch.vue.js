/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch} from 'vue';
import {usePlatformPageSearch} from '../composables/usePlatformPageSearch';

const props = defineProps();
const emit = defineEmits();
const root = useTemplateRef('root');
const panel = useTemplateRef('panel');
const floatingInput = useTemplateRef('floatingInput');
const open = shallowRef(false);
const activeIndex = shallowRef(0);
const panelStyle = shallowRef({});
const {keyword, results} = usePlatformPageSearch(computed(() => props.system), computed(() => props.menus));
const summary = computed(() => keyword.value.trim() ? `找到 ${results.value.length} 个页面` : '输入页面名称进行检索');

async function positionPanel() {
    await nextTick();
    if (!open.value || !root.value) {
        return;
    }
    const rect = root.value.getBoundingClientRect();
    const width = Math.min(props.collapsed ? 340 : rect.width, window.innerWidth - 16);
    panelStyle.value = {
        left: `${Math.max(8, Math.min(props.collapsed ? rect.right + 8 : rect.left, window.innerWidth - width - 8))}px`,
        top: `${Math.min(rect.bottom + 8, window.innerHeight - 180)}px`,
        width: `${width}px`,
        maxHeight: `${Math.max(160, window.innerHeight - rect.bottom - 16)}px`
    };
}

function showPanel(focusFloating = false) {
    open.value = true;
    activeIndex.value = 0;
    void positionPanel();
    if (focusFloating) {
        void nextTick(() => floatingInput.value?.focus());
    }
}

function updateKeyword(event) {
    keyword.value = event.target.value;
    showPanel();
}

function select(item) {
    emit('select', item);
    keyword.value = '';
    open.value = false;
}

function handleKeydown(event) {
    if (event.key === 'Escape') {
        open.value = false;
        return;
    }
    if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
        event.preventDefault();
        if (!results.value.length) {
            return;
        }
        const offset = event.key === 'ArrowDown' ? 1 : -1;
        activeIndex.value = (activeIndex.value + offset + results.value.length) % results.value.length;
        return;
    }
    if (event.key === 'Enter' && results.value[activeIndex.value]) {
        event.preventDefault();
        select(results.value[activeIndex.value]);
    }
}

function closeOutside(event) {
    const target = event.target;
    if (root.value?.contains(target) || panel.value?.contains(target)) {
        return;
    }
    open.value = false;
}

function handleViewportChange() {
    if (open.value) {
        void positionPanel();
    }
}

watch(() => props.collapsed, () => {
    open.value = false;
});
onMounted(() => {
    document.addEventListener('pointerdown', closeOutside);
    window.addEventListener('resize', handleViewportChange);
    window.addEventListener('scroll', handleViewportChange, true);
});
onBeforeUnmount(() => {
    document.removeEventListener('pointerdown', closeOutside);
    window.removeEventListener('resize', handleViewportChange);
    window.removeEventListener('scroll', handleViewportChange, true);
});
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
/** @type {__VLS_StyleScopedClasses['platform-page-search__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__results']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__results']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__results']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__results']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__results']} */
;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ref: "root",
    ...{class: "platform-page-search"},
});
/** @type {typeof __VLS_ctx.root} */
;
// @ts-ignore
[root,];
if (__VLS_ctx.collapsed) {
    // @ts-ignore
    [collapsed,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.collapsed))
                    return;
                __VLS_ctx.showPanel(true);
                // @ts-ignore
                [showPanel,];
            }
        },
        'aria-label': "搜索页面",
        ...{class: "platform-page-search__compact"},
        title: "搜索页面",
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{class: "platform-page-search__icon"},
    });
} else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "platform-page-search__field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{class: "platform-page-search__icon"},
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onFocus: (...[$event]) => {
                if (!!(__VLS_ctx.collapsed))
                    return;
                __VLS_ctx.showPanel();
                // @ts-ignore
                [showPanel,];
            }
        },
        ...{onInput: (__VLS_ctx.updateKeyword)},
        ...{onKeydown: (__VLS_ctx.handleKeydown)},
        value: (__VLS_ctx.keyword),
        'aria-label': "搜索页面",
        autocomplete: "off",
        placeholder: "搜索页面名称...",
        type: "search",
    });
    // @ts-ignore
    [updateKeyword, handleKeydown, keyword,];
    if (__VLS_ctx.keyword) {
        // @ts-ignore
        [keyword,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    if (!!(__VLS_ctx.collapsed))
                        return;
                    if (!(__VLS_ctx.keyword))
                        return;
                    __VLS_ctx.keyword = '';
                    // @ts-ignore
                    [keyword,];
                }
            },
            'aria-label': "清空页面搜索",
            type: "button",
        });
    }
}
const __VLS_0 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */
;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_4} = __VLS_3.slots;
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ref: "panel",
        ...{style: (__VLS_ctx.panelStyle)},
        'aria-label': "页面搜索结果",
        ...{class: "platform-search-panel"},
    });
    /** @type {typeof __VLS_ctx.panel} */
    ;
    // @ts-ignore
    [panelStyle, panel,];
    if (__VLS_ctx.collapsed) {
        // @ts-ignore
        [collapsed,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "platform-search-panel__field"},
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            'aria-hidden': "true",
            ...{class: "platform-page-search__icon"},
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{onInput: (__VLS_ctx.updateKeyword)},
            ...{onKeydown: (__VLS_ctx.handleKeydown)},
            ref: "floatingInput",
            value: (__VLS_ctx.keyword),
            'aria-label': "搜索页面",
            autocomplete: "off",
            placeholder: "搜索页面名称...",
            type: "search",
        });
        /** @type {typeof __VLS_ctx.floatingInput} */
        ;
        // @ts-ignore
        [updateKeyword, handleKeydown, keyword, floatingInput,];
    }
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "platform-search-panel__summary"},
    });
    (__VLS_ctx.summary);
    // @ts-ignore
    [summary,];
    if (__VLS_ctx.results.length) {
        // @ts-ignore
        [results,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "platform-search-panel__results"},
            role: "listbox",
        });
        for (const [item, index] of __VLS_getVForSourceType((__VLS_ctx.results))) {
            // @ts-ignore
            [results,];
            __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
                ...{
                    onClick: (...[$event]) => {
                        if (!(__VLS_ctx.open))
                            return;
                        if (!(__VLS_ctx.results.length))
                            return;
                        __VLS_ctx.select(item);
                        // @ts-ignore
                        [select,];
                    }
                },
                ...{
                    onPointerenter: (...[$event]) => {
                        if (!(__VLS_ctx.open))
                            return;
                        if (!(__VLS_ctx.results.length))
                            return;
                        __VLS_ctx.activeIndex = index;
                        // @ts-ignore
                        [activeIndex,];
                    }
                },
                key: (`${item.menu.menuId}:${item.page.pageId}`),
                'aria-selected': (index === __VLS_ctx.activeIndex),
                ...{class: ({'is-active': index === __VLS_ctx.activeIndex})},
                role: "option",
                type: "button",
            });
            // @ts-ignore
            [activeIndex, activeIndex,];
            __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
            (item.page.name);
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            (item.breadcrumb.join(' / '));
        }
    } else if (__VLS_ctx.keyword.trim()) {
        // @ts-ignore
        [keyword,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{class: "platform-search-panel__empty"},
        });
    }
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['platform-page-search']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__compact']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__field']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-search__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__summary']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__results']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-search-panel__empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

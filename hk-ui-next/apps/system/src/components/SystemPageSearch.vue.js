/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch } from 'vue';
import { useSystemPageSearch } from '../composables/useSystemPageSearch';
const props = defineProps();
const emit = defineEmits();
const root = useTemplateRef('root');
const panel = useTemplateRef('panel');
const floatingInput = useTemplateRef('floatingInput');
const open = shallowRef(false);
const activeIndex = shallowRef(0);
const panelStyle = shallowRef({});
const { keyword, results, clear } = useSystemPageSearch(computed(() => props.system), computed(() => props.menus));
let positionFrame = null;
const resultSummary = computed(() => keyword.value.trim()
    ? `找到 ${results.value.length} 个页面`
    : '输入页面名称进行检索');
function highlightParts(value) {
    const normalizedValue = value.toLocaleLowerCase();
    const normalizedKeyword = keyword.value.trim().toLocaleLowerCase();
    if (!normalizedKeyword) {
        return [{ text: value, highlighted: false }];
    }
    const parts = [];
    let start = 0;
    let matchIndex = normalizedValue.indexOf(normalizedKeyword);
    while (matchIndex >= 0) {
        if (matchIndex > start) {
            parts.push({ text: value.slice(start, matchIndex), highlighted: false });
        }
        const end = matchIndex + normalizedKeyword.length;
        parts.push({ text: value.slice(matchIndex, end), highlighted: true });
        start = end;
        matchIndex = normalizedValue.indexOf(normalizedKeyword, start);
    }
    if (start < value.length) {
        parts.push({ text: value.slice(start), highlighted: false });
    }
    return parts.length ? parts : [{ text: value, highlighted: false }];
}
const displayResults = computed(() => results.value.map(item => ({
    item,
    nameParts: highlightParts(item.page.name),
    pathParts: highlightParts(item.breadcrumb.join(' / '))
})));
function schedulePosition() {
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
    }
    positionFrame = requestAnimationFrame(() => {
        positionFrame = null;
        void adjustPosition();
    });
}
async function adjustPosition() {
    await nextTick();
    if (!open.value || !root.value || !panel.value) {
        return;
    }
    const rect = root.value.getBoundingClientRect();
    const viewportMargin = 8;
    const gap = 8;
    const preferredWidth = props.collapsed ? 340 : rect.width;
    const width = Math.min(preferredWidth, window.innerWidth - viewportMargin * 2);
    const left = props.collapsed
        ? Math.min(rect.right + gap, window.innerWidth - width - viewportMargin)
        : Math.min(Math.max(viewportMargin, rect.left), window.innerWidth - width - viewportMargin);
    const availableBelow = window.innerHeight - rect.bottom - gap - viewportMargin;
    const availableAbove = rect.top - gap - viewportMargin;
    const useAbove = availableBelow < 220 && availableAbove > availableBelow;
    panelStyle.value = {
        left: `${Math.max(viewportMargin, left)}px`,
        width: `${width}px`,
        maxHeight: `${Math.max(160, useAbove ? availableAbove : availableBelow)}px`,
        visibility: 'visible',
        ...(useAbove
            ? { bottom: `${window.innerHeight - rect.top + gap}px` }
            : { top: `${rect.bottom + gap}px` })
    };
}
function showPanel() {
    if (!open.value) {
        panelStyle.value = { left: '0', top: '0', visibility: 'hidden' };
    }
    open.value = true;
    activeIndex.value = 0;
    schedulePosition();
}
function openCollapsedSearch() {
    showPanel();
    void nextTick(() => floatingInput.value?.focus());
}
function closePanel() {
    open.value = false;
}
function clearSearch() {
    clear();
    activeIndex.value = 0;
}
function updateKeyword(event) {
    keyword.value = event.target.value;
    activeIndex.value = 0;
    showPanel();
}
function selectResult(item) {
    emit('select', item);
    closePanel();
    clearSearch();
}
function handleInputKeydown(event) {
    if (event.key === 'Escape') {
        closePanel();
        return;
    }
    if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
        event.preventDefault();
        if (!results.value.length) {
            return;
        }
        const offset = event.key === 'ArrowDown' ? 1 : -1;
        activeIndex.value = (activeIndex.value + offset + results.value.length) % results.value.length;
        void nextTick(() => panel.value?.querySelector('[aria-selected="true"]')?.scrollIntoView({ block: 'nearest' }));
        return;
    }
    if (event.key === 'Enter' && results.value[activeIndex.value]) {
        event.preventDefault();
        selectResult(results.value[activeIndex.value]);
    }
}
function handleOutsidePointer(event) {
    const target = event.target;
    if (!open.value || root.value?.contains(target) || panel.value?.contains(target)) {
        return;
    }
    closePanel();
}
function handleViewportChange() {
    if (open.value) {
        schedulePosition();
    }
}
watch(results, () => {
    if (activeIndex.value >= results.value.length) {
        activeIndex.value = 0;
    }
    if (open.value) {
        schedulePosition();
    }
});
watch(() => props.collapsed, closePanel);
onMounted(() => {
    document.addEventListener('pointerdown', handleOutsidePointer);
    window.addEventListener('resize', handleViewportChange);
    window.addEventListener('scroll', handleViewportChange, true);
});
onBeforeUnmount(() => {
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
    }
    document.removeEventListener('pointerdown', handleOutsidePointer);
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
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__compact']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__compact']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-result']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-result']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-result']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ref: "root",
    ...{ class: ({ 'is-collapsed': __VLS_ctx.collapsed }) },
    ...{ class: "system-page-search" },
});
/** @type {typeof __VLS_ctx.root} */ ;
// @ts-ignore
[collapsed, root,];
if (__VLS_ctx.collapsed) {
    // @ts-ignore
    [collapsed,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{ onClick: (__VLS_ctx.openCollapsedSearch) },
        'aria-label': "搜索页面",
        ...{ class: "system-page-search__compact" },
        title: "搜索页面",
        type: "button",
    });
    // @ts-ignore
    [openCollapsedSearch,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{ class: "system-page-search__icon" },
    });
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: ({ 'is-open': __VLS_ctx.open }) },
        ...{ class: "system-page-search__field" },
    });
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{ class: "system-page-search__icon" },
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{ onFocus: (__VLS_ctx.showPanel) },
        ...{ onInput: (__VLS_ctx.updateKeyword) },
        ...{ onKeydown: (__VLS_ctx.handleInputKeydown) },
        value: (__VLS_ctx.keyword),
        'aria-label': "搜索页面",
        autocomplete: "off",
        placeholder: "搜索页面名称...",
        type: "search",
    });
    // @ts-ignore
    [showPanel, updateKeyword, handleInputKeydown, keyword,];
    if (__VLS_ctx.keyword) {
        // @ts-ignore
        [keyword,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{ onClick: (__VLS_ctx.clearSearch) },
            'aria-label': "清空页面搜索",
            ...{ class: "system-page-search__clear" },
            type: "button",
        });
        // @ts-ignore
        [clearSearch,];
    }
}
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
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ref: "panel",
        ...{ style: (__VLS_ctx.panelStyle) },
        'aria-label': "页面搜索结果",
        ...{ class: "system-page-search-panel" },
    });
    /** @type {typeof __VLS_ctx.panel} */ ;
    // @ts-ignore
    [panelStyle, panel,];
    if (__VLS_ctx.collapsed) {
        // @ts-ignore
        [collapsed,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "system-page-search-panel__field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            'aria-hidden': "true",
            ...{ class: "system-page-search__icon" },
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{ onInput: (__VLS_ctx.updateKeyword) },
            ...{ onKeydown: (__VLS_ctx.handleInputKeydown) },
            ref: "floatingInput",
            value: (__VLS_ctx.keyword),
            'aria-label': "搜索页面",
            autocomplete: "off",
            placeholder: "搜索页面名称...",
            type: "search",
        });
        /** @type {typeof __VLS_ctx.floatingInput} */ ;
        // @ts-ignore
        [updateKeyword, handleInputKeydown, keyword, floatingInput,];
        if (__VLS_ctx.keyword) {
            // @ts-ignore
            [keyword,];
            __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
                ...{ onClick: (__VLS_ctx.clearSearch) },
                'aria-label': "清空页面搜索",
                ...{ class: "system-page-search__clear" },
                type: "button",
            });
            // @ts-ignore
            [clearSearch,];
        }
    }
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-page-search-panel__summary" },
    });
    (__VLS_ctx.resultSummary);
    // @ts-ignore
    [resultSummary,];
    if (__VLS_ctx.displayResults.length) {
        // @ts-ignore
        [displayResults,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "system-page-search-panel__results" },
            role: "listbox",
        });
        for (const [result, index] of __VLS_getVForSourceType((__VLS_ctx.displayResults))) {
            // @ts-ignore
            [displayResults,];
            __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
                ...{ onClick: (...[$event]) => {
                        if (!(__VLS_ctx.open))
                            return;
                        if (!(__VLS_ctx.displayResults.length))
                            return;
                        __VLS_ctx.selectResult(result.item);
                        // @ts-ignore
                        [selectResult,];
                    } },
                ...{ onPointerenter: (...[$event]) => {
                        if (!(__VLS_ctx.open))
                            return;
                        if (!(__VLS_ctx.displayResults.length))
                            return;
                        __VLS_ctx.activeIndex = index;
                        // @ts-ignore
                        [activeIndex,];
                    } },
                key: (`${result.item.menu.menuId}:${result.item.page.pageId}`),
                'aria-selected': (index === __VLS_ctx.activeIndex),
                ...{ class: ({ 'is-active': index === __VLS_ctx.activeIndex }) },
                ...{ class: "system-page-search-result" },
                role: "option",
                type: "button",
            });
            // @ts-ignore
            [activeIndex, activeIndex,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{ class: "system-page-search-result__name" },
            });
            for (const [part, partIndex] of __VLS_getVForSourceType((result.nameParts))) {
                (partIndex);
                if (part.highlighted) {
                    __VLS_asFunctionalElement(__VLS_elements.mark, __VLS_elements.mark)({});
                    (part.text);
                }
                else {
                    (part.text);
                }
            }
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{ class: "system-page-search-result__path" },
            });
            for (const [part, partIndex] of __VLS_getVForSourceType((result.pathParts))) {
                (partIndex);
                if (part.highlighted) {
                    __VLS_asFunctionalElement(__VLS_elements.mark, __VLS_elements.mark)({});
                    (part.text);
                }
                else {
                    (part.text);
                }
            }
        }
    }
    else if (__VLS_ctx.keyword.trim()) {
        // @ts-ignore
        [keyword,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "system-page-search-panel__empty" },
        });
    }
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__compact']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__summary']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__results']} */ ;
/** @type {__VLS_StyleScopedClasses['is-active']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-result']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-result__name']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-result__path']} */ ;
/** @type {__VLS_StyleScopedClasses['system-page-search-panel__empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

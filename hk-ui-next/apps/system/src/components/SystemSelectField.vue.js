import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
const props = withDefaults(defineProps(), {
    modelValue: undefined,
    options: () => [],
    placeholder: '请选择',
    disabled: false,
    multiple: false,
    clearable: true,
    size: 'default',
    optionValue: '',
    optionLabel: '',
    loadingMore: false,
    hasMore: false
});
const emit = defineEmits();
const rootRef = ref(null);
const triggerRef = ref(null);
const panelRef = ref(null);
const open = ref(false);
const panelStyle = ref({});
let positionFrame = null;
const normalizedOptions = computed(() => props.options.map((option) => {
    if (typeof option !== 'object' || option === null) {
        return { value: option, label: String(option ?? ''), disabled: false };
    }
    const rawValue = option;
    const rawLabel = option;
    const value = props.optionValue ? rawValue[props.optionValue] : option.value ?? option.id;
    const label = props.optionLabel ? rawLabel[props.optionLabel] : option.label ?? option.name;
    return {
        value: value ?? '',
        label: String(label ?? ''),
        disabled: Boolean(option.disabled)
    };
}));
function selectedValues() {
    const value = props.modelValue;
    if (value == null || value === '') {
        return [];
    }
    return Array.isArray(value) ? value : [value];
}
function findLabel(value) {
    return normalizedOptions.value.find((option) => option.value === value)?.label || String(value);
}
const displayText = computed(() => {
    const values = selectedValues();
    if (values.length === 0) {
        return '';
    }
    if (props.multiple) {
        return values.map(findLabel).join('、');
    }
    return findLabel(values[0] ?? '');
});
const isSelected = (value) => selectedValues().includes(value);
async function adjustPosition(hideUntilPositioned = false) {
    await nextTick();
    const trigger = triggerRef.value;
    const panel = panelRef.value;
    if (!trigger || !panel) {
        return;
    }
    const rect = trigger.getBoundingClientRect();
    const style = {
        position: 'fixed',
        left: `${rect.left}px`,
        width: `${rect.width}px`,
        zIndex: '300'
    };
    if (hideUntilPositioned) {
        panelStyle.value = {
            ...style,
            top: '0',
            visibility: 'hidden'
        };
        await nextTick();
    }
    const panelHeight = panel.clientHeight || 220;
    const margin = 6;
    if (rect.bottom + panelHeight + margin <= window.innerHeight) {
        style.top = `${rect.bottom + margin}px`;
    }
    else {
        style.bottom = `${window.innerHeight - rect.top + margin}px`;
    }
    panelStyle.value = style;
}
function schedulePosition() {
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
    }
    positionFrame = requestAnimationFrame(() => {
        positionFrame = null;
        if (open.value) {
            void adjustPosition();
        }
    });
}
function toggleOpen() {
    if (props.disabled) {
        return;
    }
    const nextOpen = !open.value;
    if (nextOpen) {
        panelStyle.value = {
            position: 'fixed',
            left: '0',
            top: '0',
            visibility: 'hidden',
            zIndex: '300'
        };
        open.value = true;
        void adjustPosition(true).then(schedulePosition);
    }
    else {
        close();
    }
}
function close() {
    open.value = false;
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
        positionFrame = null;
    }
}
function selectOption(option) {
    if (option.disabled) {
        return;
    }
    if (props.multiple) {
        const current = selectedValues();
        const next = current.includes(option.value)
            ? current.filter((value) => value !== option.value)
            : [...current, option.value];
        emit('update:modelValue', next);
        emit('change', next);
        return;
    }
    emit('update:modelValue', option.value);
    emit('change', option.value);
    open.value = false;
}
function clearValue(event) {
    event.stopPropagation();
    if (props.disabled) {
        return;
    }
    const empty = props.multiple ? [] : null;
    emit('update:modelValue', empty);
    emit('change', empty);
    close();
}
function handleTriggerKeydown(event) {
    if (event.key === 'Escape' && open.value) {
        close();
        triggerRef.value?.focus();
    }
}
function handleDocumentClick(event) {
    const root = rootRef.value;
    const panel = panelRef.value;
    if (root && panel && !root.contains(event.target) && !panel.contains(event.target)) {
        close();
    }
}
function handleViewportChange() {
    if (open.value) {
        schedulePosition();
    }
}
function handlePanelKeydown(event) {
    if (event.key === 'Escape') {
        close();
        triggerRef.value?.focus();
        return;
    }
    if (event.key !== 'ArrowDown' && event.key !== 'ArrowUp') {
        return;
    }
    event.preventDefault();
    const items = Array.from(panelRef.value?.querySelectorAll('[role="option"]') || []);
    if (items.length === 0) {
        return;
    }
    const currentIndex = items.indexOf(document.activeElement);
    const nextIndex = event.key === 'ArrowDown'
        ? (currentIndex + 1) % items.length
        : (currentIndex - 1 + items.length) % items.length;
    items[nextIndex]?.focus();
}
function handlePanelScroll(event) {
    if (!props.hasMore || props.loadingMore) {
        return;
    }
    const panel = event.currentTarget;
    if (panel.scrollHeight - panel.scrollTop - panel.clientHeight <= 24) {
        emit('load-more');
    }
}
watch(normalizedOptions, () => {
    if (open.value) {
        schedulePosition();
    }
});
onMounted(() => {
    document.addEventListener('click', handleDocumentClick);
    window.addEventListener('resize', handleViewportChange);
    window.addEventListener('scroll', handleViewportChange, true);
});
onBeforeUnmount(() => {
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
    }
    document.removeEventListener('click', handleDocumentClick);
    window.removeEventListener('resize', handleViewportChange);
    window.removeEventListener('scroll', handleViewportChange, true);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    modelValue: undefined,
    options: () => [],
    placeholder: '请选择',
    disabled: false,
    multiple: false,
    clearable: true,
    size: 'default',
    optionValue: '',
    optionLabel: '',
    loadingMore: false,
    hasMore: false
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
/** @type {__VLS_StyleScopedClasses['system-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__value']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select']} */ ;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__caret']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select--small']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select--small']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ref: "rootRef",
    ...{ class: ([`system-select--${__VLS_ctx.size}`, { 'is-open': __VLS_ctx.open, 'is-disabled': __VLS_ctx.disabled }]) },
    ...{ class: "system-select" },
});
/** @type {typeof __VLS_ctx.rootRef} */ ;
// @ts-ignore
[size, open, disabled, rootRef,];
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.toggleOpen) },
    ...{ onKeydown: (__VLS_ctx.handleTriggerKeydown) },
    ref: "triggerRef",
    'aria-expanded': (__VLS_ctx.open),
    disabled: (__VLS_ctx.disabled),
    'aria-haspopup': "listbox",
    ...{ class: "system-select__trigger" },
    type: "button",
});
/** @type {typeof __VLS_ctx.triggerRef} */ ;
// @ts-ignore
[open, disabled, toggleOpen, handleTriggerKeydown, triggerRef,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: ({ 'is-placeholder': !__VLS_ctx.displayText }) },
    ...{ class: "system-select__value" },
});
// @ts-ignore
[displayText,];
(__VLS_ctx.displayText || __VLS_ctx.placeholder);
// @ts-ignore
[displayText, placeholder,];
if (__VLS_ctx.clearable && __VLS_ctx.selectedValues().length > 0) {
    // @ts-ignore
    [clearable, selectedValues,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ onClick: (__VLS_ctx.clearValue) },
        'aria-label': "清除",
        ...{ class: "system-select__clear" },
        role: "button",
    });
    // @ts-ignore
    [clearValue,];
}
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "system-select__caret" },
});
__VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
    fill: "none",
    height: "16",
    stroke: "currentColor",
    'stroke-linecap': "round",
    'stroke-linejoin': "round",
    'stroke-width': "2.2",
    viewBox: "0 0 24 24",
    width: "16",
});
__VLS_asFunctionalElement(__VLS_elements.path)({
    d: "m6 9 6 6 6-6",
});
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
        ...{ onKeydown: (__VLS_ctx.handlePanelKeydown) },
        ...{ onScroll: (__VLS_ctx.handlePanelScroll) },
        ref: "panelRef",
        ...{ style: (__VLS_ctx.panelStyle) },
        ...{ class: "system-select__panel" },
        role: "listbox",
    });
    /** @type {typeof __VLS_ctx.panelRef} */ ;
    // @ts-ignore
    [handlePanelKeydown, handlePanelScroll, panelStyle, panelRef,];
    for (const [option] of __VLS_getVForSourceType((__VLS_ctx.normalizedOptions))) {
        // @ts-ignore
        [normalizedOptions,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ onClick: (...[$event]) => {
                    if (!(__VLS_ctx.open))
                        return;
                    __VLS_ctx.selectOption(option);
                    // @ts-ignore
                    [selectOption,];
                } },
            key: (String(option.value)),
            'aria-disabled': (option.disabled || undefined),
            'aria-selected': (__VLS_ctx.isSelected(option.value)),
            ...{ class: ({ 'is-selected': __VLS_ctx.isSelected(option.value), 'is-disabled': option.disabled }) },
            ...{ class: "system-select__option" },
            role: "option",
            tabindex: "0",
        });
        // @ts-ignore
        [isSelected, isSelected,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "system-select__option-label" },
        });
        (option.label);
        if (__VLS_ctx.isSelected(option.value)) {
            // @ts-ignore
            [isSelected,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                'aria-hidden': "true",
                ...{ class: "system-select__check" },
            });
            __VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
                fill: "none",
                height: "16",
                stroke: "currentColor",
                'stroke-linecap': "round",
                'stroke-linejoin': "round",
                'stroke-width': "2.4",
                viewBox: "0 0 24 24",
                width: "16",
            });
            __VLS_asFunctionalElement(__VLS_elements.path)({
                d: "M20 6 9 17l-5-5",
            });
        }
    }
    if (__VLS_ctx.loadingMore) {
        // @ts-ignore
        [loadingMore,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "system-select__loading" },
        });
    }
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['is-disabled']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['is-placeholder']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__value']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__clear']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__caret']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__panel']} */ ;
/** @type {__VLS_StyleScopedClasses['is-selected']} */ ;
/** @type {__VLS_StyleScopedClasses['is-disabled']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__option-label']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__check']} */ ;
/** @type {__VLS_StyleScopedClasses['system-select__loading']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};

import { computed, nextTick, onBeforeUnmount, onMounted, ref, shallowRef } from 'vue';
const props = defineProps();
const emit = defineEmits();
const rootRef = ref(null);
const triggerRef = ref(null);
const panelRef = ref(null);
const open = shallowRef(false);
const panelStyle = ref({});
let positionFrame = null;
const options = computed(() => props.tenants.map((tenant) => ({
    value: tenant.tenantId,
    label: `${tenant.tenantName} (${tenant.tenantCode})`
})));
const selectedOption = computed(() => options.value.find((option) => String(option.value) === String(props.modelValue ?? '')));
const placeholder = computed(() => props.loading ? '租户加载中...' : '暂无可访问租户');
const disabled = computed(() => props.loading || options.value.length === 0);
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
        panelStyle.value = { ...style, top: '0', visibility: 'hidden' };
        await nextTick();
    }
    const margin = 6;
    if (rect.bottom + panel.clientHeight + margin <= window.innerHeight) {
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
function close() {
    open.value = false;
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
        positionFrame = null;
    }
}
function toggleOpen() {
    if (disabled.value) {
        return;
    }
    if (open.value) {
        close();
        return;
    }
    panelStyle.value = { position: 'fixed', left: '0', top: '0', visibility: 'hidden', zIndex: '300' };
    open.value = true;
    void adjustPosition(true).then(schedulePosition);
}
function selectOption(option) {
    if (String(option.value) !== String(props.modelValue ?? '')) {
        emit('change', option.value);
    }
    close();
}
function handleDocumentClick(event) {
    const target = event.target;
    if (!rootRef.value?.contains(target) && !panelRef.value?.contains(target)) {
        close();
    }
}
function handleViewportChange() {
    if (open.value) {
        schedulePosition();
    }
}
function handleKeydown(event) {
    if (event.key !== 'Escape') {
        return;
    }
    close();
    triggerRef.value?.focus();
}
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
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__control']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__value']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__caret']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__control']} */ ;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__caret']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__option']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__caret']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ref: "rootRef",
    ...{ class: "platform-tenant-select" },
});
/** @type {typeof __VLS_ctx.rootRef} */ ;
// @ts-ignore
[rootRef,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "platform-tenant-select__label" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: ({ 'is-open': __VLS_ctx.open, 'is-disabled': __VLS_ctx.disabled }) },
    ...{ class: "platform-tenant-select__control" },
});
// @ts-ignore
[open, disabled,];
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.toggleOpen) },
    ...{ onKeydown: (__VLS_ctx.handleKeydown) },
    ref: "triggerRef",
    'aria-expanded': (__VLS_ctx.open),
    disabled: (__VLS_ctx.disabled),
    'aria-haspopup': "listbox",
    ...{ class: "platform-tenant-select__trigger" },
    type: "button",
});
/** @type {typeof __VLS_ctx.triggerRef} */ ;
// @ts-ignore
[open, disabled, toggleOpen, handleKeydown, triggerRef,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: ({ 'is-placeholder': !__VLS_ctx.selectedOption }) },
    ...{ class: "platform-tenant-select__value" },
});
// @ts-ignore
[selectedOption,];
(__VLS_ctx.selectedOption?.label || __VLS_ctx.placeholder);
// @ts-ignore
[selectedOption, placeholder,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "platform-tenant-select__caret" },
});
__VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
    viewBox: "0 0 24 24",
});
__VLS_asFunctionalElement(__VLS_elements.path)({
    d: "m6 9 6 6 6-6",
});
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "platform-tenant-select__error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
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
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ onKeydown: (__VLS_ctx.handleKeydown) },
        ref: "panelRef",
        ...{ style: (__VLS_ctx.panelStyle) },
        ...{ class: "platform-tenant-select__panel" },
        role: "listbox",
    });
    /** @type {typeof __VLS_ctx.panelRef} */ ;
    // @ts-ignore
    [handleKeydown, panelStyle, panelRef,];
    for (const [option] of __VLS_getVForSourceType((__VLS_ctx.options))) {
        // @ts-ignore
        [options,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{ onClick: (...[$event]) => {
                    if (!(__VLS_ctx.open))
                        return;
                    __VLS_ctx.selectOption(option);
                    // @ts-ignore
                    [selectOption,];
                } },
            key: (String(option.value)),
            'aria-selected': (String(option.value) === String(__VLS_ctx.modelValue ?? '')),
            ...{ class: ({ 'is-selected': String(option.value) === String(__VLS_ctx.modelValue ?? '') }) },
            ...{ class: "platform-tenant-select__option" },
            role: "option",
            type: "button",
        });
        // @ts-ignore
        [modelValue, modelValue,];
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (option.label);
        if (String(option.value) === String(__VLS_ctx.modelValue ?? '')) {
            // @ts-ignore
            [modelValue,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                'aria-hidden': "true",
            });
            ('\u2713');
        }
    }
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__label']} */ ;
/** @type {__VLS_StyleScopedClasses['is-open']} */ ;
/** @type {__VLS_StyleScopedClasses['is-disabled']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__control']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['is-placeholder']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__value']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__caret']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__error']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__panel']} */ ;
/** @type {__VLS_StyleScopedClasses['is-selected']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-tenant-select__option']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

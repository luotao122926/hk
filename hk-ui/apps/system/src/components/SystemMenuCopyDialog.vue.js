import {computed, ref, watch} from 'vue';
import SystemSelectField from './SystemSelectField.vue';

const props = defineProps();
const emit = defineEmits();
const targetSystemId = ref('');
const sourceSystemName = computed(() => props.systems.find((system) => String(system.systemId) === String(props.sourceSystemId))?.systemName || '-');
const targetSystems = computed(() => props.systems.filter((system) => String(system.systemId) !== String(props.sourceSystemId)));
watch(() => props.open, (open) => {
    if (open) {
        targetSystemId.value = '';
    }
});

function handleSubmit() {
    if (targetSystemId.value !== '') {
        emit('submit', targetSystemId.value);
    }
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
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "dialog-mask system-dialog-mask"},
    });
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        'aria-modal': "true",
        ...{class: "dialog-card menu-copy-dialog"},
        role: "dialog",
    });
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{class: "dialog-header"},
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "dialog-eyebrow"},
    });
    __VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            }
        },
        ...{class: "dialog-close"},
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "dialog-grid dialog-grid--single"},
    });
    if (__VLS_ctx.errorMessage) {
        // @ts-ignore
        [errorMessage,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{class: "system-dialog-error"},
        });
        (__VLS_ctx.errorMessage);
        // @ts-ignore
        [errorMessage,];
    }
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.menuName),
        ...{class: "system-input"},
        disabled: true,
        type: "text",
    });
    // @ts-ignore
    [menuName,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        value: (__VLS_ctx.sourceSystemName),
        ...{class: "system-input"},
        disabled: true,
        type: "text",
    });
    // @ts-ignore
    [sourceSystemName,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.targetSystemId),
        clearable: (true),
        options: (__VLS_ctx.targetSystems),
        optionLabel: "systemName",
        optionValue: "systemId",
        placeholder: "请选择目标系统",
    }));
    const __VLS_1 = __VLS_0({
        modelValue: (__VLS_ctx.targetSystemId),
        clearable: (true),
        options: (__VLS_ctx.targetSystems),
        optionLabel: "systemName",
        optionValue: "systemId",
        placeholder: "请选择目标系统",
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    // @ts-ignore
    [targetSystemId, targetSystems,];
    if (__VLS_ctx.targetSystems.length === 0) {
        // @ts-ignore
        [targetSystems,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{class: "menu-copy-dialog__empty"},
        });
    }
    __VLS_asFunctionalElement(__VLS_elements.footer, __VLS_elements.footer)({
        ...{class: "dialog-footer"},
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            }
        },
        ...{class: "dialog-btn dialog-btn--ghost"},
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{onClick: (__VLS_ctx.handleSubmit)},
        disabled: (__VLS_ctx.loading || __VLS_ctx.targetSystemId === ''),
        ...{class: "dialog-btn"},
        type: "button",
    });
    // @ts-ignore
    [targetSystemId, handleSubmit, loading,];
    (__VLS_ctx.loading ? '复制中...' : '确定复制');
    // @ts-ignore
    [loading,];
}
/** @type {__VLS_StyleScopedClasses['dialog-mask']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-mask']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-card']} */
;
/** @type {__VLS_StyleScopedClasses['menu-copy-dialog']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-header']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-eyebrow']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-close']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-grid--single']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-input']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-input']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['menu-copy-dialog__empty']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-footer']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-btn']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-btn--ghost']} */
;
/** @type {__VLS_StyleScopedClasses['dialog-btn']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

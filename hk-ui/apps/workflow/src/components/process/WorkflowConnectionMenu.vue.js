/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, onMounted, onUnmounted} from 'vue';

const props = defineProps();
const emit = defineEmits();
const choices = [
    {type: 'APPROVAL', label: '审批人', icon: '✓'}, {type: 'CC', label: '抄送人', icon: '↗'},
    {type: 'APPROVAL', label: '办理人', icon: '✎'}, {type: 'COUNTERSIGN', label: '会签', icon: '☷'},
    {type: 'CONDITION', label: '条件分支', icon: '⑂'}, {type: 'PARALLEL', label: '并行分支', icon: '⋔'}
];
const style = computed(() => ({
    left: `${Math.max(8, Math.min(props.x, window.innerWidth - 328))}px`,
    top: `${Math.max(8, Math.min(props.y, window.innerHeight - 168))}px`
}));

function outside(event) {
    if (!event.target.closest('.workflow-connection-menu')) {
        emit('close');
    }
}

function key(event) {
    if (event.key === 'Escape') {
        emit('close');
    }
}

onMounted(() => {
    document.addEventListener('pointerdown', outside);
    document.addEventListener('keydown', key);
});
onUnmounted(() => {
    document.removeEventListener('pointerdown', outside);
    document.removeEventListener('keydown', key);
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
/** @type {__VLS_StyleScopedClasses['workflow-connection-menu__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-menu__item']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-menu__item']} */
;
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-connection-menu"},
    'data-button-access-managed': true,
    ...{style: (__VLS_ctx.style)},
    role: "menu",
    'aria-label': "添加流程节点",
});
// @ts-ignore
[style,];
for (const [choice] of __VLS_getVForSourceType((__VLS_ctx.choices))) {
    // @ts-ignore
    [choices,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.emit('select', {type: choice.type, label: choice.label});
                // @ts-ignore
                [emit,];
            }
        },
        key: (choice.label),
        ...{class: "workflow-connection-menu__item"},
        role: "menuitem",
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
    });
    (choice.icon);
    (choice.label);
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['workflow-connection-menu']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-connection-menu__item']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

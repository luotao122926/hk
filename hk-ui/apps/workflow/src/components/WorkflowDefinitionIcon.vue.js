/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, shallowRef, watch} from 'vue';
import {workflowIconImage} from '../utils/workflow-start-catalog';

const props = defineProps();
const failed = shallowRef(false);
watch(() => props.value, () => {
    failed.value = false;
});
const icon = computed(() => props.value?.trim() || 'document');
const image = computed(() => workflowIconImage(icon.value));
const paths = {
    document: 'M6 3h8l4 4v14H6z M14 3v5h4 M9 12h6 M9 16h6',
    calendar: 'M4 5h16v16H4z M4 9h16 M8 3v4 M16 3v4 M8 13h2 M14 13h2 M8 17h2',
    briefcase: 'M3 7h18v14H3z M8 7V3h8v4 M3 12h18 M10 12v3h4v-3',
    users: 'M16 21v-3a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v3 M9 10a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M17 3a4 4 0 0 1 0 8 M22 21v-3a4 4 0 0 0-4-4',
    cart: 'M2 3h3l3 13h11l3-9H6 M9 21h.01 M18 21h.01',
    coin: 'M21 12a9 9 0 1 0-18 0 9 9 0 0 0 18 0 M8 8l4 4 4-4 M8 12h8 M8 16h8 M12 12v7',
    tools: 'M14 6a5 5 0 0 0-6 6L3 17a3 3 0 0 0 4 4l5-5a5 5 0 0 0 6-6l-4 3-3-3z',
    plane: 'M22 2l-7 20-4-9-9-4z M11 13L22 2',
    chart: 'M4 3v18h17 M8 17v-5 M13 17V8 M18 17V5'
};
const text = computed(() => [...icon.value].slice(0, 2).join(''));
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
/** @type {__VLS_StyleScopedClasses['workflow-definition-icon']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-definition-icon']} */
;
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{class: "workflow-definition-icon"},
    'aria-hidden': "true",
});
if (__VLS_ctx.image && !__VLS_ctx.failed) {
    // @ts-ignore
    [image, failed,];
    __VLS_asFunctionalElement(__VLS_elements.img)({
        ...{
            onError: (...[$event]) => {
                if (!(__VLS_ctx.image && !__VLS_ctx.failed))
                    return;
                __VLS_ctx.failed = true;
                // @ts-ignore
                [failed,];
            }
        },
        src: (__VLS_ctx.image),
        alt: "",
    });
    // @ts-ignore
    [image,];
} else if (__VLS_ctx.paths[__VLS_ctx.icon] || __VLS_ctx.failed) {
    // @ts-ignore
    [failed, paths, icon,];
    __VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
        viewBox: "0 0 24 24",
        fill: "none",
        stroke: "currentColor",
        'stroke-width': "1.8",
        'stroke-linecap': "round",
        'stroke-linejoin': "round",
    });
    __VLS_asFunctionalElement(__VLS_elements.path)({
        d: (__VLS_ctx.paths[__VLS_ctx.icon] || __VLS_ctx.paths.document),
    });
    // @ts-ignore
    [paths, paths, icon,];
} else {
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (__VLS_ctx.text);
    // @ts-ignore
    [text,];
}
/** @type {__VLS_StyleScopedClasses['workflow-definition-icon']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};

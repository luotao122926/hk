/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
const props = withDefaults(defineProps(), {
    fallback: '\u2022'
});
const iconMap = {
    system: '\u2699', hk: 'HK', user: '\u263A', users: '\u263A', role: '\u26E8',
    menu: '\u2630', page: '\u25A4', config: '\u2699', dict: '\u2637', notice: '\u2709',
    log: '\u25CE', platform: '\u25C6', business: '\u25C7', demand: '\u25C7',
    integration: '\u21C4', job: '\u231A'
};
const displayIcon = computed(() => {
    const key = String(props.value || '').trim().toLowerCase();
    if (!key || key === '#' || key === '-') {
        return props.fallback;
    }
    return iconMap[key] || key.slice(0, 2).toUpperCase();
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    fallback: '\u2022'
};
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "platform-icon" },
});
(__VLS_ctx.displayIcon);
// @ts-ignore
[displayIcon,];
/** @type {__VLS_StyleScopedClasses['platform-icon']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
const props = withDefaults(defineProps(), {
    fallback: '\u2022'
});
const iconMap = {
    system: '\u2699',
    hk: 'HK',
    user: '\u263A',
    users: '\u263A',
    role: '\u26E8',
    roles: '\u26E8',
    dept: '\u25B3',
    depts: '\u25B3',
    post: '\u25A3',
    posts: '\u25A3',
    menu: '\u2630',
    menus: '\u2630',
    page: '\u25A4',
    pages: '\u25A4',
    button: '\u25CF',
    btn: '\u25CF',
    column: '\u25A5',
    columns: '\u25A5',
    config: '\u2699',
    configs: '\u2699',
    dict: '\u2637',
    dicts: '\u2637',
    notice: '\u2709',
    notices: '\u2709',
    log: '\u25CE',
    logs: '\u25CE',
    operlog: '\u25CE',
    logininfor: '\u21AA',
    platform: '\u25C6',
    business: '\u25C7'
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
    ...{ class: "system-icon" },
});
(__VLS_ctx.displayIcon);
// @ts-ignore
[displayIcon,];
/** @type {__VLS_StyleScopedClasses['system-icon']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
export default {};

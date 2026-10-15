/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { HistoryTabs } from '@hk/ui';
import { useRoute, useRouter } from 'vue-router';
import { computed, onMounted, watch } from 'vue';
import { getSystemHistoryTabId, useSystemHistoryTabs } from '../composables/useSystemHistoryTabs';
const emit = defineEmits();
const route = useRoute();
const router = useRouter();
const history = useSystemHistoryTabs();
const activeId = computed(() => getSystemHistoryTabId(route));
function isBrowserReload() {
    const entry = performance.getEntriesByType('navigation')[0];
    return entry?.type === 'reload';
}
onMounted(() => {
    if (isBrowserReload() && route.path !== '/') {
        history.clearTabs();
        void router.replace('/');
        return;
    }
    history.rememberRoute(route);
});
watch(() => route.fullPath, () => history.rememberRoute(route));
function toTab(tab) {
    return { id: tab.id, title: tab.title, path: tab.fullPath };
}
async function select(tab) {
    if (tab.path && tab.path !== route.fullPath) {
        await router.push(tab.path);
    }
}
async function close(tab) {
    const current = [...history.tabs.value];
    const index = current.findIndex(item => item.id === tab.id);
    const active = activeId.value === tab.id;
    history.removeTab(tab.id);
    if (active) {
        const replacement = current[index + 1] || current[index - 1];
        await router.push(replacement?.fullPath || '/');
    }
    emit('invalidate', [tab.id]);
}
async function action(name, tab) {
    if (name === 'refresh' && tab) {
        emit('invalidate', [tab.id]);
        return;
    }
    if (name === 'close-current' && tab) {
        await close(tab);
        return;
    }
    if (name === 'close-others' && tab) {
        const removed = history.tabs.value.filter(item => item.id !== tab.id).map(item => item.id);
        history.retainTab(tab.id);
        if (removed.length) {
            emit('invalidate', removed);
        }
        return;
    }
    const removed = history.tabs.value.map(item => item.id);
    history.clearTabs();
    await router.push('/');
    if (removed.length) {
        emit('invalidate', removed);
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
const __VLS_0 = {}.HistoryTabs;
/** @type {[typeof __VLS_components.HistoryTabs, ]} */ ;
// @ts-ignore
HistoryTabs;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    ...{ 'onAction': {} },
    ...{ 'onClose': {} },
    ...{ 'onHome': {} },
    ...{ 'onSelect': {} },
    activeId: (__VLS_ctx.activeId),
    tabs: (__VLS_ctx.history.tabs.value.map(__VLS_ctx.toTab)),
}));
const __VLS_2 = __VLS_1({
    ...{ 'onAction': {} },
    ...{ 'onClose': {} },
    ...{ 'onHome': {} },
    ...{ 'onSelect': {} },
    activeId: (__VLS_ctx.activeId),
    tabs: (__VLS_ctx.history.tabs.value.map(__VLS_ctx.toTab)),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_4;
let __VLS_5;
const __VLS_6 = ({ action: {} },
    { onAction: (__VLS_ctx.action) });
const __VLS_7 = ({ close: {} },
    { onClose: (__VLS_ctx.close) });
const __VLS_8 = ({ home: {} },
    { onHome: (...[$event]) => {
            __VLS_ctx.router.push('/');
            // @ts-ignore
            [activeId, history, toTab, action, close, router,];
        } });
const __VLS_9 = ({ select: {} },
    { onSelect: (__VLS_ctx.select) });
var __VLS_10 = {};
// @ts-ignore
[select,];
var __VLS_3;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
});
export default {};

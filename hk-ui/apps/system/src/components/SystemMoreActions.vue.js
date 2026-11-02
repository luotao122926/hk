/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {
    computed,
    Fragment,
    inject,
    isVNode,
    nextTick,
    onMounted,
    onUnmounted,
    shallowRef,
    useSlots,
    useTemplateRef
} from 'vue';
import {
    isSystemButtonAllowed,
    isSystemButtonDeclarationAllowed,
    SYSTEM_BUTTON_ACCESS_KEY
} from '../directives/systemButtonAccess';

const __VLS_props = withDefaults(defineProps(), {
    label: '更多操作'
});
const __VLS_slots = defineSlots();
const open = shallowRef(false);
const menuStyle = shallowRef({});
const triggerRef = useTemplateRef('trigger');
const menuRef = useTemplateRef('menu');
const access = inject(SYSTEM_BUTTON_ACCESS_KEY, undefined);
const slots = useSlots();

function slotDeclarations(nodes) {
    return nodes.flatMap((node) => {
        const props = node.props || {};
        const declaration = props['data-button-id'] || props['data-button-name'] || props['data-button-access-ignore'] === 'true'
            ? [{
                id: props['data-button-id'],
                names: props['data-button-name'],
                ignored: props['data-button-access-ignore'] === 'true'
            }]
            : [];
        if (node.type === Fragment && Array.isArray(node.children)) {
            return [...declaration, ...slotDeclarations(node.children.filter(isVNode))];
        }
        return declaration;
    });
}

const hasVisibleItems = computed(() => {
    const state = access?.value;
    if (!state) {
        return true;
    }
    const declarations = slotDeclarations((slots.default?.() || []).filter(isVNode));
    return declarations.some(item => isSystemButtonDeclarationAllowed(item.id, item.names, item.ignored, state));
});

async function updatePosition() {
    if (!open.value || !triggerRef.value) {
        return;
    }
    const triggerRect = triggerRef.value.getBoundingClientRect();
    menuStyle.value = {
        top: `${triggerRect.bottom + 6}px`,
        right: `${Math.max(8, window.innerWidth - triggerRect.right)}px`
    };
    await nextTick();
    const menuRect = menuRef.value?.getBoundingClientRect();
    if (menuRect && menuRect.bottom > window.innerHeight - 8) {
        menuStyle.value = {
            bottom: `${Math.max(8, window.innerHeight - triggerRect.top + 6)}px`,
            right: `${Math.max(8, window.innerWidth - triggerRect.right)}px`
        };
    }
}

async function filterMenu() {
    await nextTick();
    if (!menuRef.value || !access?.value) {
        return;
    }
    const items = [...menuRef.value.querySelectorAll('button, a[href], [role="button"]')];
    items.forEach(item => {
        item.style.display = isSystemButtonAllowed(item, access.value) ? '' : 'none';
    });
}

async function toggleMenu() {
    open.value = !open.value;
    if (open.value) {
        await filterMenu();
        await updatePosition();
    }
}

function closeMenu() {
    open.value = false;
}

function handleDocumentPointerDown(event) {
    const target = event.target;
    if (triggerRef.value?.contains(target) || menuRef.value?.contains(target)) {
        return;
    }
    closeMenu();
}

function handleDocumentKeydown(event) {
    if (event.key !== 'Escape' || !open.value) {
        return;
    }
    closeMenu();
    triggerRef.value?.focus();
}

function handleMenuClick(event) {
    const target = event.target.closest('button, a');
    if (!target || target.matches(':disabled, [aria-disabled="true"]')) {
        return;
    }
    closeMenu();
}

onMounted(() => {
    document.addEventListener('pointerdown', handleDocumentPointerDown);
    document.addEventListener('keydown', handleDocumentKeydown);
    window.addEventListener('resize', updatePosition);
    window.addEventListener('scroll', updatePosition, true);
});
onUnmounted(() => {
    document.removeEventListener('pointerdown', handleDocumentPointerDown);
    document.removeEventListener('keydown', handleDocumentKeydown);
    window.removeEventListener('resize', updatePosition);
    window.removeEventListener('scroll', updatePosition, true);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    label: '更多操作'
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
/** @type {__VLS_StyleScopedClasses['system-more-actions__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__trigger']} */
;
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{class: "system-more-actions"},
});
if (__VLS_ctx.hasVisibleItems) {
    // @ts-ignore
    [hasVisibleItems,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{onClick: (__VLS_ctx.toggleMenu)},
        ref: "trigger",
        'aria-expanded': (__VLS_ctx.open),
        'aria-label': (__VLS_ctx.label),
        title: (__VLS_ctx.label),
        'aria-haspopup': "menu",
        ...{class: "system-more-actions__trigger"},
        type: "button",
    });
    /** @type {typeof __VLS_ctx.trigger} */
    ;
    // @ts-ignore
    [toggleMenu, open, label, label, trigger,];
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
if (__VLS_ctx.open && __VLS_ctx.hasVisibleItems) {
    // @ts-ignore
    [hasVisibleItems, open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{onClick: (__VLS_ctx.handleMenuClick)},
        ref: "menu",
        'aria-label': (__VLS_ctx.label),
        ...{style: (__VLS_ctx.menuStyle)},
        ...{class: "system-more-actions__menu"},
        role: "menu",
    });
    /** @type {typeof __VLS_ctx.menu} */
    ;
    // @ts-ignore
    [label, handleMenuClick, menuStyle, menu,];
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-more-actions']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
;
const __VLS_base = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};

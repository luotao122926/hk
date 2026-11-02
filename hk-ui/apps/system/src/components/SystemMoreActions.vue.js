/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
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

const {defineProps, defineSlots, withDefaults,} = {};
const __VLS_props = withDefaults(defineProps(), {
    label: '更多操作'
});
const __VLS_slots = defineSlots();
void __VLS_slots;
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
const __VLS_defaults = {
    label: '更多操作'
};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(hasVisibleItems, {});
// @ts-ignore
__VLS_withDotValue(open, {});
void {};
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
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    ...{class: "system-more-actions"},
});
/** @type {__VLS_StyleScopedClasses['system-more-actions']} */
;
if (hasVisibleItems.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{onClick: (toggleMenu)},
        ref: "trigger",
        'aria-expanded': (open.value),
        'aria-label': (__VLS_ctx.label),
        title: (__VLS_ctx.label),
        'aria-haspopup': "menu",
        ...{class: "system-more-actions__trigger"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['system-more-actions__trigger']} */
    ;
}
let __VLS_0;
/** @ts-ignore @type { | typeof __VLS_components.Teleport | typeof __VLS_components.Teleport} */
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_5} = __VLS_nonNull(__VLS_3.slots);
if (open.value && hasVisibleItems.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{onClick: (handleMenuClick)},
        ref: "menu",
        'aria-label': (__VLS_ctx.label),
        ...{style: (__VLS_unwrap(menuStyle, {}))},
        ...{class: "system-more-actions__menu"},
        role: "menu",
    });
    /** @type {__VLS_StyleScopedClasses['system-more-actions__menu']} */
    ;
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
}
// @ts-ignore
[hasVisibleItems, hasVisibleItems, open, open, label, label, label, menuStyle,];
var __VLS_3;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};

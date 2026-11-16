import SidebarCollapse from './SidebarCollapse.vue';

const {defineProps,} = {};
const __VLS_props = defineProps();
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
void {};
/** @type {__VLS_StyleScopedClasses['sidebar-menu']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-menu']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-menu']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse__content']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-menu']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.section, __VLS_intrinsics.section)({
    ...{style: ({'--sidebar-menu-depth': __VLS_ctx.entry.depth})},
    ...{class: "sidebar-menu"},
});
/** @type {__VLS_StyleScopedClasses['sidebar-menu']} */
;
var __VLS_0 = {
    entry: (__VLS_ctx.entry),
};
const __VLS_2 = SidebarCollapse || SidebarCollapse;
// @ts-ignore
const __VLS_3 = __VLS_asFunctionalComponent1(__VLS_2, new __VLS_2({
    // @ts-ignore
    open: (!__VLS_ctx.collapsed && !__VLS_ctx.isMenuCollapsed(__VLS_ctx.entry.menu)),
}));
const __VLS_4 = __VLS_3({
    open: (!__VLS_ctx.collapsed && !__VLS_ctx.isMenuCollapsed(__VLS_ctx.entry.menu)),
}, ...__VLS_functionalComponentArgsRest(__VLS_3));
const {default: __VLS_7} = __VLS_nonNull(__VLS_5.slots);
var __VLS_8 = {
    entry: (__VLS_ctx.entry),
};
const __VLS_10 = __VLS_tryAsConstant((__VLS_ctx.entry.children));
for (const [child] of __VLS_vFor(__VLS_nonNull(__VLS_10))) {
    let __VLS_11;
    /** @ts-ignore @type { | typeof __VLS_components.SidebarMenuTree | typeof __VLS_components.SidebarMenuTree} */
    SidebarMenuTree;
    // @ts-ignore
    const __VLS_12 = __VLS_asFunctionalComponent1(__VLS_11, new __VLS_11({
        // @ts-ignore
        key: (child.menu.menuId),
        collapsed: (__VLS_ctx.collapsed),
        entry: (child),
        isMenuCollapsed: (__VLS_ctx.isMenuCollapsed),
    }));
    const __VLS_13 = __VLS_12({
        key: (child.menu.menuId),
        collapsed: (__VLS_ctx.collapsed),
        entry: (child),
        isMenuCollapsed: (__VLS_ctx.isMenuCollapsed),
    }, ...__VLS_functionalComponentArgsRest(__VLS_12));
    const {default: __VLS_16} = __VLS_nonNull(__VLS_14.slots);
    {
        const {trigger: __VLS_17} = __VLS_nonNull(__VLS_14.slots);
        const [scope] = __VLS_vSlot(__VLS_nonNull(__VLS_17));
        var __VLS_18 = {
            ...(scope),
        };
        // @ts-ignore
        [entry, entry, entry, entry, entry, collapsed, collapsed, isMenuCollapsed, isMenuCollapsed,];
    }
    {
        const {pages: __VLS_20} = __VLS_nonNull(__VLS_14.slots);
        const [scope] = __VLS_vSlot(__VLS_nonNull(__VLS_20));
        var __VLS_21 = {
            ...(scope),
        };
        // @ts-ignore
        [];
    }
    // @ts-ignore
    [];
    var __VLS_14;
    // @ts-ignore
    [];
}
// @ts-ignore
[];
var __VLS_5;
var __VLS_1 = __VLS_0, __VLS_9 = __VLS_8, __VLS_19 = __VLS_18, __VLS_22 = __VLS_21;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeProps: {},
});
const __VLS_export = {};
export default {};

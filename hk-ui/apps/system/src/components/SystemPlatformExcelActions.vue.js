/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemExcelActions from './SystemExcelActions.vue';

const props = withDefaults(defineProps(), {
    hasRows: false,
    updateSupport: false,
    ignorePermission: false,
    embedded: false
});
const emit = defineEmits();
const __VLS_slots = defineSlots();

/**
 * 系统平台的页面层特殊规则：系统管理菜单下仅用户管理保留导入导出。
 * 标准组件本身不感知平台，业务平台复用页面时仍完整显示。
 */
function isVisibleInSystemPlatform() {
    const configuredOrigin = import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system';
    const systemPath = (() => {
        try {
            return new URL(configuredOrigin, window.location.origin).pathname.replace(/\/+$/, '') || '/';
        } catch {
            return String(configuredOrigin).split('?')[0].replace(/\/+$/, '') || '/';
        }
    })();
    const currentPath = window.location.pathname.replace(/\/+$/, '') || '/';
    const isSystemPlatform = currentPath === systemPath || currentPath.startsWith(`${systemPath}/`);
    return !isSystemPlatform || props.businessType === 'user';
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    hasRows: false,
    updateSupport: false,
    ignorePermission: false,
    embedded: false
};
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
if (__VLS_ctx.isVisibleInSystemPlatform()) {
    // @ts-ignore
    [isVisibleInSystemPlatform,];
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        businessType: (__VLS_ctx.businessType),
        embedded: (__VLS_ctx.embedded),
        filename: (__VLS_ctx.filename),
        hasRows: (__VLS_ctx.hasRows),
        ignorePermission: (__VLS_ctx.ignorePermission),
        query: (__VLS_ctx.query),
        serviceName: (__VLS_ctx.serviceName),
        updateSupport: (__VLS_ctx.updateSupport),
    }));
    const __VLS_1 = __VLS_0({
        ...{'onImported': {}},
        businessType: (__VLS_ctx.businessType),
        embedded: (__VLS_ctx.embedded),
        filename: (__VLS_ctx.filename),
        hasRows: (__VLS_ctx.hasRows),
        ignorePermission: (__VLS_ctx.ignorePermission),
        query: (__VLS_ctx.query),
        serviceName: (__VLS_ctx.serviceName),
        updateSupport: (__VLS_ctx.updateSupport),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({imported: {}},
        {
            onImported: (...[$event]) => {
                if (!(__VLS_ctx.isVisibleInSystemPlatform()))
                    return;
                __VLS_ctx.emit('imported');
                // @ts-ignore
                [businessType, embedded, filename, hasRows, ignorePermission, query, serviceName, updateSupport, emit,];
            }
        });
    var __VLS_6 = {};
    const {default: __VLS_7} = __VLS_2.slots;
    __VLS_asFunctionalSlot(__VLS_slots['default'])({});
    var __VLS_2;
}
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};

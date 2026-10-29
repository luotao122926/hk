/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {computed, reactive, ref, shallowRef, watch} from 'vue';
import {createEmptyItemWarehouse, getCommonApiOptions, getWarehouse} from '@hk/core';
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';

const {defineProps, defineEmits,} = {};
const props = defineProps();
const emit = defineEmits();
const model = reactive(createEmptyItemWarehouse());
const items = ref([]);
const warehouses = ref([]);
const itemPage = shallowRef(0);
const warehousePage = shallowRef(0);
const itemHasMore = shallowRef(true);
const warehouseHasMore = shallowRef(true);
const itemLoading = shallowRef(false);
const warehouseLoading = shallowRef(false);
const optionError = shallowRef('');
const itemOptions = computed(() => model.itemCode && !items.value.some(option => option.value === model.itemCode)
    ? [{value: model.itemCode, label: model.itemName || model.itemCode}, ...items.value] : items.value);
const warehouseOptions = computed(() => model.warehouseId && !warehouses.value.some(option => option.value === model.warehouseId)
    ? [{value: model.warehouseId, label: model.warehouseName || '当前仓库'}, ...warehouses.value] : warehouses.value);
watch(() => props.modelValue, value => Object.assign(model, createEmptyItemWarehouse(), {
    id: undefined, itemId: undefined, itemName: '', warehouseId: undefined, warehouseName: '',
    orgId: undefined, orgCode: '', orgName: ''
}, value), {immediate: true, deep: true});

async function loadOptions(kind) {
    const busy = kind === 'item' ? itemLoading : warehouseLoading;
    const page = kind === 'item' ? itemPage : warehousePage;
    const hasMore = kind === 'item' ? itemHasMore : warehouseHasMore;
    if (busy.value || !hasMore.value) {
        return;
    }
    busy.value = true;
    try {
        const result = await getCommonApiOptions(`/basic-data/itemWarehouse/${kind}Options`, page.value + 1, {}, false);
        const options = kind === 'item' ? items : warehouses;
        options.value.push(...result.rows);
        page.value = result.pageNum;
        hasMore.value = result.hasMore;
    } catch (error) {
        optionError.value = error instanceof Error ? error.message : '加载选项失败';
    } finally {
        busy.value = false;
    }
}

watch(() => props.open, async (open) => {
    if (open) {
        optionError.value = '';
        await Promise.all([
            itemPage.value === 0 ? loadOptions('item') : Promise.resolve(),
            warehousePage.value === 0 ? loadOptions('warehouse') : Promise.resolve()
        ]);
    }
}, {immediate: true});

async function selectWarehouse(value) {
    model.warehouseId = value == null || Array.isArray(value) ? undefined : Number(value);
    model.warehouseCode = '';
    model.warehouseName = '';
    model.orgId = undefined;
    model.orgCode = '';
    model.orgName = '';
    const selected = model.warehouseId;
    if (!selected) {
        return;
    }
    warehouseLoading.value = true;
    try {
        const result = await getWarehouse(selected);
        if (model.warehouseId !== selected) {
            return;
        }
        if (!result.data) {
            throw new Error('所选仓库不存在');
        }
        Object.assign(model, {
            warehouseCode: result.data.warehouseCode, warehouseName: result.data.warehouseName,
            orgId: result.data.orgId, orgCode: result.data.orgCode, orgName: result.data.orgName
        });
    } catch (error) {
        optionError.value = error instanceof Error ? error.message : '加载仓库信息失败';
    } finally {
        warehouseLoading.value = false;
    }
}

const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(model, {});
const __VLS_0 = BasicDataFormDialog || BasicDataFormDialog;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{'onClose': {}}, ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    loading: (__VLS_ctx.loading || __VLS_unwrap(warehouseLoading, {})),
    errorMessage: (__VLS_ctx.errorMessage || __VLS_unwrap(optionError, {})),
    eyebrow: "物料仓库关系",
}));
const __VLS_2 = __VLS_1({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    loading: (__VLS_ctx.loading || __VLS_unwrap(warehouseLoading, {})),
    errorMessage: (__VLS_ctx.errorMessage || __VLS_unwrap(optionError, {})),
    eyebrow: "物料仓库关系",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.close} */
    onClose: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('close'));
            // @ts-ignore
            [open, title, loading, warehouseLoading, errorMessage, optionError, emit,];
        },
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.submit} */
    onSubmit: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (__VLS_unwrap(emit, {})('submit', {...model.value}));
            // @ts-ignore
            [emit, model,];
        },
};
void __VLS_7;
const {default: __VLS_8} = __VLS_nonNull(__VLS_3.slots);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-dialog-grid"},
});
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "itemCode",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_9 = SystemPagedSelectField;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    ...{'onLoadMore': {}},
    modelValue: (model.value.itemCode),
    options: (__VLS_unwrap(itemOptions, {})),
    hasMore: (__VLS_unwrap(itemHasMore, {})),
    loadingMore: (__VLS_unwrap(itemLoading, {})),
    placeholder: "请选择物料",
}));
const __VLS_11 = __VLS_10({
    ...{'onLoadMore': {}},
    modelValue: (model.value.itemCode),
    options: (__VLS_unwrap(itemOptions, {})),
    hasMore: (__VLS_unwrap(itemHasMore, {})),
    loadingMore: (__VLS_unwrap(itemLoading, {})),
    placeholder: "请选择物料",
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
let __VLS_14;
const __VLS_15 = {
    /** @type {typeof __VLS_14.loadMore} */
    onLoadMore: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (loadOptions('item'));
            // @ts-ignore
            [model, itemOptions, itemHasMore, itemLoading,];
        },
};
void __VLS_15;
var __VLS_12;
var __VLS_13;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "warehouseCode",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_16 = SystemPagedSelectField;
// @ts-ignore
const __VLS_17 = __VLS_asFunctionalComponent1(__VLS_16, new __VLS_16({
    // @ts-ignore
    ...{'onUpdate:modelValue': {}}, ...{'onLoadMore': {}},
    modelValue: (model.value.warehouseId),
    options: (__VLS_unwrap(warehouseOptions, {})),
    hasMore: (__VLS_unwrap(warehouseHasMore, {})),
    loadingMore: (__VLS_unwrap(warehouseLoading, {})),
    placeholder: "请选择仓库",
}));
const __VLS_18 = __VLS_17({
    ...{'onUpdate:modelValue': {}},
    ...{'onLoadMore': {}},
    modelValue: (model.value.warehouseId),
    options: (__VLS_unwrap(warehouseOptions, {})),
    hasMore: (__VLS_unwrap(warehouseHasMore, {})),
    loadingMore: (__VLS_unwrap(warehouseLoading, {})),
    placeholder: "请选择仓库",
}, ...__VLS_functionalComponentArgsRest(__VLS_17));
let __VLS_21;
const __VLS_22 = {
    /** @type {typeof __VLS_21.'update:modelValue'} */
    'onUpdate:modelValue': (selectWarehouse),
};
void __VLS_22;
const __VLS_23 = {
    /** @type {typeof __VLS_21.loadMore} */
    onLoadMore: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (loadOptions('warehouse'));
            // @ts-ignore
            [warehouseLoading, model, warehouseOptions, warehouseHasMore,];
        },
};
void __VLS_23;
var __VLS_19;
var __VLS_20;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "orgCode",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    value: (model.value.orgCode),
    disabled: true,
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "orgName",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    value: (model.value.orgName),
    disabled: true,
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "status",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_24 = BasicDataStatusSwitch;
// @ts-ignore
const __VLS_25 = __VLS_asFunctionalComponent1(__VLS_24, new __VLS_24({
    // @ts-ignore
    modelValue: (model.value.status),
}));
const __VLS_26 = __VLS_25({
    modelValue: (model.value.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_25));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "system-dialog-field"},
    'data-column-code': "remark",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (model.value.remark),
    maxlength: "500",
    rows: "3",
});
// @ts-ignore
[model, model, model, model,];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

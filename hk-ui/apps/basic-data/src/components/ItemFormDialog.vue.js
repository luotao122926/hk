/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import { computed, reactive, ref, watch } from 'vue';
import { createEmptyItem, getCommonApiOptions, getCommonEnumOptions } from '@hk/core';
import { runtimeEnv } from '@hk/config/runtime';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import SystemPagedSelectField from '../../../system/src/components/SystemPagedSelectField.vue';
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue';
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const { defineProps, defineEmits, } = {};
const props = defineProps();
const emit = defineEmits();
const localModel = reactive(createEmptyItem());
const groupOptions = ref([]);
const categoryOptions = ref([]);
const makeOrBuyOptions = ref([]);
const uomOptions = ref([]);
const hasMore = ref(false);
const loadingOptions = ref(false);
const optionError = ref('');
let pageNum = 0;
const productFamilyOptions = computed(() => {
    const selected = localModel.productFamilyId;
    return selected && localModel.productFamilyName && !groupOptions.value.some(option => option.value === selected)
        ? [{ value: selected, label: localModel.productFamilyName }, ...groupOptions.value] : groupOptions.value;
});
watch(() => props.modelValue, value => Object.assign(localModel, createEmptyItem(), { id: undefined }, value), { immediate: true, deep: true });
watch(() => props.open, async (open) => {
    if (!open) {
        return;
    }
    optionError.value = '';
    try {
        const [categories, modes, units] = await Promise.all([
            getCommonEnumOptions('MaterialCategory', runtimeEnv.prefixes.basicData, false),
            getCommonEnumOptions('ItemMakeOrBuy', runtimeEnv.prefixes.basicData, false),
            getCommonApiOptions('/system/dict/data/options/item_uom', 1, {}, false)
        ]);
        categoryOptions.value = categories;
        makeOrBuyOptions.value = modes;
        uomOptions.value = units.rows;
        if (pageNum === 0) {
            await loadMoreGroups();
        }
    }
    catch (error) {
        optionError.value = error instanceof Error ? error.message : '加载选项失败';
    }
}, { immediate: true });
async function loadMoreGroups() {
    if (loadingOptions.value) {
        return;
    }
    loadingOptions.value = true;
    try {
        const response = await getCommonApiOptions('/basic-data/productFamily/labelValueOptions', pageNum + 1, {}, false);
        groupOptions.value.push(...response.rows.map(option => ({ ...option, value: String(option.value) })));
        pageNum = response.pageNum;
        hasMore.value = response.hasMore;
    }
    catch (error) {
        optionError.value = error instanceof Error ? error.message : '加载产品组失败';
    }
    finally {
        loadingOptions.value = false;
    }
}
function selectProductFamily(value) {
    localModel.productFamilyId = value == null || Array.isArray(value) ? '' : String(value);
    localModel.productFamilyName = groupOptions.value.find(option => option.value === localModel.productFamilyId)?.label;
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
__VLS_withDotValue(localModel, {});
void {};
/** @type {__VLS_StyleScopedClasses['item-form-grid']} */ ;
const __VLS_0 = BasicDataFormDialog || BasicDataFormDialog;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{ 'onClose': {} }, ...{ 'onSubmit': {} }, errorMessage: (__VLS_ctx.errorMessage || __VLS_unwrap(optionError, {})), loading: (__VLS_ctx.loading), open: (__VLS_ctx.open), title: (__VLS_ctx.title), eyebrow: "物料主数据", width: "min(960px, 100%)",
}));
const __VLS_2 = __VLS_1({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage || __VLS_unwrap(optionError, {})),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "物料主数据",
    width: "min(960px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.close} */
    onClose: // @ts-ignore
    (...[$event]) => {
        void $event;
        return (__VLS_unwrap(emit, {})('close'));
        // @ts-ignore
        [errorMessage, optionError, loading, open, title, emit,];
    },
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.submit} */
    onSubmit: // @ts-ignore
    (...[$event]) => {
        void $event;
        return (__VLS_unwrap(emit, {})('submit', { ...localModel.value }));
        // @ts-ignore
        [emit, localModel,];
    },
};
void __VLS_7;
const { default: __VLS_8 } = __VLS_nonNull(__VLS_3.slots);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{ class: "item-form-grid system-dialog-grid" },
});
/** @type {__VLS_StyleScopedClasses['item-form-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "itemCode",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "20",
    placeholder: "请输入物料代码",
    required: true,
});
(localModel.value.itemCode);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "itemName",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "50",
    placeholder: "请输入物料名称",
    required: true,
});
(localModel.value.itemName);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "productFamilyId",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_9 = SystemPagedSelectField;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    ...{ 'onUpdate:modelValue': {} }, ...{ 'onLoadMore': {} }, hasMore: (__VLS_unwrap(hasMore, {})), loadingMore: (__VLS_unwrap(loadingOptions, {})), modelValue: (localModel.value.productFamilyId), options: (__VLS_unwrap(productFamilyOptions, {})), placeholder: "请选择产品组",
}));
const __VLS_11 = __VLS_10({
    ...{ 'onUpdate:modelValue': {} },
    ...{ 'onLoadMore': {} },
    hasMore: (__VLS_unwrap(hasMore, {})),
    loadingMore: (__VLS_unwrap(loadingOptions, {})),
    modelValue: (localModel.value.productFamilyId),
    options: (__VLS_unwrap(productFamilyOptions, {})),
    placeholder: "请选择产品组",
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
let __VLS_14;
const __VLS_15 = {
    /** @type {typeof __VLS_14.'update:modelValue'} */
    'onUpdate:modelValue': (selectProductFamily),
};
void __VLS_15;
const __VLS_16 = {
    /** @type {typeof __VLS_14.loadMore} */
    onLoadMore: (loadMoreGroups),
};
void __VLS_16;
var __VLS_12;
var __VLS_13;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "itemCategory",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_17 = SystemSelectField;
// @ts-ignore
const __VLS_18 = __VLS_asFunctionalComponent1(__VLS_17, new __VLS_17({
    // @ts-ignore
    modelValue: (localModel.value.itemCategory), clearable: (false), options: (__VLS_unwrap(categoryOptions, {})),
}));
const __VLS_19 = __VLS_18({
    modelValue: (localModel.value.itemCategory),
    clearable: (false),
    options: (__VLS_unwrap(categoryOptions, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_18));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "uom",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_22 = SystemSelectField;
// @ts-ignore
const __VLS_23 = __VLS_asFunctionalComponent1(__VLS_22, new __VLS_22({
    // @ts-ignore
    modelValue: (localModel.value.uom), options: (__VLS_unwrap(uomOptions, {})), placeholder: "请选择计量单位",
}));
const __VLS_24 = __VLS_23({
    modelValue: (localModel.value.uom),
    options: (__VLS_unwrap(uomOptions, {})),
    placeholder: "请选择计量单位",
}, ...__VLS_functionalComponentArgsRest(__VLS_23));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "makeOrBuy",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_27 = SystemSelectField;
// @ts-ignore
const __VLS_28 = __VLS_asFunctionalComponent1(__VLS_27, new __VLS_27({
    // @ts-ignore
    modelValue: (localModel.value.makeOrBuy), clearable: (false), options: (__VLS_unwrap(makeOrBuyOptions, {})),
}));
const __VLS_29 = __VLS_28({
    modelValue: (localModel.value.makeOrBuy),
    clearable: (false),
    options: (__VLS_unwrap(makeOrBuyOptions, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_28));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "mfgLeadTimeDays",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    max: "999999999",
    min: "0",
    required: true,
    step: "1",
    type: "number",
});
(localModel.value.mfgLeadTimeDays);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "purLeadTimeDays",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    max: "999999999",
    min: "0",
    required: true,
    step: "1",
    type: "number",
});
(localModel.value.purLeadTimeDays);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "maintainValidFrom",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_32 = SystemDatePicker;
// @ts-ignore
const __VLS_33 = __VLS_asFunctionalComponent1(__VLS_32, new __VLS_32({
    // @ts-ignore
    modelValue: (localModel.value.maintainValidFrom), type: "date",
}));
const __VLS_34 = __VLS_33({
    modelValue: (localModel.value.maintainValidFrom),
    type: "date",
}, ...__VLS_functionalComponentArgsRest(__VLS_33));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "maintainValidTo",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_37 = SystemDatePicker;
// @ts-ignore
const __VLS_38 = __VLS_asFunctionalComponent1(__VLS_37, new __VLS_37({
    // @ts-ignore
    modelValue: (localModel.value.maintainValidTo), type: "date",
}));
const __VLS_39 = __VLS_38({
    modelValue: (localModel.value.maintainValidTo),
    type: "date",
}, ...__VLS_functionalComponentArgsRest(__VLS_38));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "substituteFlag",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_42 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_43 = __VLS_asFunctionalComponent1(__VLS_42, new __VLS_42({
    // @ts-ignore
    modelValue: (localModel.value.substituteFlag), activeLabel: "是", activeValue: "是", inactiveLabel: "否", inactiveValue: "否",
}));
const __VLS_44 = __VLS_43({
    modelValue: (localModel.value.substituteFlag),
    activeLabel: "是",
    activeValue: "是",
    inactiveLabel: "否",
    inactiveValue: "否",
}, ...__VLS_functionalComponentArgsRest(__VLS_43));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "shelfLife",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "2",
    placeholder: "请输入保质期",
});
(localModel.value.shelfLife);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "enabledFlag",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_47 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_48 = __VLS_asFunctionalComponent1(__VLS_47, new __VLS_47({
    // @ts-ignore
    modelValue: (localModel.value.enabledFlag), activeLabel: "是", activeValue: "是", inactiveLabel: "否", inactiveValue: "否",
}));
const __VLS_49 = __VLS_48({
    modelValue: (localModel.value.enabledFlag),
    activeLabel: "是",
    activeValue: "是",
    inactiveLabel: "否",
    inactiveValue: "否",
}, ...__VLS_functionalComponentArgsRest(__VLS_48));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "phantomFlag",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_52 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_53 = __VLS_asFunctionalComponent1(__VLS_52, new __VLS_52({
    // @ts-ignore
    modelValue: (localModel.value.phantomFlag), activeValue: (true), inactiveValue: (false), activeLabel: "是", inactiveLabel: "否",
}));
const __VLS_54 = __VLS_53({
    modelValue: (localModel.value.phantomFlag),
    activeValue: (true),
    inactiveValue: (false),
    activeLabel: "是",
    inactiveLabel: "否",
}, ...__VLS_functionalComponentArgsRest(__VLS_53));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "packagingFlag",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_57 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_58 = __VLS_asFunctionalComponent1(__VLS_57, new __VLS_57({
    // @ts-ignore
    modelValue: (localModel.value.packagingFlag), activeValue: (true), inactiveValue: (false), activeLabel: "是", inactiveLabel: "否",
}));
const __VLS_59 = __VLS_58({
    modelValue: (localModel.value.packagingFlag),
    activeValue: (true),
    inactiveValue: (false),
    activeLabel: "是",
    inactiveLabel: "否",
}, ...__VLS_functionalComponentArgsRest(__VLS_58));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "criticalItemFlag",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_62 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_63 = __VLS_asFunctionalComponent1(__VLS_62, new __VLS_62({
    // @ts-ignore
    modelValue: (localModel.value.criticalItemFlag), activeValue: (true), inactiveValue: (false), activeLabel: "是", inactiveLabel: "否",
}));
const __VLS_64 = __VLS_63({
    modelValue: (localModel.value.criticalItemFlag),
    activeValue: (true),
    inactiveValue: (false),
    activeLabel: "是",
    inactiveLabel: "否",
}, ...__VLS_functionalComponentArgsRest(__VLS_63));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "expiryCostRate",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    value: (localModel.value.expiryCostRate),
    inputmode: "decimal",
    placeholder: "非负数，最多4位小数",
    type: "text",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "unitCost",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    value: (localModel.value.unitCost),
    inputmode: "decimal",
    placeholder: "非负数，最多4位小数",
    type: "text",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "status",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_67 = BasicDataStatusSwitch;
// @ts-ignore
const __VLS_68 = __VLS_asFunctionalComponent1(__VLS_67, new __VLS_67({
    // @ts-ignore
    modelValue: (localModel.value.status),
}));
const __VLS_69 = __VLS_68({
    modelValue: (localModel.value.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_68));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field item-form-full" },
    'data-column-code': "remark",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['item-form-full']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (localModel.value.remark),
    maxlength: "500",
    rows: "3",
});
// @ts-ignore
[localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, hasMore, loadingOptions, productFamilyOptions, categoryOptions, uomOptions, makeOrBuyOptions,];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, shallowRef} from 'vue';
import WorkflowDefinitionIcon from './WorkflowDefinitionIcon.vue';

const props = defineProps();
const __VLS_emit = defineEmits();
const activeType = shallowRef('');
const keyword = shallowRef('');

function typeLabel(code) {
    return props.types.find(type => type.value === code)?.label || code || '其他';
}

const categories = computed(() => [...new Set(props.definitions.map(item => item.businessType))].map(code => ({
    code,
    label: typeLabel(code)
})));
const groups = computed(() => {
    const search = keyword.value.trim().toLocaleLowerCase();
    const items = props.definitions.filter(item => (!props.showBusinessType || !activeType.value || item.businessType === activeType.value)
        && (!search || (props.showDefinitionName && item.definitionName.toLocaleLowerCase().includes(search)) || (props.showBusinessType && typeLabel(item.businessType).toLocaleLowerCase().includes(search))));
    if (!props.showBusinessType) {
        return items.length ? [{code: '', label: '流程', items}] : [];
    }
    return categories.value.map(category => ({
        ...category,
        items: items.filter(item => item.businessType === category.code)
    })).filter(group => group.items.length);
});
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
/** @type {__VLS_StyleScopedClasses['workflow-start-category']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-search']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-search']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-group']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-card']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-card']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-card']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-category']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-catalog__toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-catalog__body']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-search']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-cards']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-card']} */
;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-start-catalog"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-start-catalog__toolbar"},
});
if (__VLS_ctx.showBusinessType) {
    // @ts-ignore
    [showBusinessType,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-start-categories"},
        role: "tablist",
        'aria-label': "业务类型",
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.showBusinessType))
                    return;
                __VLS_ctx.activeType = '';
                // @ts-ignore
                [activeType,];
            }
        },
        ...{class: "workflow-start-category"},
        ...{class: ({'is-active': !__VLS_ctx.activeType})},
        role: "tab",
        'aria-selected': (!__VLS_ctx.activeType),
    });
    // @ts-ignore
    [activeType, activeType,];
    for (const [type] of __VLS_getVForSourceType((__VLS_ctx.categories))) {
        // @ts-ignore
        [categories,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.showBusinessType))
                        return;
                    __VLS_ctx.activeType = type.code;
                    // @ts-ignore
                    [activeType,];
                }
            },
            key: (type.code),
            ...{class: "workflow-start-category"},
            ...{class: ({'is-active': __VLS_ctx.activeType === type.code})},
            role: "tab",
            'aria-selected': (__VLS_ctx.activeType === type.code),
        });
        // @ts-ignore
        [activeType, activeType,];
        (type.label);
    }
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "workflow-start-search"},
});
__VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
    viewBox: "0 0 24 24",
    fill: "none",
    stroke: "currentColor",
    'stroke-width': "1.8",
    'aria-hidden': "true",
});
__VLS_asFunctionalElement(__VLS_elements.circle)({
    cx: "10",
    cy: "10",
    r: "7",
});
__VLS_asFunctionalElement(__VLS_elements.path)({
    d: "m15 15 6 6",
});
__VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
    ...{class: "workflow-input"},
    'aria-label': "搜索流程",
    placeholder: "搜索流程名称或业务类型",
});
(__VLS_ctx.keyword);
// @ts-ignore
[keyword,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-start-catalog__body"},
    'aria-busy': (__VLS_ctx.loading),
});
// @ts-ignore
[loading,];
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-empty"},
    });
} else {
    for (const [group] of __VLS_getVForSourceType((__VLS_ctx.groups))) {
        // @ts-ignore
        [groups,];
        __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
            key: (group.code),
            ...{class: "workflow-start-group"},
        });
        __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
        (group.label);
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "workflow-start-cards"},
        });
        for (const [definition] of __VLS_getVForSourceType((group.items))) {
            __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
                ...{
                    onClick: (...[$event]) => {
                        if (!!(__VLS_ctx.loading))
                            return;
                        __VLS_ctx.$emit('open', definition);
                        // @ts-ignore
                        [$emit,];
                    }
                },
                key: (definition.key),
                ...{class: "workflow-start-card"},
                type: "button",
                'data-button-access-ignore': "true",
            });
            /** @type {[typeof WorkflowDefinitionIcon, ]} */
            ;
            // @ts-ignore
            const __VLS_0 = __VLS_asFunctionalComponent(WorkflowDefinitionIcon, new WorkflowDefinitionIcon({
                value: (definition.icon),
            }));
            const __VLS_1 = __VLS_0({
                value: (definition.icon),
            }, ...__VLS_functionalComponentArgsRest(__VLS_0));
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
            (__VLS_ctx.showDefinitionName ? definition.definitionName : '流程申请');
            // @ts-ignore
            [showDefinitionName,];
        }
    }
    if (!__VLS_ctx.groups.length) {
        // @ts-ignore
        [groups,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "workflow-empty"},
        });
        (__VLS_ctx.keyword ? '没有匹配的流程' : '暂无可发起的已发布流程');
        // @ts-ignore
        [keyword,];
    }
}
/** @type {__VLS_StyleScopedClasses['workflow-start-catalog']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-catalog__toolbar']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-categories']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-category']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-category']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-search']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-catalog__body']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-group']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-cards']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-start-card']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};

import { DataType, getCommonApiOptions, getCommonEnumOptions, parseArrayOptions } from '@hk/core';
import { computed, inject, reactive, ref, watch } from 'vue';
import { routeLocationKey } from 'vue-router';
import { SYSTEM_PAGE_ACCESS_KEY } from './systemPageAccess';
import { parseSystemApiDataSourceParams, resolveSystemApiDataSourceParams } from './systemApiDataSource';
function isEmptyQueryValue(value) {
    return value === undefined || value === null || value === '' || (Array.isArray(value) && value.length === 0);
}
function resolveControlType(column) {
    if (column.code === 'createTime' || column.code === 'updateTime') {
        return 'date-range';
    }
    const dataType = String(column.dataType || DataType.STRING).toUpperCase();
    if (dataType === DataType.NUMBER) {
        return 'number';
    }
    if (dataType === DataType.ENUM || dataType === DataType.ARRAY || dataType === DataType.API || dataType === DataType.BOOLEAN) {
        return 'select';
    }
    if (dataType === DataType.DATE || dataType === 'DATA') {
        return 'date';
    }
    if (dataType === DataType.DATA_INTERVAL) {
        return 'date-range';
    }
    if (dataType === DataType.DATETIME) {
        return 'datetime-local';
    }
    return 'text';
}
function toQueryField(column, query, valueScopes, routeParams, routeQuery, optionByCode, loadingCodes, loadingMoreCodes, hasMoreCodes) {
    const code = String(column.code || '');
    const dataType = String(column.dataType || DataType.STRING).toUpperCase();
    const dataSource = String(column.dataSource || '').trim();
    const dataSourceParams = String(column.dataSourceParams || '').trim();
    const apiState = resolveSystemApiDataSourceParams(parseSystemApiDataSourceParams(dataSourceParams), {
        query, form: valueScopes.form, context: valueScopes.context, routeParams, routeQuery
    });
    return {
        code: code, label: column.name, type: resolveControlType(column),
        options: dataType === DataType.BOOLEAN
            ? [{ value: 'true', label: '是' }, { value: 'false', label: '否' }]
            : dataType === DataType.ARRAY ? parseArrayOptions(dataSource)
                : dataType === DataType.ENUM || dataType === DataType.API ? optionByCode.get(code) || [] : undefined,
        optionsLoading: (dataType === DataType.ENUM || dataType === DataType.API) && loadingCodes.has(code),
        optionsLoadingMore: dataType === DataType.API && loadingMoreCodes.has(code),
        optionsHasMore: dataType === DataType.API && hasMoreCodes.get(code) === true,
        dataSource: dataType === DataType.ENUM || dataType === DataType.ARRAY || dataType === DataType.API ? dataSource : undefined,
        dataSourceParams: dataType === DataType.API ? dataSourceParams : undefined,
        dataType, apiParams: apiState.params, apiParamsReady: dataType !== DataType.API || apiState.ready,
        optionStateKey: `${dataSource}:${apiState.signature}`
    };
}
export function useSystemDynamicQuery(query, enumServicePrefix, valueScopes = {}) {
    const route = inject(routeLocationKey, null);
    const fallbackRouteQuery = typeof window === 'undefined'
        ? {}
        : Object.fromEntries(new URLSearchParams(window.location.search));
    const routeParams = computed(() => route?.params || {});
    const routeQuery = computed(() => route?.query || fallbackRouteQuery);
    const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY, undefined);
    const optionByCode = reactive(new Map());
    const loadingCodes = reactive(new Set());
    const loadingMoreCodes = reactive(new Set());
    const apiPages = reactive(new Map());
    const hasMoreCodes = reactive(new Map());
    const loadedStateKeys = new Map();
    const permissionReady = computed(() => Boolean(pageAccess?.value.loaded));
    const availableFields = computed(() => {
        const access = pageAccess?.value;
        if (!access?.loaded) {
            return [];
        }
        const seen = new Set();
        return [...access.columns]
            .sort((left, right) => (left.orderNum ?? 0) - (right.orderNum ?? 0)
            || Number(left.columnId) - Number(right.columnId))
            .filter(column => {
            const code = String(column.code || '').trim();
            if (!code || seen.has(code)) {
                return false;
            }
            seen.add(code);
            return true;
        })
            .map(column => toQueryField(column, query, valueScopes, routeParams.value, routeQuery.value, optionByCode, loadingCodes, loadingMoreCodes, hasMoreCodes));
    });
    const selectedCodes = ref([]);
    const selectionCustomized = ref(false);
    function synchronizeSelection() {
        if (!permissionReady.value) {
            return;
        }
        const available = new Set(availableFields.value.map(field => field.code));
        const selected = selectedCodes.value.filter(code => available.has(code));
        const associationCodes = new Set(pageAccess?.value.associationColumnCodes || []);
        const prioritized = [
            ...availableFields.value.filter(field => associationCodes.has(String(field.code))),
            ...availableFields.value.filter(field => !associationCodes.has(String(field.code)))
        ];
        const defaults = prioritized.slice(0, 3);
        selectedCodes.value = selectionCustomized.value ? selected : defaults.map(field => field.code);
    }
    const selectedFields = computed(() => {
        const selected = new Set(selectedCodes.value);
        return availableFields.value.filter(field => selected.has(field.code));
    });
    function setSelectedCodes(codes) {
        const available = new Set(availableFields.value.map(field => field.code));
        const next = [...new Set(codes)].filter(code => available.has(code));
        selectedCodes.value.filter(code => !next.includes(code)).forEach(code => {
            ;
            query[code] = '';
            query[`${code}Start`] = '';
            query[`${code}End`] = '';
        });
        selectedCodes.value = next;
        selectionCustomized.value = true;
    }
    function buildRequestBody() {
        const body = Object.fromEntries(Object.entries(query).filter(([, value]) => !isEmptyQueryValue(value)));
        for (const code of ['createTime', 'updateTime']) {
            delete body[code];
            for (const boundary of ['Start', 'End']) {
                const key = `${code}${boundary}`;
                const value = body[key];
                if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
                    body[key] = `${value} ${boundary === 'Start' ? '00:00:00' : '23:59:59'}`;
                }
            }
        }
        return body;
    }
    function prepareSearch() {
        if ('pageNum' in query) {
            query.pageNum = 1;
        }
        return buildRequestBody();
    }
    function clearAvailableValues() {
        availableFields.value.forEach(field => {
            ;
            query[field.code] = '';
            if (field.type === 'date-range') {
                ;
                query[`${String(field.code)}Start`] = '';
                query[`${String(field.code)}End`] = '';
            }
        });
    }
    async function loadOptions(field, loadMore = false) {
        const code = String(field.code);
        const dataSource = field.dataSource || '';
        const stateKey = field.optionStateKey || dataSource;
        // 依赖字段为空时仍然请求数据源，后端按缺少筛选参数返回全部选项。
        // 这样页面管理的菜单编号、父页面不会因为系统编号未输入/未选中而没有候选数据。
        if (!dataSource) {
            return;
        }
        if (field.dataType === DataType.ARRAY) {
            return;
        }
        if (field.dataType !== DataType.API && loadedStateKeys.get(code) === stateKey) {
            return;
        }
        if (loadingCodes.has(code) || loadingMoreCodes.has(code)) {
            return;
        }
        if (loadMore && hasMoreCodes.get(code) !== true) {
            return;
        }
        const loadingSet = loadMore ? loadingMoreCodes : loadingCodes;
        loadingSet.add(code);
        try {
            if (field.dataType === DataType.API) {
                const pageNum = loadMore ? (apiPages.get(code) || 1) + 1 : 1;
                const result = await getCommonApiOptions(dataSource, pageNum, field.apiParams);
                const previous = loadMore ? optionByCode.get(code) || [] : [];
                const merged = [...previous, ...result.rows];
                optionByCode.set(code, [...new Map(merged.map(item => [String(item.value), item])).values()]);
                apiPages.set(code, result.pageNum);
                hasMoreCodes.set(code, result.hasMore);
            }
            else {
                optionByCode.set(code, await getCommonEnumOptions(dataSource, enumServicePrefix));
            }
            loadedStateKeys.set(code, stateKey);
        }
        finally {
            loadingSet.delete(code);
            const currentField = selectedFields.value.find(item => String(item.code) === code);
            if (currentField && currentField.optionStateKey !== stateKey) {
                optionByCode.delete(code);
                apiPages.delete(code);
                hasMoreCodes.delete(code);
                loadedStateKeys.delete(code);
                void loadOptions(currentField).catch(() => undefined);
            }
        }
    }
    function loadMoreOptions(field) {
        if (field.dataType !== DataType.API) {
            return Promise.resolve();
        }
        return loadOptions(field, true);
    }
    watch(() => `${permissionReady.value}:${availableFields.value.map(field => field.code).join('|')}`, synchronizeSelection, { immediate: true });
    watch(() => selectedFields.value
        .filter(field => field.type === 'select' && field.dataType !== DataType.BOOLEAN)
        .map(field => `${String(field.code)}=${field.dataType}:${field.optionStateKey}:${field.apiParamsReady}`)
        .sort().join('|'), () => {
        selectedFields.value.filter(field => field.type === 'select' && field.dataType !== DataType.BOOLEAN)
            .forEach(field => {
            const code = String(field.code);
            const nextStateKey = field.optionStateKey || field.dataSource || '';
            const previousStateKey = loadedStateKeys.get(code);
            if (previousStateKey && previousStateKey !== nextStateKey) {
                ;
                query[field.code] = '';
                optionByCode.delete(code);
                apiPages.delete(code);
                hasMoreCodes.delete(code);
                loadedStateKeys.delete(code);
            }
            void loadOptions(field).catch(() => undefined);
        });
    }, { immediate: true });
    return {
        availableFields, selectedCodes, selectedFields, setSelectedCodes, buildRequestBody,
        prepareSearch, clearAvailableValues, synchronizeSelection, loadMoreOptions
    };
}

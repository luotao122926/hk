import { ApiDataSourceParamSource, DataType, parseArrayOptions } from '@hk/core';
import { computed, reactive, ref, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    pageId: '',
    parentId: 0,
    columnCode: '',
    columnName: '',
    dataType: DataType.STRING,
    dataSource: '',
    dataSourceParams: '',
    orderNum: 0,
    status: '0',
    remark: ''
});
const apiParams = ref([]);
const arrayOptions = ref([]);
const previousDataType = ref(DataType.STRING);
function parseApiParams(value) {
    if (!value?.trim()) {
        return [];
    }
    try {
        const parsed = JSON.parse(value);
        return Array.isArray(parsed) ? parsed : [];
    }
    catch {
        return [];
    }
}
watch(() => props.modelValue, (value) => {
    Object.assign(form, {
        pageId: '',
        parentId: 0,
        columnCode: '',
        columnName: '',
        dataType: DataType.STRING,
        dataSource: '',
        dataSourceParams: '',
        orderNum: 0,
        status: '0',
        remark: '', ...value
    });
    apiParams.value = parseApiParams(value.dataSourceParams);
    arrayOptions.value = value.dataType === DataType.ARRAY
        ? parseArrayOptions(value.dataSource).map(option => ({ ...option }))
        : [];
    previousDataType.value = value.dataType || DataType.STRING;
}, { immediate: true, deep: true });
function changeDataType(value) {
    const nextDataType = String(value || DataType.STRING);
    if (nextDataType === previousDataType.value) {
        return;
    }
    form.dataSource = '';
    form.dataSourceParams = '';
    apiParams.value = [];
    arrayOptions.value = [];
    previousDataType.value = nextDataType;
}
function addArrayOption() {
    arrayOptions.value = [...arrayOptions.value, { label: '', value: '' }];
}
function removeArrayOption(index) {
    arrayOptions.value = arrayOptions.value.filter((_, currentIndex) => currentIndex !== index);
}
function addApiParam() {
    apiParams.value = [...apiParams.value, {
            name: '',
            source: ApiDataSourceParamSource.QUERY_FIELD,
            sourceField: '',
            required: false
        }];
}
function removeApiParam(index) {
    apiParams.value = apiParams.value.filter((_, currentIndex) => currentIndex !== index);
}
function changeApiParamSource(param) {
    if (param.source === ApiDataSourceParamSource.FIXED) {
        delete param.sourceField;
        param.value = '';
    }
    else {
        delete param.value;
        param.sourceField = '';
    }
}
function submit() {
    if (form.dataType === DataType.ARRAY) {
        form.dataSource = JSON.stringify(arrayOptions.value);
    }
    form.dataSourceParams = form.dataType === DataType.API && apiParams.value.length > 0
        ? JSON.stringify(apiParams.value)
        : '';
    emit('submit', { ...form });
}
const parentOptions = computed(() => {
    const excludedIds = new Set();
    if (form.id !== undefined && form.id !== null && form.id !== '') {
        excludedIds.add(String(form.id));
        let changed = true;
        while (changed) {
            changed = false;
            for (const column of props.columns) {
                if (column.id === undefined || column.id === null) {
                    continue;
                }
                if (excludedIds.has(String(column.parentId || 0)) && !excludedIds.has(String(column.id))) {
                    excludedIds.add(String(column.id));
                    changed = true;
                }
            }
        }
    }
    return [
        { value: 0, label: '顶层节点' },
        ...props.columns
            .filter((column) => String(column.pageId || '') === String(form.pageId || ''))
            .filter((column) => !excludedIds.has(String(column.id)))
            .map((column) => ({
            value: column.id,
            label: `${column.columnName}（${column.columnCode}）`
        }))
    ];
});
watch(() => form.pageId, (pageId) => {
    if (!form.parentId) {
        return;
    }
    const parent = props.columns.find((column) => String(column.id) === String(form.parentId));
    if (!parent || String(parent.pageId || '') !== String(pageId || '')) {
        form.parentId = 0;
    }
});

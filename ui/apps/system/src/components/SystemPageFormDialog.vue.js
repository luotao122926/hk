import { computed, reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    pageName: '',
    systemId: undefined,
    menuId: undefined,
    parentId: 0,
    orderNum: 0,
    path: '',
    component: '',
    routeName: '',
    isFrame: '1',
    isCache: '0',
    visible: '0',
    status: '0',
    icon: '',
    remark: ''
});
const parentPageOptions = computed(() => {
    const excludedIds = new Set();
    const currentId = form.id == null ? '' : String(form.id);
    function excludeDescendants(pageId) {
        if (!pageId || excludedIds.has(pageId)) {
            return;
        }
        excludedIds.add(pageId);
        props.pages
            .filter((page) => String(page.parentId ?? 0) === pageId)
            .forEach((page) => excludeDescendants(String(page.id ?? '')));
    }
    excludeDescendants(currentId);
    const availablePages = props.pages.filter((page) => !excludedIds.has(String(page.id ?? '')));
    if (!availablePages.length) {
        return [];
    }
    const availableIds = new Set(availablePages.map((page) => String(page.id ?? '')));
    const childrenByParent = new Map();
    availablePages.forEach((page) => {
        const parentId = String(page.parentId ?? 0);
        const siblings = childrenByParent.get(parentId) || [];
        siblings.push(page);
        childrenByParent.set(parentId, siblings);
    });
    childrenByParent.forEach((siblings) => siblings.sort((a, b) => (a.orderNum ?? 0) - (b.orderNum ?? 0)));
    const result = [{ pageId: 0, pageName: '顶级页面' }];
    function append(page, level) {
        if (page.id == null) {
            return;
        }
        result.push({
            pageId: page.id,
            pageName: `${level > 0 ? `${'\u00a0\u00a0'.repeat(level)}- ` : ''}${page.pageName}`
        });
        (childrenByParent.get(String(page.id)) || []).forEach((child) => append(child, level + 1));
    }
    availablePages
        .filter((page) => {
        const parentId = String(page.parentId ?? 0);
        return parentId === '0' || !availableIds.has(parentId);
    })
        .forEach((page) => append(page, 0));
    return result;
});
watch(() => props.modelValue, (value) => {
    Object.assign(form, {
        pageName: '',
        systemId: undefined,
        menuId: undefined,
        parentId: 0,
        orderNum: 0,
        path: '',
        component: '',
        routeName: '',
        isFrame: '1',
        isCache: '0',
        visible: '0',
        status: '0',
        icon: '',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
function handleMenuChange(value) {
    const menuId = Array.isArray(value) ? null : value;
    form.menuId = menuId ?? undefined;
    form.parentId = 0;
    emit('menuChange', menuId);
}
function handleSubmit() {
    emit('submit', {
        ...form,
        pageName: form.pageName.trim(),
        path: form.path.trim(),
        component: form.component?.trim(),
        routeName: form.routeName?.trim(),
        remark: form.remark?.trim()
    });
}

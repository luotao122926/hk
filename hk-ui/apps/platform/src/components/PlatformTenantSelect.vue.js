import { computed, nextTick, onBeforeUnmount, onMounted, ref, shallowRef } from 'vue';
const props = defineProps();
const emit = defineEmits();
const rootRef = ref(null);
const triggerRef = ref(null);
const panelRef = ref(null);
const open = shallowRef(false);
const panelStyle = ref({});
let positionFrame = null;
const options = computed(() => props.tenants.map((tenant) => ({
    value: tenant.id,
    label: `${tenant.tenantName} (${tenant.tenantCode})`
})));
const selectedOption = computed(() => options.value.find((option) => String(option.value) === String(props.modelValue ?? '')));
const placeholder = computed(() => props.loading ? '租户加载中...' : '暂无可访问租户');
const disabled = computed(() => props.loading || options.value.length === 0);
async function adjustPosition(hideUntilPositioned = false) {
    await nextTick();
    const trigger = triggerRef.value;
    const panel = panelRef.value;
    if (!trigger || !panel) {
        return;
    }
    const rect = trigger.getBoundingClientRect();
    const style = {
        position: 'fixed',
        left: `${rect.left}px`,
        width: `${rect.width}px`,
        zIndex: '300'
    };
    if (hideUntilPositioned) {
        panelStyle.value = { ...style, top: '0', visibility: 'hidden' };
        await nextTick();
    }
    const margin = 6;
    if (rect.bottom + panel.clientHeight + margin <= window.innerHeight) {
        style.top = `${rect.bottom + margin}px`;
    }
    else {
        style.bottom = `${window.innerHeight - rect.top + margin}px`;
    }
    panelStyle.value = style;
}
function schedulePosition() {
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
    }
    positionFrame = requestAnimationFrame(() => {
        positionFrame = null;
        if (open.value) {
            void adjustPosition();
        }
    });
}
function close() {
    open.value = false;
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
        positionFrame = null;
    }
}
function toggleOpen() {
    if (disabled.value) {
        return;
    }
    if (open.value) {
        close();
        return;
    }
    panelStyle.value = { position: 'fixed', left: '0', top: '0', visibility: 'hidden', zIndex: '300' };
    open.value = true;
    void adjustPosition(true).then(schedulePosition);
}
function selectOption(option) {
    if (String(option.value) !== String(props.modelValue ?? '')) {
        emit('change', option.value);
    }
    close();
}
function handleDocumentClick(event) {
    const target = event.target;
    if (!rootRef.value?.contains(target) && !panelRef.value?.contains(target)) {
        close();
    }
}
function handleViewportChange() {
    if (open.value) {
        schedulePosition();
    }
}
function handleKeydown(event) {
    if (event.key !== 'Escape') {
        return;
    }
    close();
    triggerRef.value?.focus();
}
onMounted(() => {
    document.addEventListener('click', handleDocumentClick);
    window.addEventListener('resize', handleViewportChange);
    window.addEventListener('scroll', handleViewportChange, true);
});
onBeforeUnmount(() => {
    if (positionFrame !== null) {
        cancelAnimationFrame(positionFrame);
    }
    document.removeEventListener('click', handleDocumentClick);
    window.removeEventListener('resize', handleViewportChange);
    window.removeEventListener('scroll', handleViewportChange, true);
});

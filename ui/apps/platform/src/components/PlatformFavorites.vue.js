import { computed, onBeforeUnmount, reactive, shallowRef, useTemplateRef, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const expanded = shallowRef(true);
const root = useTemplateRef('root');
const popover = reactive({ open: false, left: 0, top: 0 });
let closeTimer;
const visibleFavorites = computed(() => {
    return props.favorites.filter(item => String(item.systemId) === props.selectedSystemId);
});
function openPopover() {
    if (!props.collapsed) {
        return;
    }
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
    const rect = root.value?.getBoundingClientRect();
    if (!rect) {
        return;
    }
    popover.left = Math.min(rect.right + 8, window.innerWidth - 230);
    popover.top = Math.max(8, Math.min(rect.top, window.innerHeight - 260));
    popover.open = true;
}
function scheduleClose() {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
    closeTimer = setTimeout(() => {
        popover.open = false;
    }, 120);
}
watch(() => props.collapsed, collapsed => {
    if (!collapsed) {
        popover.open = false;
    }
});
onBeforeUnmount(() => {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
});

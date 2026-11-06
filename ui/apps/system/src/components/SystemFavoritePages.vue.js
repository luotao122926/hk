import { onBeforeUnmount, reactive, shallowRef, useTemplateRef, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const expanded = shallowRef(true);
const root = useTemplateRef('root');
const collapsedPanel = reactive({ open: false, left: 0, top: 0 });
let closeTimer;
function openCollapsedPanel() {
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
    collapsedPanel.left = Math.min(rect.right + 8, window.innerWidth - 230);
    collapsedPanel.top = Math.max(8, Math.min(rect.top, window.innerHeight - 260));
    collapsedPanel.open = true;
}
function scheduleCloseCollapsedPanel() {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
    closeTimer = setTimeout(() => {
        collapsedPanel.open = false;
    }, 120);
}
onBeforeUnmount(() => {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
});
watch(() => props.collapsed, (collapsed) => {
    if (!collapsed) {
        collapsedPanel.open = false;
    }
});

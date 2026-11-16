import {nextTick, onBeforeUnmount, onMounted, readonly, type Ref, shallowRef, watch} from 'vue'

const VIEWPORT_GAP = 12
const PANEL_GAP = 10

export function useWorkspaceFloatingMenu(
    triggerRef: Readonly<Ref<HTMLElement | null>>,
    panelRef: Readonly<Ref<HTMLElement | null>>,
    preferredWidth: number
) {
    const open = shallowRef(false)
    const panelStyle = shallowRef<Record<string, string>>({})

    function updatePosition() {
        const trigger = triggerRef.value
        if (!trigger) {
            return
        }

        const triggerRect = trigger.getBoundingClientRect()
        const width = Math.min(preferredWidth, window.innerWidth - VIEWPORT_GAP * 2)
        const left = Math.min(
            Math.max(VIEWPORT_GAP, triggerRect.right - width),
            window.innerWidth - width - VIEWPORT_GAP
        )
        const panelHeight = panelRef.value?.offsetHeight || 0
        const spaceBelow = window.innerHeight - triggerRect.bottom - PANEL_GAP
        const top = panelHeight > 0 && panelHeight > spaceBelow
            ? Math.max(VIEWPORT_GAP, triggerRect.top - panelHeight - PANEL_GAP)
            : triggerRect.bottom + PANEL_GAP

        panelStyle.value = {
            left: `${left}px`,
            top: `${top}px`,
            width: `${width}px`
        }
    }

    function close() {
        open.value = false
    }

    function toggle() {
        open.value = !open.value
    }

    function closeOnOutside(event: PointerEvent) {
        const target = event.target as Node
        if (triggerRef.value?.contains(target) || panelRef.value?.contains(target)) {
            return
        }
        close()
    }

    function closeOnEscape(event: KeyboardEvent) {
        if (event.key === 'Escape') {
            close()
        }
    }

    watch(open, async (visible) => {
        if (!visible) {
            return
        }
        await nextTick()
        updatePosition()
    })

    onMounted(() => {
        document.addEventListener('pointerdown', closeOnOutside)
        document.addEventListener('keydown', closeOnEscape)
        window.addEventListener('resize', updatePosition)
        window.addEventListener('scroll', updatePosition, true)
    })

    onBeforeUnmount(() => {
        document.removeEventListener('pointerdown', closeOnOutside)
        document.removeEventListener('keydown', closeOnEscape)
        window.removeEventListener('resize', updatePosition)
        window.removeEventListener('scroll', updatePosition, true)
    })

    return {
        open: readonly(open),
        panelStyle: readonly(panelStyle),
        close,
        toggle
    }
}

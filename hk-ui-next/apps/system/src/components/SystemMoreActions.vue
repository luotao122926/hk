<script lang="ts" setup>
import {
  computed,
  Fragment,
  inject,
  isVNode,
  nextTick,
  onMounted,
  onUnmounted,
  type Ref,
  shallowRef,
  useSlots,
  useTemplateRef,
  type VNode
} from 'vue'
import {
  isSystemButtonAllowed,
  isSystemButtonDeclarationAllowed,
  SYSTEM_BUTTON_ACCESS_KEY,
  type SystemButtonAccessState
} from '../directives/systemButtonAccess'

withDefaults(
    defineProps<{
      label?: string
    }>(),
    {
      label: '更多操作'
    }
)

defineSlots<{
  default(): unknown
}>()

const open = shallowRef(false)
const menuStyle = shallowRef<Record<string, string>>({})
const triggerRef = useTemplateRef<HTMLButtonElement>('trigger')
const menuRef = useTemplateRef<HTMLElement>('menu')
const access = inject<Ref<SystemButtonAccessState> | undefined>(SYSTEM_BUTTON_ACCESS_KEY, undefined)
const slots = useSlots()

function slotDeclarations(nodes: VNode[]): Array<{ id?: unknown; names?: unknown; ignored: boolean }> {
  return nodes.flatMap((node) => {
    const props = node.props || {}
    const declaration = props['data-button-id'] || props['data-button-name'] || props['data-button-access-ignore'] === 'true'
        ? [{
          id: props['data-button-id'],
          names: props['data-button-name'],
          ignored: props['data-button-access-ignore'] === 'true'
        }]
        : []
    if (node.type === Fragment && Array.isArray(node.children)) {
      return [...declaration, ...slotDeclarations(node.children.filter(isVNode))]
    }
    return declaration
  })
}

const hasVisibleItems = computed(() => {
  const state = access?.value
  if (!state) return true
  const declarations = slotDeclarations((slots.default?.() || []).filter(isVNode))
  return declarations.some(item => isSystemButtonDeclarationAllowed(item.id, item.names, item.ignored, state))
})

async function updatePosition() {
  if (!open.value || !triggerRef.value) return

  const triggerRect = triggerRef.value.getBoundingClientRect()
  menuStyle.value = {
    top: `${triggerRect.bottom + 6}px`,
    right: `${Math.max(8, window.innerWidth - triggerRect.right)}px`
  }

  await nextTick()
  const menuRect = menuRef.value?.getBoundingClientRect()
  if (menuRect && menuRect.bottom > window.innerHeight - 8) {
    menuStyle.value = {
      bottom: `${Math.max(8, window.innerHeight - triggerRect.top + 6)}px`,
      right: `${Math.max(8, window.innerWidth - triggerRect.right)}px`
    }
  }
}

async function filterMenu() {
  await nextTick()
  if (!menuRef.value || !access?.value) return
  const items = [...menuRef.value.querySelectorAll<HTMLElement>('button, a[href], [role="button"]')]
  items.forEach(item => {
    item.style.display = isSystemButtonAllowed(item, access.value) ? '' : 'none'
  })
}

async function toggleMenu() {
  open.value = !open.value
  if (open.value) {
    await filterMenu()
    await updatePosition()
  }
}

function closeMenu() {
  open.value = false
}

function handleDocumentPointerDown(event: PointerEvent) {
  const target = event.target as Node
  if (triggerRef.value?.contains(target) || menuRef.value?.contains(target)) return
  closeMenu()
}

function handleDocumentKeydown(event: KeyboardEvent) {
  if (event.key !== 'Escape' || !open.value) return
  closeMenu()
  triggerRef.value?.focus()
}

function handleMenuClick(event: MouseEvent) {
  const target = (event.target as HTMLElement).closest('button, a')
  if (!target || target.matches(':disabled, [aria-disabled="true"]')) return
  closeMenu()
}

onMounted(() => {
  document.addEventListener('pointerdown', handleDocumentPointerDown)
  document.addEventListener('keydown', handleDocumentKeydown)
  window.addEventListener('resize', updatePosition)
  window.addEventListener('scroll', updatePosition, true)
})

onUnmounted(() => {
  document.removeEventListener('pointerdown', handleDocumentPointerDown)
  document.removeEventListener('keydown', handleDocumentKeydown)
  window.removeEventListener('resize', updatePosition)
  window.removeEventListener('scroll', updatePosition, true)
})
</script>

<template>
  <span class="system-more-actions">
    <button v-if="hasVisibleItems"
            ref="trigger"
            :aria-expanded="open"
            :aria-label="label"
            :title="label"
            aria-haspopup="menu"
            class="system-more-actions__trigger"
            type="button"
            @click="toggleMenu"
    >
      ···
    </button>

    <Teleport to="body">
      <div
          v-if="open && hasVisibleItems"
          ref="menu"
          :aria-label="label"
          :style="menuStyle"
          class="system-more-actions__menu"
          role="menu"
          @click="handleMenuClick"
      >
        <slot/>
      </div>
    </Teleport>
  </span>
</template>

<style scoped>
.system-more-actions {
  display: inline-flex;
  flex: 0 0 auto;
  width: 32px;
  height: 30px;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 2;
}

.system-more-actions__trigger {
  width: 32px !important;
  min-width: 32px !important;
  height: 30px !important;
  min-height: 30px !important;
  padding: 0 !important;
  border: 1px solid rgba(148, 163, 184, 0.35) !important;
  border-radius: 8px !important;
  background: #f8fcff !important;
  color: #087ca6 !important;
  font-size: 14px !important;
  font-weight: 800;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(7, 136, 181, .12) !important;
}

.system-more-actions__trigger:hover,
.system-more-actions__trigger[aria-expanded='true'] {
  border-color: #0788b5 !important;
  background: #e8f8fd !important;
  color: #056b8c !important;
}

.system-more-actions__menu {
  position: fixed;
  z-index: 80;
  min-width: 136px;
  display: grid;
  gap: 2px;
  padding: 5px;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.16);
}

.system-more-actions__menu :deep(button),
.system-more-actions__menu :deep(a) {
  width: 100% !important;
  min-width: 126px !important;
  min-height: var(--system-control-height) !important;
  height: var(--system-control-height) !important;
  display: flex !important;
  align-items: center;
  justify-content: flex-start !important;
  padding: 0 10px !important;
  border: 0 !important;
  border-radius: 7px !important;
  background: transparent !important;
  color: #334155 !important;
  font-family: inherit;
  font-size: var(--system-control-font-size) !important;
  font-weight: 600;
  line-height: 1;
  text-align: left;
  text-decoration: none;
  white-space: nowrap;
  cursor: pointer;
}

.system-more-actions__menu :deep(button:hover:not(:disabled)),
.system-more-actions__menu :deep(a:hover) {
  background: #f1f5f9 !important;
  color: #0f172a !important;
}

.system-more-actions__menu :deep([class*='danger']) {
  color: #dc2626 !important;
}

.system-more-actions__menu :deep(button:disabled),
.system-more-actions__menu :deep([aria-disabled='true']) {
  color: #94a3b8 !important;
  cursor: not-allowed;
}

@media (prefers-reduced-motion: reduce) {
  .system-more-actions__trigger {
    transition: none;
  }
}
</style>

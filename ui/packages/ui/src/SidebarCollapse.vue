<script lang="ts" setup>
import {onBeforeUnmount} from 'vue'

defineProps<{ open: boolean }>()

const animations = new Map<HTMLElement, Animation>()

function cancel(element: Element) {
  const target = element as HTMLElement
  const animation = animations.get(target)
  if (animation) {
    animation.onfinish = null
    animation.cancel()
    animations.delete(target)
  }
}

function animate(element: Element, done: () => void, expanding: boolean) {
  const target = element as HTMLElement
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    target.style.height = ''
    target.style.opacity = ''
    done()
    return
  }
  const start = target.getBoundingClientRect().height
  const opacity = Number.parseFloat(getComputedStyle(target).opacity)
  const end = expanding ? target.scrollHeight : 0
  // 只在切换时测量端点，由浏览器推进高度动画，让后续菜单连续移动。
  const animation = target.animate([
    {height: `${start}px`, opacity},
    {height: `${end}px`, opacity: expanding ? 1 : 0.35}
  ], {duration: 180, easing: 'cubic-bezier(0.22, 1, 0.36, 1)', fill: 'both'})
  animations.set(target, animation)
  animation.onfinish = () => {
    done()
    cancel(target)
    target.style.height = ''
    target.style.opacity = ''
  }
}

function beforeEnter(element: Element) {
  const target = element as HTMLElement
  const animation = animations.get(target)
  const height = animation || target.style.height ? target.getBoundingClientRect().height : 0
  cancel(target)
  target.style.height = `${height}px`
  if (!target.style.opacity) {
    target.style.opacity = '0.35'
  }
}

function enter(element: Element, done: () => void) {
  animate(element, done, true)
}

function leave(element: Element, done: () => void) {
  animate(element, done, false)
}

function interrupted(element: Element) {
  const target = element as HTMLElement
  const height = target.getBoundingClientRect().height
  const opacity = getComputedStyle(target).opacity
  cancel(target)
  target.style.height = `${height}px`
  target.style.opacity = opacity
}

onBeforeUnmount(() => {
  for (const element of animations.keys()) {
    cancel(element)
  }
})
</script>

<template>
  <Transition :css="false" @enter="enter" @leave="leave" @before-enter="beforeEnter"
              @enter-cancelled="interrupted" @leave-cancelled="interrupted">
    <div v-show="open" :inert="!open" class="sidebar-collapse">
      <div class="sidebar-collapse__content">
        <slot/>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.sidebar-collapse {
  min-width: 0;
  overflow: hidden;
}

.sidebar-collapse__content {
  display: flow-root;
  min-width: 0;
}
</style>

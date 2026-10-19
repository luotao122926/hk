<script lang="ts" setup>
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue'

const model = defineModel<string>({required: true})
</script>

<template>
  <SystemBooleanSwitch v-model="model" active-label="启用" active-value="0" aria-label="状态"
                       inactive-label="停用" inactive-value="1"/>
</template>

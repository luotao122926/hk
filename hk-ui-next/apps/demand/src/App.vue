<script lang="ts" setup>
import {ServiceWorkspace, SystemPromptHost} from '@hk/ui'
import {getService, resolveGatewayUrl, runtimeEnv} from '@hk/config'

const service = getService('demand')
</script>

<template>
  <ServiceWorkspace
      :accent="service.accent"
      :description="service.description"
      :env-label="runtimeEnv.appEnv"
      :gateway-prefix="service.prefix"
      :gateway-url="resolveGatewayUrl(service.prefix)"
      :title="service.title"
  />
  <SystemPromptHost/>
</template>

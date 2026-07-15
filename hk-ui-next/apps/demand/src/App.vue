<script setup lang="ts">
import { ServiceWorkspace } from '@hk/ui'
import { getService, resolveGatewayUrl, runtimeEnv } from '@hk/config'

const service = getService('demand')
</script>

<template>
  <ServiceWorkspace
    :title="service.title"
    :description="service.description"
    :accent="service.accent"
    :gateway-url="resolveGatewayUrl(service.prefix)"
    :gateway-prefix="service.prefix"
    :env-label="runtimeEnv.appEnv"
  />
</template>

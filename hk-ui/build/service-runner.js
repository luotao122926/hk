'use strict'

const { spawn } = require('child_process')
const path = require('path')
const serviceManifest = require('../src/micro/service-manifest.json')

const command = process.argv[2]
const mode = process.argv[3] || 'localdev'
const serviceId = process.argv[4]

if (!command || !['serve', 'build'].includes(command)) {
  console.error('Usage: node build/service-runner.js <serve|build> <mode> <serviceId>')
  process.exit(1)
}

if (!serviceId || !serviceManifest[serviceId]) {
  console.error(`Unknown serviceId "${serviceId}". Available services: ${Object.keys(serviceManifest).join(', ')}`)
  process.exit(1)
}

const cliPath = require.resolve('@vue/cli-service/bin/vue-cli-service.js')
const child = spawn(
  process.execPath,
  [cliPath, command, '--mode', mode],
  {
    cwd: path.resolve(__dirname, '..'),
    env: {
      ...process.env,
      VUE_APP_MICRO_APP: serviceId,
      VUE_APP_MICRO_APP_TITLE: serviceManifest[serviceId].title
    },
    stdio: 'inherit'
  }
)

child.on('exit', code => {
  process.exit(code)
})

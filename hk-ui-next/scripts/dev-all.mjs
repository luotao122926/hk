import {spawn} from 'node:child_process'
import {existsSync} from 'node:fs'

const mode = process.argv[2] || 'local'
const isWindows = process.platform === 'win32'
const npmCommand = isWindows ? 'npm.cmd' : 'npm'
const npmExecPath = process.env.npm_execpath
const viteBin = isWindows ? 'node_modules/.bin/vite.cmd' : 'node_modules/.bin/vite'
const availableApps = [
    ['platform', '@hk/platform'],
    ['auth', '@hk/auth'],
    ['demand', '@hk/demand'],
    ['basic-data', '@hk/basic-data'],
    ['system', '@hk/system'],
    ['job', '@hk/job'],
    ['workflow', '@hk/workflow']
]
const requestedApps = new Set(process.argv.slice(3))
const selectedApps = requestedApps.size
    ? availableApps.filter(([name]) => requestedApps.has(name))
    : availableApps
const modeArgs = mode === 'local' ? [] : ['--', '--mode', mode]

if (requestedApps.size && selectedApps.length !== requestedApps.size) {
    const knownApps = new Set(availableApps.map(([name]) => name))
    const unknownApps = [...requestedApps].filter(name => !knownApps.has(name))
    console.error(`Unknown frontend app: ${unknownApps.join(', ')}`)
    process.exit(1)
}

// A workspace must have its package manifest. Some deployments only contain
// a prebuilt dist directory for an optional app (for example demand), so do
// not pass that directory to npm as a workspace.
const apps = selectedApps.filter(([name]) => {
    const manifest = `apps/${name}/package.json`
    if (!existsSync(manifest)) {
        console.warn(`[${name}] skipped: ${manifest} not found (frontend source is not installed)`)
        return false
    }
    return true
})

if (requestedApps.size && apps.length === 0) {
    console.error('No requested frontend app is available to start.')
    process.exit(1)
}

if (!existsSync(viteBin)) {
    console.error(`Missing Vite executable: ${viteBin}`)
    console.error('Please run `npm install` in hk-ui-next before starting the dev servers.')
    process.exit(1)
}

const children = apps.map(([name, workspace]) => {
    const npmArgs = ['run', 'dev', '--workspace', workspace, ...modeArgs]
    const command = npmExecPath ? process.execPath : npmCommand
    const commandArgs = npmExecPath ? [npmExecPath, ...npmArgs] : npmArgs
    const child = spawn(command, commandArgs, {
        cwd: process.cwd(),
        env: process.env,
        shell: isWindows && !npmExecPath,
        stdio: ['inherit', 'pipe', 'pipe']
    })

    child.stdout.on('data', data => process.stdout.write(`[${name}] ${data}`))
    child.stderr.on('data', data => process.stderr.write(`[${name}] ${data}`))
    child.on('error', error => {
        console.error(`[${name}] failed to start: ${error.message}`)
    })
    child.on('exit', code => {
        if (code && code !== 0) {
            console.error(`[${name}] exited with code ${code}`)
        }
    })

    return child
})

function shutdown() {
    for (const child of children) {
        if (!child.killed) {
            child.kill()
        }
    }
}

process.on('SIGINT', () => {
    shutdown()
    process.exit(0)
})

process.on('SIGTERM', () => {
    shutdown()
    process.exit(0)
})

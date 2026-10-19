import {spawnSync} from 'node:child_process'

const npmCli = process.env.npm_execpath
const command = npmCli ? process.execPath : process.platform === 'win32' ? 'npm.cmd' : 'npm'
const workspaces = [
    '@hk/platform',
    '@hk/auth',
    '@hk/demand',
    '@hk/basic-data',
    '@hk/system',
    '@hk/job',
    '@hk/workflow'
]

for (const workspace of workspaces) {
    const args = npmCli
        ? [npmCli, 'run', 'build', '--workspace', workspace]
        : ['run', 'build', '--workspace', workspace]
    const result = spawnSync(command, args, {
        cwd: process.cwd(),
        stdio: 'inherit'
    })

    if (result.error) {
        console.error(`Failed to build ${workspace}: ${result.error.message}`)
    }

    if (result.status !== 0) {
        process.exit(result.status || 1)
    }
}

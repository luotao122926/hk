import assert from 'node:assert/strict'
import {readFile} from 'node:fs/promises'
import {test} from 'node:test'
import ts from 'typescript'

// 使用真实公共请求实现，替换配置和界面依赖，验证服务端错误的链路编号。
const source = await readFile(new URL('../packages/core/src/request.ts', import.meta.url), 'utf8')
const dependencies = `
const runtimeEnv = {gatewayOrigin: 'http://localhost'};
const clearAuthSession = () => {};
const getAccessToken = () => '';
const getCurrentTenantId = () => '';
const getPermissionContext = () => ({});
const showError = () => {};
const createCurrentLoginRedirect = () => '';
const resolveListRequestSort = () => null;
`
const code = ts.transpileModule(source.replace(/^import .*\r?\n/gm, ''), {
    compilerOptions: {target: ts.ScriptTarget.ES2022, module: ts.ModuleKind.ESNext}
}).outputText
const {request, RequestError} = await import(`data:text/javascript;base64,${Buffer.from(dependencies + code).toString('base64')}`)

test('错误响应保留编号，成功响应仍然返回原始数据', async () => {
    const originalFetch = globalThis.fetch
    const traceId = 'a'.repeat(32)
    try {
        globalThis.fetch = async () => new Response(JSON.stringify({code: 500, msg: '保存失败'}), {
            headers: {'Content-Type': 'application/json', 'X-Trace-Id': traceId}
        })
        await assert.rejects(request({path: '/mps/save', showError: false}), error => {
            assert.ok(error instanceof RequestError)
            assert.equal(error.traceId, traceId)
            assert.match(error.message, /保存失败/)
            assert.ok(error.message.includes(traceId))
            return true
        })
        globalThis.fetch = async () => new Response(JSON.stringify({code: 200, data: 123}), {
            headers: {'Content-Type': 'application/json', 'X-Trace-Id': traceId}
        })
        assert.deepEqual(await request({path: '/mps/save'}), {code: 200, data: 123})
    } finally {
        globalThis.fetch = originalFetch
    }
})

test('解析失败保留编号，非法响应编号不进入错误提示', async () => {
    const originalFetch = globalThis.fetch
    try {
        globalThis.fetch = async () => new Response('{', {
            headers: {'Content-Type': 'application/json', 'X-Trace-Id': 'b'.repeat(32)}
        })
        await assert.rejects(request({path: '/system/test', showError: false}), error => {
            assert.equal(error.traceId, 'b'.repeat(32))
            assert.ok(error.cause instanceof Error)
            return true
        })
        globalThis.fetch = async () => new Response(JSON.stringify({code: 500, msg: '失败'}), {
            status: 500,
            headers: {'Content-Type': 'application/json', 'X-Trace-Id': 'invalid'}
        })
        await assert.rejects(request({path: '/system/test', showError: false}), error => {
            assert.equal(error.traceId, undefined)
            assert.equal(error.message, '失败')
            return true
        })
    } finally {
        globalThis.fetch = originalFetch
    }
})

import { queryRequest, request } from './request';
export function listCalculationRules(query) {
    return queryRequest(`/system/calculationRule/list`, query);
}
export function getCalculationRule(ruleId) {
    return request({ path: `/system/calculationRule/getInfo/${ruleId}` });
}
export function createCalculationRule(payload) {
    return request({ path: '/system/calculationRule/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateCalculationRule(payload) {
    return request({ path: '/system/calculationRule/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteCalculationRule(ruleId) {
    return request({ path: `/system/calculationRule/remove/${ruleId}`, method: 'DELETE' });
}
export function validateCalculationRule(payload) {
    return request({
        path: '/system/calculationRule/validate',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function testCalculationRule(payload) {
    return request({
        path: '/system/calculationRule/test',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function executeCalculationRule(ruleCode, input) {
    return request({
        path: `/system/calculationRule/execute/${encodeURIComponent(ruleCode)}`,
        method: 'POST',
        body: JSON.stringify({ input })
    });
}

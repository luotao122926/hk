import { request } from './request';
function buildCustomerQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listCustomers(query) {
    const queryString = buildCustomerQuery(query);
    return request({
        path: `/basic-data/customer/list${queryString ? `?${queryString}` : ''}`
    });
}
export function getCustomer(id) {
    return request({ path: `/basic-data/customer/getInfo/${id}` });
}
export function createCustomer(payload) {
    return request({ path: '/basic-data/customer/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateCustomer(payload) {
    return request({ path: '/basic-data/customer/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteCustomer(id) {
    return request({ path: `/basic-data/customer/remove/${id}`, method: 'DELETE' });
}

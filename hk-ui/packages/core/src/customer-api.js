import { request } from './request';
export function createEmptyCustomer() {
    return { customerCode: "", customerName: "", customerGrade: "", enabledFlag: "是", contactPhone: "", address: "", status: "0", createBy: "", createTime: null, updateBy: "", updateTime: null, remark: "" };
}
export function listCustomers(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return request({
        path: `/demand/customer/list?${params.toString()}`, showError: false
    });
}
export function getCustomer(id) {
    return request({ path: `/demand/customer/getInfo/${id}`, showError: false });
}
export function saveCustomer(row) {
    return request({ path: `/demand/customer/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false });
}
export function deleteCustomer(id) {
    return request({ path: `/demand/customer/remove/${id}`, method: 'DELETE', showError: false });
}
export function createCustomer(row) {
    return saveCustomer({ ...row, id: undefined });
}
export function updateCustomer(row) {
    return saveCustomer(row);
}

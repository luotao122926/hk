import { queryRequest, request } from './request';
import { getCommonApiOptions } from './common-option-api';
/** 分页获取客户名称与编码选项，选项值为客户编码。 */
export function listCustomerLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions('/basic-data/customer/labelValueOptions', pageNum);
}
export function createEmptyCustomer() {
    return {
        customerCode: "",
        customerName: "",
        customerGrade: "",
        customerWeight: 1,
        contactPhone: "",
        address: "",
        status: "0",
        createBy: "",
        createTime: null,
        updateBy: "",
        updateTime: null,
        remark: ""
    };
}
export function listCustomers(query) {
    return queryRequest(`/basic-data/customer/list`, query, { showError: false });
}
export function getCustomer(id) {
    return request({ path: `/basic-data/customer/getInfo/${id}`, showError: false });
}
export function saveCustomer(row) {
    return request({
        path: `/basic-data/customer/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    });
}
export function deleteCustomer(id) {
    return request({ path: `/basic-data/customer/remove/${id}`, method: 'DELETE', showError: false });
}
export function createCustomer(row) {
    return saveCustomer({ ...row, id: undefined });
}
export function updateCustomer(row) {
    return saveCustomer(row);
}

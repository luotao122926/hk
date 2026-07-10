import request from '@/utils/request'

export function listRole(query) {
  return request({
    url: '/hk-system/role/list',
    method: 'get',
    params: query
  })
}

export function getRole(roleId) {
  return request({
    url: '/hk-system/role/' + roleId,
    method: 'get'
  })
}

export function addRole(data) {
  return request({
    url: '/hk-system/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/hk-system/role',
    method: 'put',
    data
  })
}

export function dataScope(data) {
  return request({
    url: '/hk-system/role/dataScope',
    method: 'put',
    data
  })
}

export function changeRoleStatus(roleId, status) {
  return request({
    url: '/hk-system/role/changeStatus',
    method: 'put',
    data: {roleId, status}
  })
}

export function delRole(roleId) {
  return request({
    url: '/hk-system/role/' + roleId,
    method: 'delete'
  })
}

export function allocatedUserList(query) {
  return request({
    url: '/hk-system/role/authUser/allocatedList',
    method: 'get',
    params: query
  })
}

export function unallocatedUserList(query) {
  return request({
    url: '/hk-system/role/authUser/unallocatedList',
    method: 'get',
    params: query
  })
}

export function authUserCancel(data) {
  return request({
    url: '/hk-system/role/authUser/cancel',
    method: 'put',
    data
  })
}

export function authUserCancelAll(data) {
  return request({
    url: '/hk-system/role/authUser/cancelAll',
    method: 'put',
    params: data
  })
}

export function authUserSelectAll(data) {
  return request({
    url: '/hk-system/role/authUser/selectAll',
    method: 'put',
    params: data
  })
}

export function deptTreeSelect(roleId) {
  return request({
    url: '/hk-system/role/deptTree/' + roleId,
    method: 'get'
  })
}

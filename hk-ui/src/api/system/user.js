import request from '@/utils/request'
import {parseStrEmpty} from '@/utils/hk'

export function listUser(query) {
  return request({
    url: '/hk-system/user/list',
    method: 'get',
    params: query
  })
}

export function getUser(userId) {
  return request({
    url: '/hk-system/user/' + parseStrEmpty(userId),
    method: 'get'
  })
}

export function addUser(data) {
  return request({
    url: '/hk-system/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/hk-system/user',
    method: 'put',
    data
  })
}

export function delUser(userId) {
  return request({
    url: '/hk-system/user/' + userId,
    method: 'delete'
  })
}

export function resetUserPwd(userId, password) {
  return request({
    url: '/hk-system/user/resetPwd',
    method: 'put',
    data: {userId, password}
  })
}

export function changeUserStatus(userId, status) {
  return request({
    url: '/hk-system/user/changeStatus',
    method: 'put',
    data: {userId, status}
  })
}

export function getUserProfile() {
  return request({
    url: '/hk-system/user/profile',
    method: 'get'
  })
}

export function updateUserProfile(data) {
  return request({
    url: '/hk-system/user/profile',
    method: 'put',
    data
  })
}

export function updateUserPwd(oldPassword, newPassword) {
  return request({
    url: '/hk-system/user/profile/updatePwd',
    method: 'put',
    data: {oldPassword, newPassword}
  })
}

export function uploadAvatar(data) {
  return request({
    url: '/hk-system/user/profile/avatar',
    method: 'post',
    headers: {'Content-Type': 'application/x-www-form-urlencoded'},
    data
  })
}

export function getAuthRole(userId) {
  return request({
    url: '/hk-system/user/authRole/' + userId,
    method: 'get'
  })
}

export function updateAuthRole(data) {
  return request({
    url: '/hk-system/user/authRole',
    method: 'put',
    params: data
  })
}

export function deptTreeSelect() {
  return request({
    url: '/hk-system/user/deptTree',
    method: 'get'
  })
}

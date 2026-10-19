import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface UserListQuery {
    pageNum?: number
    pageSize?: number
    userName?: string
    phonenumber?: string
    status?: string
}

export interface UserRow extends SystemAuditFields {
    userId: number | string
    userName: string
    userType?: '00' | '01'
    nickName?: string
    email?: string
    phonenumber?: string
    sex?: string
    status?: string
    loginIp?: string
    loginDate?: string
    pwdUpdateDate?: string
    remark?: string
    createTime?: string
    deptId?: number | string
    dept?: {
        deptName?: string
    }
}

export interface ProfileUser extends UserRow {
    avatar?: string
    dept?: {
        deptName?: string
    }
}

export interface RoleOption {
    roleId: number | string
    roleName: string
    roleKey?: string
    status?: number | string
    flag?: boolean
    createTime?: string
}

export interface PostOption {
    postId: number | string
    postName: string
    status?: number | string
}

export interface DeptNode {
    id: number | string
    label: string
    disabled?: boolean
    children?: DeptNode[]
}

export interface UserListResponse {
    total: number
    rows: UserRow[]
}

export interface UserFormPayload {
    userId?: number | string
    deptId?: number | string
    userName?: string
    userType?: '00' | '01'
    nickName?: string
    password?: string
    phonenumber?: string
    email?: string
    sex?: string
    status?: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    loginIp?: string
    loginDate?: string
    dept?: {
        deptName?: string
    }
    postIds?: Array<number | string>
    roleIds?: Array<number | string>
}

export interface UserFormResponse {
    data?: UserFormPayload
    posts?: PostOption[]
    roles?: RoleOption[]
    postIds?: Array<number | string>
    roleIds?: Array<number | string>
}

export interface DeptTreeResponse {
    data: DeptNode[]
}

export interface AuthRoleResponse {
    user: UserFormPayload
    roles: RoleOption[]
}

export interface UserProfileResponse {
    data: ProfileUser
    roleGroup?: string
    postGroup?: string
}

function toQueryString(query: UserListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listUsers(query: UserListQuery) {
    const queryString = toQueryString(query)
    return request<UserListResponse>({
        path: `/system/user/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function changeUserStatus(userId: string | number, status: string) {
    return request<unknown>({
        path: '/system/user/changeStatus',
        method: 'PUT',
        body: JSON.stringify({userId, status})
    })
}

export function getUserForm(userId?: string | number) {
    const path = userId !== undefined && userId !== null && userId !== ''
        ? `/system/user/${userId}`
        : '/system/user/'
    return request<UserFormResponse>({
        path,
        method: 'GET'
    })
}

export function createUser(payload: UserFormPayload) {
    return request<unknown>({
        path: '/system/user/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateUser(payload: UserFormPayload) {
    const {password, ...profile} = payload
    return request<unknown>({
        path: '/system/user/edit',
        method: 'PUT',
        body: JSON.stringify(profile)
    })
}

export function deleteUser(userId: string | number) {
    return request<unknown>({
        path: `/system/user/remove/${userId}`,
        method: 'DELETE'
    })
}

export function listDeptTree() {
    return request<DeptTreeResponse>({
        path: '/system/user/deptTree',
        method: 'GET'
    })
}

export function resetUserPassword(userId: string | number, password: string) {
    return request<unknown>({
        path: '/system/user/resetPwd',
        method: 'PUT',
        body: JSON.stringify({userId, password})
    })
}

export function getUserAuthRoles(userId: string | number) {
    return request<AuthRoleResponse>({
        path: `/system/user/authRole/${userId}`,
        method: 'GET'
    })
}

export function updateUserAuthRoles(userId: string | number, roleIds: Array<string | number>) {
    const params = new URLSearchParams()
    params.set('userId', String(userId))
    params.set('roleIds', roleIds.join(','))
    return request<unknown>({
        path: `/system/user/insertAuthRole?${params.toString()}`,
        method: 'PUT'
    })
}

export function getCurrentUserProfile() {
    return request<UserProfileResponse>({
        path: '/system/user/profile/profile',
        method: 'GET'
    })
}

export function updateCurrentUserProfile(payload: Pick<UserFormPayload, 'nickName' | 'phonenumber' | 'email' | 'sex'>) {
    return request<unknown>({
        path: '/system/user/profile/updateProfile',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function updateCurrentUserPassword(oldPassword: string, newPassword: string) {
    return request<unknown>({
        path: '/system/user/profile/updatePwd',
        method: 'PUT',
        body: JSON.stringify({oldPassword, newPassword})
    })
}

export function uploadCurrentUserAvatar(file: File | Blob, fileName = 'avatar.png') {
    const formData = new FormData()
    formData.append('avatarfile', file, fileName)
    return request<{ imgUrl?: string }>({
        path: '/system/user/profile/avatar',
        method: 'POST',
        body: formData
    })
}

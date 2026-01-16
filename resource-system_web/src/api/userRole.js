import request from '@/utils/request'

export function getUserRoles(userId) {
  return request({
    url: `/user-roles/user/${userId}`,
    method: 'get'
  })
}

export function getUserRoleIds(userId) {
  return request({
    url: `/user-roles/user/${userId}/ids`,
    method: 'get'
  })
}

export function assignUserRoles(userId, roleIds) {
  return request({
    url: `/user-roles/user/${userId}`,
    method: 'put',
    data: roleIds
  })
}

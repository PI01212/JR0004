import request from '@/utils/request'

// 获取企业列表
export function getCompanyList(data) {
  return request({
    url: '/company/list',
    method: 'post',
    data
  })
}

// 新增企业
export function addCompany(data) {
  return request({
    url: '/company/add',
    method: 'post',
    data
  })
}

// 更新企业
export function updateCompany(data) {
  return request({
    url: '/company/update',
    method: 'put',
    data
  })
}

// 删除企业（批量）
export function deleteCompanies(ids) {
  return request({
    url: '/company/delete',
    method: 'delete',
    data: ids
  })
}

export function getSimpleCompanyList() {
  return request({
    url: '/company/list-simple',
    method: 'get'
  })
}

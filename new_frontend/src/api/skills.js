import request from '@/utils/request'

export function getSkillsList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/skills/getSkillsList',
        method: 'post',
        data: params
    })
}

export function getReportInfo() {
    return request({
        url: '/skills/getReportInfo',
        method: 'get'
    })
}

export function addSkill(data) {
  return request({
    url: '/skills/add',
    method: 'post',
    data
  })
}

export function updateSkill(data) {
  return request({
    url: '/skills/update',
    method: 'put',
    data
  })
}

export function deleteSkills(ids) {
  return request({
    url: '/skills/delete',
    method: 'delete',
    data: ids
  })
}
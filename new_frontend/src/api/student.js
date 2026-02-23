import request from '@/utils/request'

export function getStuList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/student/getStuList',
        method: 'post',
        data: params
    })
}
/**
 * 添加学生
 * @param {Object} data 学生信息
 */
export function addStudent(data) {
  return request({
    url: '/student/add',
    method: 'post',
    data
  })
}

/**
 * 更新学生信息
 * @param {Object} data 更新后的学生数据（需包含 id）
 */
export function updateStudent(data) {
  return request({
    url: '/student/update',
    method: 'put',
    data
  })
}

/**
 * 批量删除学生（支持单个或多个 ID）
 * @param {Array<number>} ids 学生 ID 数组
 */
export function deleteStudent(ids) {
  return request({
    url: '/student/delete',
    method: 'delete',
    data: ids // 后端需支持接收 JSON 数组
  })
}
export function getSimpleStudentList() {
  return request({
    url: '/student/list-simple',
    method: 'get'
  })
}

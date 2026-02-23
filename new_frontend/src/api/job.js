import request from '@/utils/request'

export function getJobPostingList(data) {
  return request({
    url: '/job/list',
    method: 'post',
    data
  })
}

export function addJobPosting(data) {
  return request({
    url: '/job/add',
    method: 'post',
    data
  })
}

export function updateJobPosting(data) {
  return request({
    url: '/job/update',
    method: 'put',
    data
  })
}

export function deleteJobPostings(ids) {
  return request({
    url: '/job/delete',
    method: 'delete',
    data: ids
  })
}

export function recommendCompaniesByStudentId(studentId) {
  return request({
    url: `/job/recommend/companies/${studentId}`,
    method: 'get'
  })
}
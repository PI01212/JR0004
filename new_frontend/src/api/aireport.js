import request from '@/utils/request'

// 生成报告 POST 请求
export function generateReport(data) {
    return request({
        url: '/report/generate',
        method: 'post',
        data: data,
        timeout: 120000
    })
}
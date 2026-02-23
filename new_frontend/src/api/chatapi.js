
import axios from 'axios'

// 配置axios基础URL - 包含上下文路径 /api
const API_BASE_URL = 'http://localhost:9092/api'

/**
 * 使用 SSE 方式调用聊天接口
 */
export function chatWithSSE(memoryId, message, onMessage, onError, onClose) {
    // 构建URL参数
    const params = new URLSearchParams({
        memoryId: memoryId.toString(),
        message: message
    })

    // 正确的 URL：http://localhost:9092/api/ai/chat
    const eventSource = new EventSource(`${API_BASE_URL}/ai/chat?${params}`)

    eventSource.onmessage = function(event) {
        try {
            const data = event.data
            console.log('收到 SSE 消息:', data)

            if (data === '[DONE]') {
                console.log('SSE 流结束')
                eventSource.close()
                onClose && onClose()
                return
            }

            if (data && data.trim() !== '' && data !== '[DONE]') {
                onMessage(data)
            }
        } catch (error) {
            console.error('解析消息失败:', error)
            onError && onError(error)
        }
    }

    eventSource.onerror = function(error) {
        console.log('SSE 连接状态:', eventSource.readyState)

        if (eventSource.readyState === EventSource.CLOSED) {
            console.log('SSE 连接正常结束')
            onClose && onClose()
        } else {
            console.error('SSE 连接错误:', error)
            onError && onError(error)
            eventSource.close()
        }
    }

    return eventSource
}

/**
 * 使用普通 HTTP 请求
 */
export async function chatWithHTTP(memoryId, message) {
    try {
        const response = await axios.post(`${API_BASE_URL}/ai/chat`, null, {
            params: { message },
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        })
        return response.data
    } catch (error) {
        console.error('HTTP 聊天请求失败:', error)
        throw error
    }
}

/**
 * 检查后端服务是否可用
 */
export async function checkServiceHealth() {
    try {
        const response = await axios.get(`${API_BASE_URL}/ai/health`, {
            timeout: 5000
        })
        return response.status === 200
    } catch (error) {
        console.error('服务健康检查失败:', error)
        return false
    }
}

/**
 * 测试所有接口连接
 */
export async function testAllEndpoints() {
    const endpoints = [
        '/ai/health',
        '/ai/test',
        '/ai/chat?memoryId=123&message=test'
    ]

    for (const endpoint of endpoints) {
        try {
            const response = await fetch(`${API_BASE_URL}${endpoint}`)
            console.log(`✅ ${endpoint}: ${response.status}`)
        } catch (error) {
            console.log(`❌ ${endpoint}: ${error.message}`)
        }
    }
}
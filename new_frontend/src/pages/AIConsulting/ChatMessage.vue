<template>
  <div class="chat-message" :class="{ 'user-message': isUser, 'ai-message': !isUser }">
    <div class="message-avatar">
      <div class="avatar" :class="{ 'user-avatar': isUser, 'ai-avatar': !isUser }">
        {{ isUser ? '我' : 'AI' }}
      </div>
    </div>
    <div class="message-content">
      <div class="message-bubble">
        <!-- 用户消息使用普通文本 -->
        <pre v-if="isUser" class="message-text">{{ message }}</pre>
        <!-- AI回复使用Markdown渲染 -->
        <div v-else class="message-markdown" v-html="renderedMessage"></div>
      </div>
      <div class="message-time">{{ formatTime(timestamp) }}</div>
    </div>
  </div>
</template>

<script>
import { formatTime } from '@/utils/index.js'
import { marked } from 'marked'

// 简化 marked 配置
marked.setOptions({
  breaks: true,      // 将 \n 转换为 <br>
  gfm: true,         // 启用 GitHub Flavored Markdown
  headerIds: false,  // 不生成标题ID
  sanitize: false,   // 不清理HTML
  smartLists: true,  // 使用智能列表行为
})

export default {
  name: 'ChatMessage',
  props: {
    message: {
      type: String,
      required: true
    },
    isUser: {
      type: Boolean,
      default: false
    },
    timestamp: {
      type: Date,
      default: () => new Date()
    }
  },
  computed: {
    renderedMessage() {
      if (this.isUser) {
        return this.message
      }
      
      try {
        if (!this.message || typeof this.message !== 'string') {
          return this.message || ''
        }
        
        // 简单的预处理 - 专注于回车处理和符号清理
        const processedMessage = this.cleanAndFormatMessage(this.message)
        const html = marked.parse(processedMessage)
        return html
        
      } catch (error) {
        console.error('Markdown渲染错误:', error)
        return this.message || ''
      }
    }
  },
  methods: {
    formatTime,
    
    // 专注于回车处理和符号清理
    cleanAndFormatMessage(text) {
      if (!text) return ''
      
      let cleaned = text
      
      // 1. 移除开头的 "AI 开始思考..." 提示
      cleaned = cleaned.replace(/^AI 开始思考[：:]\s*/, '')
      
      // 2. 修复标点符号后的回车
      cleaned = cleaned
        // 在中文标点后添加换行
        .replace(/([。！？])([^」）】』〕〉》」〕】〕〕])/g, '$1\n$2')
        // 在段落分隔符后添加换行
        .replace(/(---|\*\*\*)(\S)/g, '$1\n$2')
        
      // 3. 修复列表格式
      cleaned = cleaned
        // 修复数字列表
        .replace(/(\d+)\.\s*\*\*/g, '$1. **')
        // 确保列表项有换行
        .replace(/(\d+\.)\s*/g, '\n$1 ')
        .replace(/(^|\n)([•·\-])\s*/g, '$1$2 ')
        
      // 4. 修复引用块格式
      cleaned = cleaned
        .replace(/>\s*\*\*/g, '> **')
        .replace(/\*\*\s*</g, '** <')
        
      // 5. 清理多余的空格和空行
      cleaned = cleaned
        .replace(/\s+([。！？])/g, '$1')  // 移除标点前的空格
        .replace(/([。！？])\s+/g, '$1\n') // 标点后换行
        .replace(/\n{3,}/g, '\n\n')       // 最多两个连续空行
        .replace(/^\s+|\s+$/g, '')        // 移除首尾空格
        
      // 6. 修复不完整的粗体标记
      cleaned = cleaned
        .replace(/\*\*(.*?)(\n|$)/g, (match, content, end) => {
          // 如果粗体标记没有闭合，尝试修复
          if (!match.includes('**', 2)) {
            return `**${content}**${end === '\n' ? '\n' : ''}`
          }
          return match
        })
        
      return cleaned.trim()
    }
  }
}
</script>

<style scoped>
.chat-message {
  display: flex;
  margin-bottom: 20px;
  padding: 0 20px;
}

.user-message {
  justify-content: flex-end;
}

.user-message .message-avatar {
  order: 2;
}

.user-message .message-content {
  order: 1;
}

.ai-message {
  justify-content: flex-start;
}

.message-avatar {
  display: flex;
  align-items: flex-start;
  margin: 0 10px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  color: white;
}

.user-avatar {
  background-color: #007bff;
}

.ai-avatar {
  background-color: #6c757d;
}

.message-content {
  max-width: 70%;
  min-width: 100px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 18px;
  position: relative;
  word-wrap: break-word;
  word-break: break-word;
}

.user-message .message-bubble {
  background-color: #007bff;
  color: white;
  border-bottom-right-radius: 4px;
}

.ai-message .message-bubble {
  background-color: #f1f3f4;
  color: #333;
  border-bottom-left-radius: 4px;
}

.message-text {
  font-family: inherit;
  font-size: 14px;
  line-height: 1.4;
  white-space: pre-wrap;
  margin: 0;
}

.message-markdown {
  font-family: inherit;
}

.message-time {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
  padding: 0 4px;
}

.user-message .message-time {
  text-align: right;
}

.ai-message .message-time {
  text-align: left;
}

@media (max-width: 768px) {
  .message-content {
    max-width: 85%;
  }
  
  .chat-message {
    padding: 0 10px;
  }
}
</style>
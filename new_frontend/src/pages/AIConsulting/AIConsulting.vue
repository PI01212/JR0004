<template>
  <div class="app">
    <!-- 头部标题 -->
    <div class="app-header">
      <h1 class="app-title">AI 智能就业指导助手</h1>
      <div class="app-subtitle">基于AI的高校大学生技能评估与就业指导系统</div>
    </div>

    <!-- 聊天区域 -->
    <div class="chat-container">
      <!-- 消息列表 -->
      <div class="messages-container" ref="messagesContainer">
        <div v-if="messages.length === 0" class="welcome-message">
          <div class="welcome-content">
            <div class="welcome-icon">🎓</div>
            <h2>欢迎使用 AI 智能就业指导助手</h2>
            <p>我可以帮助您：</p>
            <ul>
              <li>技能评估与职业规划建议</li>
              <li>求职面试技巧与模拟练习</li>
              <li>行业趋势分析与就业指导</li>
              <li>简历优化与求职策略</li>
              <li>职业发展路径规划</li>
            </ul>
            <p>请随时向我提问，我将为您提供专业的就业指导服务！</p>
          </div>
        </div>

        <!-- 历史消息 -->
        <ChatMessage
          v-for="message in messages"
          :key="message.id"
          :message="message.content"
          :is-user="message.isUser"
          :timestamp="message.timestamp"
        />

        <!-- AI 正在回复的消息 -->
        <div v-if="isAiTyping" class="chat-message ai-message">
          <div class="message-avatar">
            <div class="avatar ai-avatar">AI</div>
          </div>
          <div class="message-content">
            <div class="message-bubble">
              <div class="ai-typing-content">
                <div class="ai-response-text message-markdown" v-html="currentAiResponseRendered"></div>
                <LoadingDots v-if="isStreaming" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入框 -->
      <ChatInput
        :disabled="isAiTyping"
        @send-message="sendMessage"
        placeholder="请输入您的就业指导相关问题..."
      />
    </div>

    <!-- 连接状态提示 -->
    <div v-if="connectionError" class="connection-error">
      <div class="error-content">
        <span class="error-icon">⚠️</span>
        <span>连接服务器失败，请检查系统服务是否启动</span>
      </div>
    </div>
  </div>
</template>

<script>
import ChatMessage from '@/pages/AIConsulting/ChatMessage.vue'
import ChatInput from '@/pages/AIConsulting/ChatInput.vue'
import LoadingDots from '@/pages/AIConsulting/LoadingDots.vue'
import { chatWithSSE } from '@/api/chatapi.js'
import { generateMemoryId } from '@/utils/index.js'
import { marked } from 'marked'

export default {
  name: 'App',
  components: {
    ChatMessage,
    ChatInput,
    LoadingDots
  },
  data() {
    return {
      messages: [],
      memoryId: null,
      isAiTyping: false,
      isStreaming: false,
      currentAiResponse: '',
      currentEventSource: null,
      connectionError: false
    }
  },
  computed: {
    currentAiResponseRendered() {
      if (!this.currentAiResponse) return ''
      // 配置marked选项
      marked.setOptions({
        breaks: true, // 支持换行
        gfm: true, // 支持GitHub风格的Markdown
        sanitize: false, // 不过滤HTML（根据需要可以开启）
        highlight: function(code, lang) {
          // 可以在这里添加代码高亮功能
          return code
        }
      })
      return marked(this.currentAiResponse)
    }
  },
  methods: {
    sendMessage(message) {
      // 添加用户消息
      this.addMessage(message, true)

      // 开始AI回复
      this.startAiResponse(message)
    },

    addMessage(content, isUser = false) {
      const message = {
        id: Date.now() + Math.random(),
        content,
        isUser,
        timestamp: new Date()
      }
      this.messages.push(message)
      this.scrollToBottom()
    },

    startAiResponse(userMessage) {
      this.isAiTyping = true
      this.isStreaming = true
      this.currentAiResponse = ''
      this.connectionError = false

      // 关闭之前的连接
      if (this.currentEventSource) {
        this.currentEventSource.close()
      }

      // 开始SSE连接
      this.currentEventSource = chatWithSSE(
        this.memoryId,
        userMessage,
        this.handleAiMessage,
        this.handleAiError,
        this.handleAiClose
      )
    },

    handleAiMessage(data) {
      console.log('📥 收到AI消息:', data)
      this.currentAiResponse += data
      this.scrollToBottom()
    },

    handleAiError(error) {
      console.error('AI 回复出错:', error)
      this.connectionError = true
      
      // 如果已经有部分内容，仍然完成回复
      if (this.currentAiResponse.trim()) {
        this.finishAiResponse()
      } else {
        this.isAiTyping = false
        this.isStreaming = false
      }

      setTimeout(() => {
        this.connectionError = false
      }, 5000)
    },

    handleAiClose() {
      console.log('🔚 SSE连接关闭，当前内容长度:', this.currentAiResponse.length)
      this.finishAiResponse()
    },

    finishAiResponse() {
      this.isStreaming = false

      // 如果有内容，添加到消息列表
      if (this.currentAiResponse.trim()) {
        // 检查内容是否完整，如果不完整可以添加提示
        let finalMessage = this.currentAiResponse.trim()
        if (this.isIncompleteResponse(finalMessage)) {
          finalMessage += '\n\n---\n*回复似乎不完整，请尝试重新提问*'
        }
        this.addMessage(finalMessage, false)
      } else {
        // 如果没有内容，添加错误提示
        this.addMessage('抱歉，AI回复出现了问题，请稍后重试。', false)
      }

      // 重置状态
      this.isAiTyping = false
      this.currentAiResponse = ''

      // 关闭连接
      if (this.currentEventSource) {
        this.currentEventSource.close()
        this.currentEventSource = null
      }
    },

    // 检查回复是否完整
    isIncompleteResponse(text) {
      const incompleteSigns = [
        text.includes('####') && text.split('####').length < 3, // 有标题但内容很少
        text.length < 200, // 内容过短
        text.includes('---') && !text.includes('[DONE]'), // 有分隔线但未完成
        text.includes('学习内容包括：') && !text.includes('项目建议：') // 内容被截断
      ]
      return incompleteSigns.some(sign => sign)
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    },

    initializeChat() {
      this.memoryId = generateMemoryId()
      console.log('聊天室ID:', this.memoryId)
    }
  },

  mounted() {
    this.initializeChat()
  },

  beforeUnmount() {
    // 组件销毁前关闭连接
    if (this.currentEventSource) {
      this.currentEventSource.close()
    }
  }
}
</script>

<style scoped>
.app {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.app-header {
  background-color: rgba(255, 255, 255, 0.95);
  padding: 20px;
  border-bottom: 1px solid #e1e5e9;
  text-align: center;
  backdrop-filter: blur(10px);
}

.app-title {
  font-size: 24px;
  font-weight: bold;
  color: #2d3748;
  margin: 0;
}

.app-subtitle {
  font-size: 14px;
  color: #4a5568;
  margin-top: 5px;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: rgba(255, 255, 255, 0.9);
  margin: 0 20px 20px 20px;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.welcome-message {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.welcome-content {
  text-align: center;
  max-width: 500px;
  color: #4a5568;
}

.welcome-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.welcome-content h2 {
  font-size: 24px;
  margin-bottom: 15px;
  color: #2d3748;
  font-weight: 600;
}

.welcome-content p {
  margin-bottom: 10px;
  line-height: 1.6;
  font-size: 16px;
}

.welcome-content ul {
  text-align: left;
  margin: 20px 0;
  font-size: 15px;
}

.welcome-content li {
  margin-bottom: 8px;
  line-height: 1.5;
}

/* AI 正在回复时的消息样式 */
.chat-message {
  display: flex;
  margin-bottom: 20px;
  padding: 0 20px;
}

.ai-message {
  justify-content: flex-start;
  flex-direction: row;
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

.ai-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  background: linear-gradient(135deg, #fafafa 0%, #f3f3f3 100%);
  color: white;
  border-bottom-left-radius: 4px;
}

.ai-typing-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.ai-response-text {
  font-size: 14px;
  line-height: 1.5;
}

/* AI实时回复的Markdown样式 */
.ai-response-text.message-markdown h1,
.ai-response-text.message-markdown h2,
.ai-response-text.message-markdown h3,
.ai-response-text.message-markdown h4,
.ai-response-text.message-markdown h5,
.ai-response-text.message-markdown h6 {
  margin: 0.5em 0;
  font-weight: bold;
  color: white;
}

.ai-response-text.message-markdown h1 { font-size: 1.5em; }
.ai-response-text.message-markdown h2 { font-size: 1.3em; }
.ai-response-text.message-markdown h3 { font-size: 1.2em; }
.ai-response-text.message-markdown h4 { font-size: 1.1em; }
.ai-response-text.message-markdown h5 { font-size: 1em; }
.ai-response-text.message-markdown h6 { font-size: 0.9em; }

.ai-response-text.message-markdown p {
  margin: 0.5em 0;
  color: white;
}

.ai-response-text.message-markdown ul,
.ai-response-text.message-markdown ol {
  margin: 0.5em 0;
  padding-left: 1.5em;
  color: white;
}

.ai-response-text.message-markdown li {
  margin: 0.2em 0;
  color: white;
}

.ai-response-text.message-markdown code {
  background-color: rgba(255, 255, 255, 0.2);
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.9em;
  color: white;
}

.ai-response-text.message-markdown pre {
  background-color: rgba(255, 255, 255, 0.1);
  padding: 1em;
  border-radius: 5px;
  overflow-x: auto;
  margin: 0.5em 0;
}

.ai-response-text.message-markdown pre code {
  background-color: transparent;
  padding: 0;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 0.9em;
  color: white;
}

.ai-response-text.message-markdown blockquote {
  border-left: 4px solid rgba(255, 255, 255, 0.5);
  padding-left: 1em;
  margin: 0.5em 0;
  font-style: italic;
  color: rgba(255, 255, 255, 0.8);
}

.ai-response-text.message-markdown a {
  color: #a3e635;
  text-decoration: underline;
}

.ai-response-text.message-markdown table {
  border-collapse: collapse;
  width: 100%;
  margin: 0.5em 0;
}

.ai-response-text.message-markdown th,
.ai-response-text.message-markdown td {
  border: 1px solid rgba(255, 255, 255, 0.3);
  padding: 0.5em;
  text-align: left;
  color: white;
}

.ai-response-text.message-markdown th {
  background-color: rgba(255, 255, 255, 0.2);
  font-weight: bold;
}

.ai-response-text.message-markdown hr {
  border: none;
  border-top: 1px solid rgba(255, 255, 255, 0.3);
  margin: 1em 0;
}

.connection-error {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  background-color: #ff4444;
  color: white;
  padding: 10px 20px;
  border-radius: 5px;
  z-index: 1000;
  animation: slideDown 0.3s ease-out;
}

.error-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.error-icon {
  font-size: 16px;
}

@keyframes slideDown {
  from {
    transform: translateX(-50%) translateY(-100%);
    opacity: 0;
  }
  to {
    transform: translateX(-50%) translateY(0);
    opacity: 1;
  }
}

/* 滚动条样式 */
.messages-container::-webkit-scrollbar {
  width: 6px;
}

.messages-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
}

@media (max-width: 768px) {
  .app-header {
    padding: 15px;
  }

  .app-title {
    font-size: 20px;
  }

  .chat-container {
    margin: 0 10px 10px 10px;
  }

  .messages-container {
    padding: 15px;
  }

  .welcome-content {
    padding: 0 10px;
  }

  .message-content {
    max-width: 85%;
  }

  .chat-message {
    padding: 0 10px;
  }
}
</style>
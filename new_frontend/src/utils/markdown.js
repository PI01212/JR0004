import { marked } from 'marked'

// marked v16 使用新的配置方式
marked.use({
  breaks: true,
  gfm: true,
})

export const renderMarkdown = (text) => {
  if (!text || typeof text !== 'string') return ''
  
  try {
    const cleanText = text.trim()
    if (!cleanText) return ''
    
    // 使用 marked 解析
    const rendered = marked.parse(cleanText, {
      breaks: true,
      gfm: true,
    })
    console.log('Markdown 渲染结果:', rendered)
    
    return rendered
  } catch (error) {
    console.error('Markdown 渲染错误:', error)
    return text
  }
}

export default marked
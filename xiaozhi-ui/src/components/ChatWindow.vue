<template>
  <div class="app-layout">
    <div class="sidebar">
      <div class="logo-section">
        <img src="@/assets/logo.png" alt="小智助手" width="160" height="160" />
        <span class="logo-text">小智助手（医疗版）</span>
      </div>
      <el-button class="new-chat-button" @click="newChat">
        <i class="fa-solid fa-plus"></i>
        &nbsp;新会话
      </el-button>
    </div>
    <div class="main-content">
      <div class="chat-container">
        <div class="message-list" ref="messaggListRef">
          <div v-for="(message, index) in messages" :key="index" :class="message.isUser ? 'message user-message' : 'message bot-message'
            ">
            <!-- 会话图标 -->
            <i :class="message.isUser
              ? 'fa-solid fa-user message-icon'
              : 'fa-solid fa-robot message-icon'
              "></i>
            <!-- 会话内容 -->
            <span class="message-content">
              <span v-if="message.isUser">{{ message.content }}</span>
              <span v-else v-html="renderMarkdown(message.content)"></span>
              <span class="loading-dots" v-if="message.isThinking || message.isTyping">
                <span class="dot"></span>
                <span class="dot"></span>
              </span>
            </span>
          </div>
        </div>
        <div class="input-container">
          <el-input v-model="inputMessage" placeholder="请输入消息" @keyup.enter="sendMessage"></el-input>
          <el-button @click="sendMessage" :disabled="isSending" type="primary">发送</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import axios from 'axios'
import { v4 as uuidv4 } from 'uuid'
import MarkdownIt from 'markdown-it'
const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return '<pre class="hljs"><code>' +
          hljs.highlight(lang, str, true).value +
          '</code></pre>';
      } catch (__) { }
    }
    return '<pre class="hljs"><code>' + md.utils.escapeHtml(str) + '</code></pre>';
  }
})
const messaggListRef = ref()
const isSending = ref(false)
const uuid = ref()
const inputMessage = ref('')
const messages = ref([])

onMounted(() => {
  initUUID()
  // 移除 setInterval，改用手动滚动
  watch(messages, () => scrollToBottom(), { deep: true })
  hello()
})

const scrollToBottom = () => {
  if (messaggListRef.value) {
    messaggListRef.value.scrollTop = messaggListRef.value.scrollHeight
  }
}

const hello = () => {
  sendRequest('你好')
}

const sendMessage = () => {
  if (inputMessage.value.trim()) {
    sendRequest(inputMessage.value.trim())
    inputMessage.value = ''
  }
}

const sendRequest = (message) => {
  isSending.value = true
  const userMsg = {
    isUser: true,
    content: message,
    isTyping: false,
    isThinking: false,
  }
  //第一条默认发送的用户消息”你好“不放入会话列表
  if (messages.value.length > 0) {
    messages.value.push(userMsg)
  }


  // 添加机器人加载消息
  const botMsg = {
    isUser: false,
    content: '', // 增量填充
    isTyping: true, // 显示加载动画
    isThinking: false,
  }
  messages.value.push(botMsg)
  const lastMsg = messages.value[messages.value.length - 1]
  scrollToBottom()

  axios
    .post(
      '/api/xiaozhi/chat',
      { memoryId: uuid.value, message },
      {
        responseType: 'text', // 必须为合法值 "text"
        onDownloadProgress: (e) => {
          const fullText = e.event.target.responseText
          lastMsg.content = fullText
          scrollToBottom()
        }
      }
    )
    .then(() => {
      // 流结束后隐藏加载动画
      messages.value.at(-1).isTyping = false
      isSending.value = false
    })
    .catch((error) => {
      console.error('流式错误:', error)
      messages.value.at(-1).content = '请求失败，请重试'
      messages.value.at(-1).isTyping = false
      isSending.value = false
    })
}

// 初始化 UUID
const initUUID = () => {
  let storedUUID = localStorage.getItem('user_uuid')
  if (!storedUUID) {
    storedUUID = uuidToNumber(uuidv4())
    localStorage.setItem('user_uuid', storedUUID)
  }
  uuid.value = storedUUID
}

const uuidToNumber = (uuid) => {
  let number = 0
  for (let i = 0; i < uuid.length && i < 6; i++) {
    const hexValue = uuid[i]
    number = number * 16 + (parseInt(hexValue, 16) || 0)
  }
  return number % 1000000
}

// 转换特殊字符
const convertStreamOutput = (output) => {
  return output
    .replace(/\n/g, '<br>')
    .replace(/\t/g, '&nbsp;&nbsp;&nbsp;&nbsp;')
    .replace(/&/g, '&amp;') // 新增转义，避免 HTML 注入
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}
const renderMarkdown = (text) => {
  try {
    return md.render(text)
  } catch (error) {
    console.error('Markdown 渲染错误:', error)
    return text
  }
}

const newChat = () => {
  // 这里添加新会话的逻辑
  console.log('开始新会话')
  localStorage.removeItem('user_uuid')
  window.location.reload()
}

</script>
<style scoped>
/* ========== 全局布局 ========== */
.app-layout {
  display: flex;
  height: 100vh;
  background: linear-gradient(135deg, #e8f0fe 0%, #f5f7fa 50%, #e6f7ff 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* ========== 侧边栏 ========== */
.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #1a3a5c 0%, #0d2137 100%);
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.08);
  position: relative;
  z-index: 10;
}

.sidebar::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.15), transparent);
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 12px;
}

.logo-section img {
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.logo-section img:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.3);
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  margin-top: 14px;
  color: #e0e8f0;
  letter-spacing: 1px;
  text-align: center;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
}

.new-chat-button {
  width: 100%;
  margin-top: 24px;
  height: 42px;
  border-radius: 21px;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%) !important;
  border: none !important;
  color: #fff !important;
  box-shadow: 0 4px 14px rgba(79, 172, 254, 0.35);
  transition: all 0.3s ease !important;
}

.new-chat-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(79, 172, 254, 0.5) !important;
}

.new-chat-button:active {
  transform: translateY(0);
}

/* ========== 主内容区 ========== */
.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
}

/* ========== 消息列表 ========== */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.06);
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

/* 自定义滚动条 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: transparent;
}

.message-list::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.12);
  border-radius: 3px;
  transition: background 0.3s ease;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.2);
}

/* ========== 消息气泡 ========== */
.message {
  margin-bottom: 16px;
  padding: 0;
  display: flex;
  animation: messageSlideIn 0.35s ease-out;
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.user-message {
  max-width: 70%;
  align-self: flex-end;
  flex-direction: row-reverse;
}

.bot-message {
  max-width: 85%;
  align-self: flex-start;
}

/* ========== 消息图标（头像） ========== */
.message-icon {
  margin: 0 12px;
  font-size: 1.3em;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-message .message-icon {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  color: #fff;
}

.bot-message .message-icon {
  background: linear-gradient(135deg, #a8edea, #6dd5ed);
  color: #0d2137;
}

/* ========== 消息内容 ========== */
.message-content {
  flex: 1;
  line-height: 1.7;
  padding: 12px 18px;
  border-radius: 18px;
  font-size: 14px;
  color: #2c3e50;
  word-break: break-word;
}

.user-message .message-content {
  background: linear-gradient(135deg, #4facfe 0%, #38bdf8 100%);
  color: #fff;
  border-bottom-right-radius: 6px;
  box-shadow: 0 2px 12px rgba(79, 172, 254, 0.25);
}

.bot-message .message-content {
  background: #fff;
  border: 1px solid #eef2f7;
  border-bottom-left-radius: 6px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

/* ========== Markdown 渲染 ========== */
.message-content :deep(p) {
  margin: 0.4em 0;
}

.message-content :deep(p:first-child) {
  margin-top: 0;
}

.message-content :deep(p:last-child) {
  margin-bottom: 0;
}

.message-content :deep(pre) {
  background: #1e293b;
  padding: 16px;
  border-radius: 10px;
  overflow-x: auto;
  margin: 10px 0;
  border: 1px solid #334155;
}

.message-content :deep(pre)::-webkit-scrollbar {
  height: 4px;
}

.message-content :deep(pre)::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 2px;
}

.message-content :deep(code) {
  font-family: 'JetBrains Mono', Consolas, Monaco, 'Courier New', monospace;
  font-size: 0.88em;
  background-color: rgba(79, 172, 254, 0.08);
  padding: 0.2em 0.45em;
  border-radius: 5px;
  color: #0891b2;
}

.user-message .message-content :deep(code) {
  background-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.message-content :deep(pre code) {
  background-color: transparent;
  padding: 0;
  color: #e2e8f0;
}

.message-content :deep(blockquote) {
  border-left: 4px solid #4facfe;
  padding-left: 16px;
  margin: 10px 0;
  color: #64748b;
  background: rgba(79, 172, 254, 0.04);
  padding: 10px 16px;
  border-radius: 0 8px 8px 0;
}

.message-content :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 10px 0;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.message-content :deep(th),
.message-content :deep(td) {
  border: 1px solid #e2e8f0;
  padding: 10px 14px;
  font-size: 13px;
}

.message-content :deep(th) {
  background: linear-gradient(180deg, #f8fafc, #f1f5f9);
  font-weight: 600;
  color: #334155;
}

.message-content :deep(tr:nth-child(2n)) {
  background-color: #f8fafc;
}

.message-content :deep(ul),
.message-content :deep(ol) {
  padding-left: 1.8em;
  margin: 8px 0;
}

.message-content :deep(li) {
  margin-bottom: 4px;
}

.message-content :deep(strong) {
  color: #0f172a;
  font-weight: 600;
}

.message-content :deep(a) {
  color: #4facfe;
  text-decoration: none;
  border-bottom: 1px dashed #4facfe;
  transition: all 0.2s ease;
}

.message-content :deep(a):hover {
  color: #0284c7;
  border-bottom-style: solid;
}

.message-content :deep(img) {
  max-width: 100%;
  box-sizing: border-box;
  border-radius: 8px;
  margin: 8px 0;
}

.message-content :deep(h1),
.message-content :deep(h2),
.message-content :deep(h3),
.message-content :deep(h4) {
  margin: 14px 0 8px;
  font-weight: 600;
  color: #0f172a;
}

.message-content :deep(h1) {
  font-size: 1.4em;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 6px;
}

.message-content :deep(h2) {
  font-size: 1.2em;
  border-bottom: 1px solid #e2e8f0;
  padding-bottom: 4px;
}

.message-content :deep(hr) {
  border: none;
  border-top: 1px solid #e2e8f0;
  margin: 12px 0;
}

/* ========== 加载动画 ========== */
.loading-dots {
  padding-left: 5px;
  display: inline-flex;
  align-items: center;
}

.dot {
  display: inline-block;
  margin-left: 4px;
  width: 8px;
  height: 8px;
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  border-radius: 50%;
  animation: pulse 1.2s infinite ease-in-out both;
  box-shadow: 0 0 6px rgba(79, 172, 254, 0.3);
}

.dot:nth-child(2) {
  animation-delay: -0.6s;
}

@keyframes pulse {
  0%,
  100% {
    transform: scale(0.6);
    opacity: 0.4;
  }

  50% {
    transform: scale(1.15);
    opacity: 1;
  }
}

/* ========== 输入区域 ========== */
.input-container {
  display: flex;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.5);
  transition: box-shadow 0.3s ease;
}

.input-container:focus-within {
  box-shadow: 0 4px 24px rgba(79, 172, 254, 0.15);
  border-color: rgba(79, 172, 254, 0.3);
}

.input-container .el-input {
  flex: 1;
  margin-right: 12px;
}

.input-container :deep(.el-input__wrapper) {
  border-radius: 22px;
  box-shadow: none !important;
  padding: 0 18px;
  height: 44px;
  background: #f8fafc;
  transition: all 0.3s ease;
}

.input-container :deep(.el-input__wrapper):hover {
  background: #f1f5f9;
}

.input-container :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(79, 172, 254, 0.2) !important;
}

.input-container :deep(.el-button) {
  border-radius: 22px;
  height: 44px;
  padding: 0 28px;
  font-weight: 500;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
  box-shadow: 0 2px 10px rgba(79, 172, 254, 0.3);
  transition: all 0.3s ease;
}

.input-container :deep(.el-button):hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(79, 172, 254, 0.45);
}

.input-container :deep(.el-button):active {
  transform: translateY(0);
}

.input-container :deep(.el-button.is-disabled) {
  opacity: 0.5;
  transform: none;
  background: linear-gradient(135deg, #93c5fd 0%, #7dd3fc 100%);
}

/* ========== 响应式：平板/手机 ========== */
@media (max-width: 768px) {
  .main-content {
    padding: 8px;
  }

  .app-layout {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  }

  .sidebar::after {
    display: none;
  }

  .logo-section {
    flex-direction: row;
    align-items: center;
    margin-bottom: 0;
  }

  .logo-section img {
    width: 36px !important;
    height: 36px !important;
    border-radius: 10px;
    margin-right: 10px;
  }

  .logo-text {
    font-size: 16px;
    margin-top: 0;
  }

  .new-chat-button {
    margin-right: 0;
    width: auto;
    margin-top: 0;
    height: 36px;
    padding: 0 16px;
    font-size: 13px;
  }

  .message-list {
    padding: 12px;
    border-radius: 12px;
  }

  .input-container {
    padding: 10px 14px;
    border-radius: 12px;
  }

  .user-message {
    max-width: 85%;
  }

  .bot-message {
    max-width: 95%;
  }
}

/* ========== 响应式：桌面端 ========== */
@media (min-width: 769px) {
  .main-content {
    padding: 20px;
  }
}
</style>

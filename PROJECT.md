# 小智助手（医疗版）项目文档

## 项目概述

小智助手是一个基于 **LangChain4j + Spring Boot + Vue 3** 的 AI 医疗智能客服系统，为"北京协和医院"提供智能导诊、预约挂号和医疗咨询服务。项目集成 Ollama 本地大模型、Pinecone 向量检索（RAG）、MongoDB 对话记忆持久化以及 MySQL 业务数据存储，实现一个具备上下文记忆、工具调用和知识库检索能力的医疗 AI 助手。

---

## 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 21 | 开发语言 |
| Spring Boot | 3.5.15 | Web 框架 |
| LangChain4j | 1.0.0-beta3 | LLM 集成框架 |
| Ollama | qwen3.6:27b | 本地大语言模型 |
| MongoDB | — | 对话记忆持久化 |
| MySQL + MyBatis-Plus | 3.5.13 | 预约业务数据 |
| Pinecone | — | 向量数据库（RAG 知识库） |
| WebFlux + Reactor | — | 流式响应 |
| Knife4j | 4.4.0 | API 文档 |
| Lombok | 1.18.42 | 代码简化 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.5.13 | 前端框架 |
| Vite | 5.4.8 | 构建工具 |
| Element Plus | 2.8.4 | UI 组件库 |
| Axios | 1.7.7 | HTTP 客户端 |
| Markdown-It | 15.0.0 | Markdown 渲染 |
| UUID | 10.0.0 | 会话 ID 生成 |
| Font Awesome | 6.7.2 | 图标库 |

---

## 项目结构

```
langchain4j_project/
├── knowledge/                     # RAG 知识库文档
│   ├── 医院信息.md               # 医院简介、地址、交通
│   ├── 科室信息.md               # 科室列表
│   ├── 神经内科.md
│   └── 口腔科.md
├── src/
│   ├── main/
│   │   ├── java/com/king/langchain4j/
│   │   │   ├── XiaozhiApp.java              # Spring Boot 启动类
│   │   │   ├── assistant/                   # AI 智能体接口
│   │   │   │   ├── Assistant.java           # 最基础的 AI 服务（无记忆）
│   │   │   │   ├── MemoryAssistant.java     # 带共享记忆的 AI 服务
│   │   │   │   ├── SeparateMemoryAssistant.java # 按 ID 隔离记忆的 AI 服务
│   │   │   │   └── XiaoZhiAgent.java        # 核心医疗助手（流式+RAG+工具）
│   │   │   ├── bean/
│   │   │   │   ├── ChatForm.java            # 聊天请求 DTO
│   │   │   │   └── ChatMessages.java        # MongoDB 消息持久化实体
│   │   │   ├── config/                      # Spring 配置类
│   │   │   │   ├── EmbeddingStoreConfig.java    # Pinecone 向量存储配置
│   │   │   │   ├── MemoryAssistantConfig.java   # 共享记忆配置
│   │   │   │   ├── SeparateMemoryAssistantConfig.java # 隔离记忆配置
│   │   │   │   └── XiaoZhiAgentConfig.java      # 小智助手 RAG + 记忆配置
│   │   │   ├── controller/
│   │   │   │   └── XiaoZhiController.java   # REST 接口控制器
│   │   │   ├── entity/
│   │   │   │   └── Appointment.java         # 预约实体（MySQL）
│   │   │   ├── mapper/
│   │   │   │   └── AppointmentMapper.java   # MyBatis-Plus Mapper
│   │   │   ├── service/
│   │   │   │   ├── AppointmentService.java
│   │   │   │   └── impl/AppointmentServiceImpl.java
│   │   │   ├── store/
│   │   │   │   └── MongoChatMemoryStore.java # MongoDB 对话记忆存储
│   │   │   └── tools/
│   │   │       ├── CalculatorTools.java     # 计算器工具（演示用）
│   │   │       └── AppointmentTools.java    # 预约工具（挂号/取消/查询）
│   │   └── resources/
│   │       ├── application.properties       # 应用配置
│   │       ├── xiaozhi-prompt.txt           # 小智助手 System Prompt
│   │       ├── prompt.txt                   # 通用 System Prompt
│   │       ├── prompt2.txt                  # 带变量的 System Prompt
│   │       └── mapper/AppointmentMapper.xml # MyBatis XML 映射
│   └── test/java/com/king/langchain4j/      # 单元测试
│       ├── LLMTest.java
│       ├── AIServiceTest.java
│       ├── ChatMemoryTest.java
│       ├── MongoCRUDTest.java
│       ├── Proment.java
│       ├── ToolsTest.java
│       ├── AppointmentServiceTest.java
│       ├── RAGTest.java
│       └── EmbeddingTest.java
└── xiaozhi-ui/                          # Vue 3 前端项目
    ├── index.html
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.js                      # Vue 入口
        ├── App.vue                      # 根组件
        ├── style.css                    # 全局样式
        └── components/
            └── ChatWindow.vue           # 聊天窗口（主界面）
```

---

## 核心模块说明

### 1. AI 智能体层（Assistant）

项目定义了四个 AI Service 接口，由 LangChain4j 自动生成实现：

| 接口 | 特性 | 记忆 | 工具 | 流式 |
|------|------|------|------|------|
| `Assistant` | 最基础的聊天 | 无 | 无 | 否 |
| `MemoryAssistant` | 带窗口记忆 | 共享（最大10条） | 无 | 否 |
| `SeparateMemoryAssistant` | 按 ID 隔离记忆 | MongoDB 持久化 | 计算器 | 否 |
| `XiaoZhiAgent` | **核心医疗助手** | MongoDB 持久化（最大20条） | 预约挂号 | **是** |

- `XiaoZhiAgent` 使用 `@SystemMessage(fromResource = "xiaozhi-prompt.txt")` 加载 System Prompt
- 通过 `@MemoryId` 注解实现多会话隔离
- 返回 `Flux<String>` 实现 SSE 流式输出

### 2. 对话记忆（Chat Memory）

- **`MongoChatMemoryStore`**: 实现 LangChain4j 的 `ChatMemoryStore` 接口，将对话消息序列化后存储到 MongoDB 的 `chat_messages` 集合中
- 支持按 `memoryId` 隔离不同会话的上下文
- 提供 `getMessages`、`updateMessages`（upsert）、`deleteMessages` 三个操作

### 3. 工具调用（Tool Calling）

- **`AppointmentTools`**: 核心业务工具
  - `bookAppointment()` — 预约挂号（先查重再保存）
  - `cancelAppointment()` — 取消预约（先查找再删除）
  - `queryDepartment()` — 查询号源（待实现排班逻辑）
- **`CalculatorTools`**: 演示工具（加法、平方根）

### 4. RAG 知识库

- 使用 **Pinecone** 作为向量数据库，索引名为 `xiaozhi-index`，命名空间为 `xiaozhi-namespace`
- 嵌入模型使用 Ollama 的 `qwen3-embedding:8b`
- 知识库文档存放在 `knowledge/` 目录下（医院信息、科室信息、科室专业知识）
- `contentRetrieverXiaozhiPincone` Bean 配置检索参数：最多返回 1 条结果，最低相似度阈值 0.8
- 代码中也保留了 `InMemoryEmbeddingStore` 的内嵌方案（已注释）

### 5. 持久层

- **MongoDB**: 存储对话记忆（`chat_memory_db` 数据库）
- **MySQL**: 存储预约记录（`guiguxiaozhi` 数据库），使用 MyBatis-Plus 操作

### 6. REST 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/xiaozhi/chat` | 流式对话接口，返回 `text/stream` |

请求体：
```json
{
  "memoryId": 123456,
  "message": "我想挂心内科"
}
```

---

## 配置说明

### application.properties 关键配置

```properties
# 服务端口
server.port=8080

# Ollama 聊天模型（含流式）
langchain4j.ollama.chat-model.base-url=http://10.20.62.52:11434
langchain4j.ollama.chat-model.model-name=qwen3.6:27b
langchain4j.ollama.streaming-chat-model.model-name=qwen3.6:27b

# Ollama 嵌入模型
langchain4j.ollama.embedding-model.model-name=qwen3-embedding:8b

# MongoDB
spring.data.mongodb.uri=mongodb://localhost:27017/chat_memory_db

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/guiguxiaozhi
```

---

## 前端说明

### 界面布局

采用侧边栏 + 主聊天区的经典聊天布局：

- **侧边栏**: Logo、"新会话"按钮（清除 localStorage 中的 UUID 并刷新页面）
- **主内容区**: 消息列表 + 输入框
- 用户消息靠右（蓝色气泡），AI 消息靠左（白色气泡）
- 支持 Markdown 渲染（代码高亮、表格、引用等）
- 响应式设计，适配移动端

### 会话管理

- 使用 `uuidv4()` 生成会话 ID，通过 `uuidToNumber()` 转换为数字存储在 `localStorage` 中
- 每次刷新页面可创建新会话
- 首条消息"你好"自动发送且不显示在消息列表中（作为开场问候）

### 流式响应处理

通过 Axios 的 `onDownloadProgress` 回调，实时获取 SSE 流数据并增量更新 UI。

### 开发代理

Vite 开发服务器配置 `/api` 代理到 `http://localhost:8080`，自动去除 `/api` 前缀。

---

## 依赖服务

| 服务 | 地址 | 用途 |
|------|------|------|
| Ollama | `http://10.20.62.52:11434` | 本地 LLM 推理（聊天 + 嵌入） |
| MongoDB | `mongodb://localhost:27017` | 对话记忆持久化 |
| MySQL | `localhost:3306/guiguxiaozhi` | 预约数据存储 |
| Pinecone | AWS us-east-1 | 向量检索（RAG） |

---

## 构建与运行

### 后端

```bash
# 编译并运行
mvn spring-boot:run

# API 文档地址
http://localhost:8080/doc.html
```

### 前端

```bash
cd xiaozhi-ui
npm install
npm run dev    # 开发模式，默认 http://localhost:5173
npm run build  # 生产构建
```

---

## System Prompt

小智助手的角色设定（`xiaozhi-prompt.txt`）：

> 名字为"小智助手"，是北京协和医院的智能客服。作为训练有素的医疗顾问和医疗伴诊助手，提供 AI 分导诊、挂号助手（查询号源、预约、取消挂号）服务。在医疗咨询方面提供病因、诊断、治疗方案和预防措施的详细建议。

---

## 安全注意事项

> **警告**: `EmbeddingStoreConfig.java` 中硬编码了 Pinecone API Key。在生产环境中，应将其移至配置文件或环境变量中管理。

---

## 待完善功能

- `AppointmentTools.queryDepartment()` 中的医生排班逻辑（标注 `TODO`）
- `ChatWindow.vue` 中 `newChat()` 方法的新会话逻辑仅做了页面刷新，可扩展为不刷新创建新会话
- 知识库文档目前通过 `EmbeddingStoreIngestor` 手动导入（内嵌方案），建议使用脚本或管理界面实现文档的动态加载与更新

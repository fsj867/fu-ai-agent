# Fu AI Agent - 恋爱咨询 AI 助手

基于 Spring AI 构建的智能恋爱咨询 AI Agent 系统，集成 RAG 混合检索、ReAct Agent、MCP 服务等能力，提供专业的恋爱心理辅导与问答服务。

## 项目特性

- 🎯 **恋爱专家角色**：深耕恋爱心理领域，针对单身、恋爱、已婚三种状态提供专属咨询
- 🧠 **RAG 混合检索**：结合向量检索 + ES 关键词检索 + 重排序的混合检索管道
- 🤖 **ReAct Agent**：自主推理与工具调用的智能 Agent，支持多步任务编排
- 🔌 **MCP 协议支持**：内置图片搜索、推理审计等 MCP 服务，可扩展更多工具
- 💬 **对话记忆**：基于 Redis 的会话记忆管理，支持多轮上下文对话
- ⚡ **流式响应**：支持 SSE 流式输出，提升用户体验
- 📄 **知识库管理**：支持 Markdown 文档加载与向量化

## 技术栈

| 类别 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.4.x, Spring AI 1.0.0-M6 |
| AI 模型 | 通义千问 (DashScope) via Spring AI Alibaba |
| 数据库 | MySQL 8.x (主数据), PostgreSQL + pgvector (向量存储) |
| 搜索引擎 | Elasticsearch (关键词检索) |
| 缓存 | Redis (对话记忆) |
| ORM | MyBatis-Plus 3.5.x |
| MCP | Spring AI MCP Client/Server |
| 工具库 | Hutool, Lombok, Jsoup, iText |
| 接口文档 | Knife4j / OpenAPI 3 |
| Java 版本 | JDK 21 |
| 构建工具 | Maven |

## 项目结构

```
fu-ai-agent/
├── src/                           # 主应用模块
│   └── main/
│       ├── java/com/fu/fuaiagent/
│       │   ├── app/               # 应用层
│       │   │   ├── agent/         # Agent 实现 (ReAct, ToolCall)
│       │   │   └── LoveApp.java   # 恋爱咨询核心服务
│       │   ├── rag/               # RAG 检索模块
│       │   │   ├── retriever/     # 检索器 (向量/关键词)
│       │   │   ├── service/       # 融合/重排/查询重写
│       │   │   └── RetrievalPipeline.java
│       │   ├── tools/             # 内置工具集
│       │   ├── service/           # 业务服务
│       │   ├── controller/        # API 控制器
│       │   ├── config/            # 配置类
│       │   └── advisor/           # ChatClient 增强器
│       └── resources/
│           ├── document/          # 知识库文档
│           └── application.yml
├── fu-image-search-mcp-server/    # 图片搜索 MCP 服务
├── fu-reasonguard-mcp-server/     # 推理审计 MCP 服务
├── sql/                           # 数据库脚本
└── pom.xml
```

## 核心功能模块

### 1. 恋爱咨询 (LoveApp)

提供多种对话模式：
- **普通对话**：基础对话 + 记忆
- **RAG 增强对话**：基于知识库的问答
- **工具调用对话**：结合内置工具回答
- **MCP 对话**：集成 MCP 服务能力
- **恋爱报告生成**：结构化输出恋爱建议

### 2. RAG 混合检索管道 (RetrievalPipeline)

```
用户查询 → 查询重写 → 关键词检索(ES) → 向量检索(PgVector) → 结果融合 → 重排序 → TopK 返回
```

### 3. ReAct Agent (FuAgent)

- 自主推理 + 工具调用的多步任务执行
- 支持多种内置工具
- 流式输出推理过程

### 4. 内置工具集

| 工具 | 说明 |
|------|------|
| WebSearchTool | 网页搜索 |
| WebScrapingTool | 网页内容抓取 |
| FileOperationTool | 文件操作 |
| PDFGenerationTool | PDF 生成 |
| ResourceDownloadTool | 资源下载 |
| TerminateTool | Agent 终止工具 |

### 5. MCP 服务

- **fu-image-search-mcp-server**：图片搜索 MCP 服务
- **fu-reasonguard-mcp-server**：推理逻辑审计 MCP 服务（检测过度概括、因果跳跃等逻辑谬误）

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.8+
- MySQL 8.x
- PostgreSQL + pgvector 扩展
- Redis 7.x
- Elasticsearch 8.x

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd fu-ai-agent
```

### 2. 配置数据库

创建 MySQL 数据库并执行 SQL 脚本：

```bash
mysql -u root -p
CREATE DATABASE ai_agent;
USE ai_agent;
source sql/create.sql;
```

配置 PostgreSQL 并启用 pgvector 扩展：

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

### 3. 修改配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    jdbc-url: jdbc:mysql://localhost:3306/ai_agent
    username: your_username
    password: your_password
  elasticsearch:
    uris: http://localhost:9200
  data:
    redis:
      host: localhost
      port: 6379
```

配置通义千问 API Key（通过环境变量或配置文件）：

```bash
export SPRING_AI_ALIBABA_DASHSCOPE_API_KEY=your_api_key
```

### 4. 构建运行

```bash
# 构建主项目
mvn clean package -DskipTests

# 运行
java -jar target/fu-ai-agent-0.0.1-SNAPSHOT.jar
```

### 5. 访问接口文档

启动后访问：http://localhost:8123/api/doc.html

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/ai/dochat/sync` | GET | 同步对话 |
| `/api/ai/dochat/sse` | GET | 流式对话 (SSE) |
| `/api/ai/agent/chat` | GET | Agent 对话 (流式) |

### 示例请求

```bash
# 同步对话
curl "http://localhost:8123/api/ai/dochat/sync?message=我最近分手了&chatId=123"

# 流式对话
curl "http://localhost:8123/api/ai/dochat/sse?message=怎么追求喜欢的人&chatId=123"
```

## 知识库文档

知识库文档位于 `src/main/resources/document/` 目录下，支持 Markdown 格式：

- `恋爱常见问题和回答 - 单身篇.md`
- `恋爱常见问题和回答 - 恋爱篇.md`
- `恋爱常见问题和回答 - 已婚篇.md`

启动时会自动加载并向量化文档数据。

## MCP 服务部署

### 图片搜索 MCP 服务

```bash
cd fu-image-search-mcp-server
mvn clean package
java -jar target/fu-image-search-mcp-server-0.0.1-SNAPSHOT.jar
```

### 推理审计 MCP 服务

```bash
cd fu-reasonguard-mcp-server
mvn clean package
java -jar target/fu-reasonguard-mcp-server-0.0.1-SNAPSHOT.jar
```

## 开发说明

### 新增自定义工具

1. 在 `tools` 包下创建工具类，使用 `@Tool` 注解定义
2. 在 `ToolsRegistration` 中注册

### 扩展 Agent

继承 `BaseAgent` 或 `ToolCallAgent`，自定义系统提示词和工具集。

### 扩展 RAG

实现自定义的 `QueryTransformer`、`DocumentRetriever` 或 `RerankService`。

## 许可证

MIT License

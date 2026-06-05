# SmartStudy AI - 智能学习助手系统

> 面向学习场景的智能助手，将上传资料转化为可检索的私有知识库，基于 RAG 技术完成智能问答。

[![Docker Build](https://img.shields.io/badge/docker-compose-ready-blue.svg)](docker-compose.yml)
[![Java](https://img.shields.io/badge/java-17-blue.svg)](https://www.oracle.com/java/technologies/downloads/)
[![Spring Boot](https://img.shields.io/badge/spring%20boot-3.2-green.svg)](https://spring.io/projects/spring-boot)

---

## 📋 已验证功能

- ✅ 文档上传（PDF/TXT/MD）与解析
- ✅ RAG 知识库问答闭环
- ✅ SSE 流式问答（打字机效果）
- ✅ 双 AI Provider 混合配置（智谱 Chat + 硅基流动 Embedding）
- ✅ FAISS 向量检索 + 本地降级策略
- ✅ 学习计划生成
- ✅ 笔记管理
- ✅ Docker Compose 一键部署

---

## 🚀 快速开始

### 环境要求

- Docker 20.10+
- Docker Compose 2.0+

### 1. 配置 API Key

编辑 `.env` 文件，填入你的 AI API Key：

```env
# 智谱 Chat API Key
AI_API_KEY=your-glm-api-key

# 硅基流动 Embedding API Key
AI_EMBEDDING_API_KEY=your-siliconflow-api-key
```

### 2. 启动服务

```bash
# 启动所有服务（首次启动需要下载镜像，约5分钟）
docker compose up -d

# 查看日志
docker compose logs -f

# 停止服务
docker compose down
```

### 3. 访问应用

| 服务 | 地址 |
|------|------|
| 前端 | http://localhost:5174 |
| 后端 API | http://localhost:18080 |
| API 文档 | http://localhost:18080/swagger-ui.html |
| MySQL | localhost:3307 (root/czs123456) |

### 4. 初始账号

首次启动后，系统会自动创建测试账号：
- 用户名：`admin`
- 密码：`admin123`

---

## 🛠️ 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 后端 | Java 17 + Spring Boot 3.2 | REST API、业务逻辑 |
| 前端 | Vue 3 + Vite + Element Plus | 单页应用 |
| 安全 | Spring Security + JWT | 无状态认证 |
| 数据库 | MySQL 8.0 | 结构化数据存储 |
| 向量检索 | Python FastAPI + FAISS | 高维向量检索 |
| AI Chat | 智谱 GLM-4.7-flash | OpenAI-compatible API |
| AI Embedding | 硅基流动 BAAI/bge-m3 | OpenAI-compatible API |
| 部署 | Docker + Docker Compose | 容器化部署 |

---

## 📁 项目结构

```
SmartStudy AI/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/com/example/assistant/
│   │   ├── controller/         # REST API 控制层
│   │   ├── service/            # 业务逻辑层（含 impl）
│   │   ├── mapper/             # MyBatis 数据访问
│   │   ├── entity/             # 数据库实体
│   │   ├── dto/                # 数据传输对象
│   │   ├── config/             # 配置类（AiProperties, SecurityConfig）
│   │   └── common/             # 通用工具（Result, GlobalExceptionHandler）
│   └── src/main/resources/
│       ├── application.yml     # 应用配置
│       └── mapper/             # MyBatis XML
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── views/              # 页面组件（Chat, Home, Login）
│   │   ├── api/                # API 封装
│   │   └── utils/              # 工具函数
│   └── nginx/                  # Nginx 配置
├── python-ai-service/          # Python 向量服务
│   ├── main.py                 # FastAPI 入口
│   └── requirements.txt        # 依赖
├── docker/mysql/init.sql       # MySQL 初始化脚本
├── docker-compose.yml          # Docker Compose 配置
├── .env                        # 环境变量配置
└── .env.example                # 环境变量示例
```

---

## 🔌 API 接口

### 用户认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/user/login` | 用户登录 |
| POST | `/api/user/register` | 用户注册 |
| GET | `/api/user/me` | 获取当前用户信息 |

### 文档管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/document/upload-file` | 上传文件（multipart/form-data） |
| POST | `/api/document/upload-text` | 上传文本（JSON） |
| GET | `/api/document/list` | 获取文档列表 |
| GET | `/api/document/search?keyword=` | 搜索文档 |
| GET | `/api/document/{id}` | 获取文档详情 |
| DELETE | `/api/document/{id}` | 删除文档 |

### 问答接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/query/ask` | 同步问答 |
| POST | `/api/query/ask-stream` | 流式问答（SSE） |

### 学习计划

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/study-plan/generate` | 生成学习计划 |
| GET | `/api/study-plan/list` | 获取计划列表 |

### 笔记管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/note/save` | 保存笔记 |
| GET | `/api/note/list` | 获取笔记列表 |

### 系统管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/system/health` | 健康检查 |
| POST | `/api/ai/refresh-embeddings` | 重建向量索引 |

---

## ⚙️ 配置说明

### 环境变量

| 变量 | 说明 | 当前值 |
|------|------|--------|
| `MYSQL_ROOT_PASSWORD` | MySQL 密码 | `czs123456` |
| `AI_API_KEY` | 智谱 Chat API Key | 已配置 |
| `AI_EMBEDDING_API_KEY` | 硅基流动 Embedding Key | 已配置 |
| `AI_TIMEOUT_SECONDS` | AI 接口超时 | `60` |
| `JWT_EXPIRE_SECONDS` | Token 过期时间（7天） | `604800` |
| `VECTOR_SERVICE_URL` | 向量服务地址 | `http://vector-service:8000` |

### AI 配置说明

系统采用"智谱 Chat + 硅基流动 Embedding"混合方案：

| 服务 | Provider | 模型 | 配置来源 |
|------|----------|------|----------|
| 聊天 | 智谱 AI | glm-4.7-flash | `AI_API_KEY` |
| 向量 | 硅基流动 | BAAI/bge-m3 | `AI_EMBEDDING_API_KEY` |

这种配置的优势：
- 智谱 GLM-4.7-flash 提供高质量对话体验
- 硅基流动 BAAI/bge-m3 提供优质向量表示
- 双 API Key 独立配置，互不影响

---

## 📖 使用示例

### 上传文档并提问

1. 登录系统后，进入"工作台"页面
2. 点击"上传文件"，选择 PDF/TXT/MD 文件
3. 文件上传完成后，在提问框输入问题
4. 点击"发送"，AI 会基于上传的文档内容进行回答

### 生成学习计划

1. 进入"学习计划"页面
2. 输入学习目标（如："机器学习入门"）
3. 选择难度级别（基础/进阶/高级）
4. 点击"生成计划"，系统会生成个性化学习计划

---

## 🔍 核心技术实现

### RAG 问答流程

```
用户提问 → Embedding 向量化 → FAISS TopK 检索 → 构造 Prompt → GLM 生成 → SSE 流式返回
```

### SSE 流式响应

后端使用 `SseEmitter`，前端使用 `fetch + ReadableStream`，实现实时打字机效果。

### 降级策略

当 FAISS 向量服务不可用时，自动切换为本地混合检索：
- 关键词匹配（42%权重）
- 向量相似度（58%权重）

### 向量持久化

FAISS 索引和元数据自动持久化到 `/data` 目录，服务重启后自动恢复。

---

## 👨‍💻 开发指南

### 后端开发

```bash
cd backend
mvn clean compile
mvn spring-boot:run
```

### 前端开发

```bash
cd frontend
npm install
npm run dev
```

### 向量服务

```bash
cd python-ai-service
pip install -r requirements.txt
python main.py
```

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支：`git checkout -b feature/xxx`
3. 提交改动：`git commit -m 'Add xxx'`
4. 推送到分支：`git push origin feature/xxx`
5. 创建 Pull Request

---

## 📄 许可证

MIT License

---

## 🙏 致谢

- [智谱 AI](https://www.zhipuai.cn/) - 提供 GLM 大模型 API
- [硅基流动](https://siliconflow.cn/) - 提供 Embedding 服务
- [FAISS](https://github.com/facebookresearch/faiss) - Facebook 向量检索库
- [Spring Boot](https://spring.io/projects/spring-boot) - Java 后端框架
- [Vue.js](https://vuejs.org/) - 前端框架

---

**如果这个项目对你有帮助，请给个 ⭐！**
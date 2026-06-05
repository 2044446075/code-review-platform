# 基于 Git 仓库挖掘的团队代码复盘平台

一个面向课程综合实践的前后端分离 Web 系统，用于对团队 Git 仓库进行数据采集、成员贡献分析、风险识别与 AI 复盘总结。

## 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue 3、TypeScript、Pinia、Element Plus、ECharts、Vite |
| 后端 | Spring Boot、Spring Security、MyBatis-Plus、JGit |
| 数据层 | PostgreSQL、Redis |
| AI | OpenAI-compatible Chat Completions |

## 目录结构

| 路径 | 说明 |
|---|---|
| `D:\Project\IDEA WorkSpace\java web\backend` | Spring Boot 后端 |
| `D:\Project\IDEA WorkSpace\java web\frontend` | Vue 3 前端 |
| `D:\Project\IDEA WorkSpace\java web\db` | 数据库脚本 |
| `D:\Project\IDEA WorkSpace\java web\docs` | 架构说明 |

## 核心能力

- GitHub 仓库接入
- JGit 全量/增量同步
- 成员贡献分析
- 热点目录/模块分析
- PR / Review 参与统计
- 规则驱动风险识别
- AI 周报与复盘摘要生成

## 本地运行

### 1. 启动基础服务

```bash
docker compose up -d
```

默认容器端口映射：

- PostgreSQL：`localhost:5433`
- Redis：`localhost:6380`

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

如果本机没有单独配置 Maven / Java，优先使用项目内置 PowerShell 启动脚本：

```bash
cd backend
powershell -ExecutionPolicy Bypass -File .\run-backend.ps1
```

如果再次出现 `Port 8081 was already in use`，先执行：

```bash
cd backend
powershell -ExecutionPolicy Bypass -File .\stop-backend.ps1
```

再重新执行启动脚本。

默认端口：`8081`

默认管理员账号：

- 用户名：`admin`
- 密码：`admin123`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认端口：`5173`

## 环境变量

参考：

- `D:\Project\IDEA WorkSpace\java web\.env.example`

关键变量：

| 变量 | 作用 |
|---|---|
| `DB_*` | PostgreSQL 连接 |
| `REDIS_*` | Redis 连接 |
| `JWT_SECRET` | JWT 密钥 |
| `APP_CRYPTO_SECRET` | 仓库 Token 加密密钥 |
| `AI_ENABLED` | 是否启用 AI 报告 |
| `AI_BASE_URL` | OpenAI-compatible 服务地址 |
| `AI_API_KEY` | AI Key |
| `VITE_API_BASE_URL` | 前端 API 地址，默认指向 `http://localhost:8081` |

## 当前 MVP 状态

| 模块 | 状态 |
|---|---|
| 登录认证 | 已实现 |
| 仓库接入 | 已实现 |
| JGit 同步 | 已实现基础版 |
| GitHub PR / Review 采集 | 已实现基础版 |
| 概览/成员/热点/评审分析 | 已实现 |
| 风险规则引擎 | 已实现 |
| AI 周报生成 | 已实现（支持本地模板回退） |
| Webhook | 未实现 |
| GitLab / Gerrit | 未实现 |
| 多租户 | 未实现 |

## 注意事项

1. 当前 MVP 仅支持 GitHub 仓库 URL。
2. 私有仓库需要提供有效 Token。
3. AI 未启用时，系统会自动生成本地模板版 Markdown 周报。
4. JGit 同步对超大仓库可能较慢，建议答辩演示优先选择中小型仓库。

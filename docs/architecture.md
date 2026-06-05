# 团队代码复盘平台架构说明

## 1. 总体结构

- 前端：Vue 3 + TypeScript + Element Plus + ECharts
- 后端：Spring Boot + Spring Security + MyBatis-Plus
- 数据层：PostgreSQL + Redis
- 同步层：JGit + GitHub REST API
- 智能层：OpenAI-compatible 报告生成接口

## 2. 业务链路

1. 用户登录进入平台
2. 管理员接入 GitHub 仓库
3. 平台触发全量/增量同步
4. JGit 采集 commit 与 diff，GitHub API 采集 PR/Review
5. 平台生成贡献、热点、趋势、评审数据
6. 规则引擎生成风险事件
7. AI 模块生成阶段性 Markdown 报告

## 3. 模块划分

- `auth`：登录、身份认证、用户初始化
- `repository`：仓库接入、仓库管理
- `sync`：Git 同步任务、PR/Review 采集、定时调度
- `analysis`：贡献分析、趋势分析、热点分析、评审分析
- `risk`：规则打分与风险事件落库
- `report`：AI 周报/阶段总结生成与查询

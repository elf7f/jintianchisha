# 今天吃啥

一个围绕“今天吃什么”场景的 AI 饮食推荐项目，当前代码已经覆盖推荐生成、历史记录、收藏和 Prompt 模板配置的完整主链路。

## 技术栈

- 后端：`Spring Boot`、`MyBatis-Plus`、`MySQL`、`Spring AI`、`Session`
- 前端：`Vue 3`、`Vite`、`Element Plus`、`Pinia`、`Vue Router`
- 运行环境：`Docker Compose`

## 当前功能

- 登录：仅保留登录、获取当前登录用户、退出登录
- 智能推荐：根据用餐类型、人数、预算、口味、忌口、食材、方式、目标生成饮食建议
- 结构化结果：AI 返回结果统一解析为结构化 JSON，并在前端按字段展示
- 历史记录：支持分页查看、详情、删除、基于历史条件重新生成
- 收藏：支持收藏推荐记录、取消收藏、查看收藏详情
- Prompt 配置：支持查看和编辑推荐模板
- AI 状态感知：未配置模型 Key 时后端仍可启动，前端会展示友好提示并禁用推荐操作
- 本地缓存：对重复推荐结果做本地内存缓存，减少重复调用模型

## 当前边界

- 不包含注册功能
- 不包含 JWT、角色权限和后台仪表盘
- 不使用 Redis，当前只保留本地缓存
- Prompt 配置当前是系统级配置，不区分用户角色

## 核心业务链路

1. 用户登录后进入推荐页，提交本次用餐条件
2. 后端根据人数、饮食目标、是否有食材等条件自动选择 Prompt 模板
3. 后端组装 Prompt，调用 OpenAI 兼容模型接口
4. 模型返回内容后统一解析成结构化 JSON
5. 推荐结果写入 `diet_recommend_record`
6. 前端展示结构化推荐结果，并支持收藏或后续重生成

结构化结果字段如下：

- `recommendation`：推荐方案
- `reason`：推荐理由
- `budgetReference`：预算参考
- `nutritionAdvice`：营养建议
- `executionTips`：执行建议
- `alternatives`：替换方案

## 项目结构

```text
.
├── backend
│   ├── pom.xml
│   ├── sql/init.sql
│   └── src/main/java/com/example/jintianchisha
├── frontend
│   ├── package.json
│   └── src
├── docker-compose.yml
├── .env.example
└── README.md
```

## 数据库说明

项目当前只使用 MySQL，初始化脚本为 [backend/sql/init.sql](/Users/wenzy/Developer/Projects/jintianchisha/backend/sql/init.sql)。

当前保留 4 张核心表：

- `sys_user`：用户表
- `diet_recommend_record`：推荐记录表
- `diet_favorite`：收藏表
- `prompt_template`：Prompt 模板表

字符集统一为 `utf8mb4`，避免中文内容乱码。

## 环境变量

项目根目录提供了 [`.env.example`](/Users/wenzy/Developer/Projects/jintianchisha/.env.example)。复制为 `.env` 后，前后端都会自动读取：

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha
cp .env.example .env
```

主要变量如下：

```bash
# Backend
DB_URL=jdbc:mysql://localhost:3306/jintianchisha?useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=root
SESSION_TIMEOUT_HOURS=72

# AI
OPENAI_API_KEY=
OPENAI_MODEL=gpt-4o-mini
OPENAI_TEMPERATURE=0.7
SPRING_AI_OPENAI_BASE_URL=https://api.openai.com

# Local cache
APP_RECOMMEND_CACHE_TTL_MINUTES=15

# Frontend
VITE_API_BASE_URL=http://localhost:8080
```

说明：

- `OPENAI_API_KEY` 为空时，后端可以正常启动，但推荐和重生成不可用
- 如果使用 OpenAI 兼容网关，需要同时配置 `SPRING_AI_OPENAI_BASE_URL`
- 前端开发环境默认请求 `http://localhost:8080`

## 启动方式

### 1. 启动 MySQL

根目录已提供 [docker-compose.yml](/Users/wenzy/Developer/Projects/jintianchisha/docker-compose.yml)：

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha
docker compose up -d
```

默认会启动：

- `mysql:8.4`
- 端口 `3306`

首次启动会自动创建 `jintianchisha` 数据库，并执行 [backend/sql/init.sql](/Users/wenzy/Developer/Projects/jintianchisha/backend/sql/init.sql)。

常用命令：

```bash
docker compose ps
docker compose logs -f mysql
docker compose down
```

如果需要重置数据库：

```bash
docker compose down -v
docker compose up -d
```

### 2. 启动后端

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha/backend
mvn spring-boot:run
```

默认地址：`http://localhost:8080`

### 3. 启动前端

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha/frontend
npm install
npm run dev
```

默认地址：`http://localhost:5173`

## 演示账号

- 用户名：`test01`
- 密码：`123456`

应用启动后会自动补齐这条演示数据和默认 Prompt 模板。

## 主要页面

- 登录页：登录系统并显示 AI 可用状态
- 智能推荐：填写条件、生成结构化推荐结果、收藏本次结果
- 历史记录：查看历史输入与结果，支持删除和重生成
- 我的收藏：查看收藏方案并打开详情
- Prompt 配置：维护推荐模板内容

## 接口概览

### 认证

- `POST /api/auth/login`
- `GET /api/auth/info`
- `POST /api/auth/logout`

### 系统

- `GET /api/system/ai-status`

### 推荐

- `POST /api/diet/recommend`
- `POST /api/diet/regenerate/{recordId}`

### 历史记录

- `GET /api/record/page`
- `GET /api/record/{id}`
- `DELETE /api/record/{id}`

### 收藏

- `POST /api/favorite/add/{recordId}`
- `DELETE /api/favorite/{recordId}`
- `GET /api/favorite/page`

### Prompt 配置

- `GET /api/prompt-template/page`
- `POST /api/prompt-template/save`

## 推荐模板选择规则

后端会根据请求条件自动选模板：

- `healthGoal` 包含“减脂”或“高蛋白”时优先使用 `SLIM`
- `peopleCount >= 3` 时优先使用 `GROUP`
- 有食材且不是外卖时优先使用 `HOME`
- 其他情况使用 `GENERAL`

如果某类模板没有启用记录，会回退到最新的 `GENERAL` 模板。

## 验证方式

后端可用以下命令检查编译：

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha/backend
mvn -q -DskipTests compile
```

前端可用以下命令检查构建：

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha/frontend
npm run build
```

当前仓库中还没有补充自动化测试用例，主要通过编译和页面联调验证。

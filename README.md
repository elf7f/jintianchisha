# 今天吃啥

一个围绕“今天吃什么”场景的 AI 饮食推荐助手项目，包含：

- `backend`：Spring Boot + MyBatis-Plus + MySQL + Session 的后端 API。
- `frontend`：Vue 3 + Vite + Element Plus 页面骨架，对齐推荐、历史、收藏、后台四个主要界面。
- `backend/sql/init.sql`：按设计文档整理的 MySQL 建表脚本。
- `.env.example`：本地环境变量模板。

## 当前实现范围

这版重点是把设计文档直接映射成可持续迭代的代码底座：

- 已有接口：登录、推荐、重生成、历史记录、收藏、Prompt 模板维护
- 已有能力：Prompt 组装、模板选择、Session 登录态、基于数据库的用户/记录/收藏/模板存储、本地缓存、结构化推荐结果输出、Spring AI + OpenAI 兼容调用
- AI 调用模式：仅支持真实模型调用；未配置 `OPENAI_API_KEY` 时后端仍可启动，但推荐功能会在前端明确提示为不可用
- 初始化能力：应用启动后会自动补齐 `test01` 演示账号和默认 Prompt 模板
- 缓存策略：统一使用本地内存缓存，减少重复推荐和后台统计查询
- 已保留扩展位：后续可继续扩展更多模型供应商或结构化约束策略

## 目录

```text
.
├── backend
│   ├── pom.xml
│   ├── sql/init.sql
│   └── src/main/java/com/example/jintianchisha
├── frontend
│   ├── package.json
│   └── src
└── README.md
```

## 运行方式

### 1. 启动基础依赖

项目根目录已提供 [docker-compose.yml](/Users/wenzy/Developer/Projects/jintianchisha/docker-compose.yml)，可直接启动 MySQL：

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha
docker compose up -d
```

默认会启动：

- `mysql:8.4`，端口 `3306`

首次初始化时，MySQL 会自动创建 `jintianchisha` 数据库，并执行 [backend/sql/init.sql](/Users/wenzy/Developer/Projects/jintianchisha/backend/sql/init.sql)。

常用命令：

```bash
docker compose ps
docker compose logs -f mysql
docker compose down
```

如果你需要重置数据库并重新执行初始化 SQL：

```bash
docker compose down -v
docker compose up -d
```

### 2. 初始化数据库

如果你不用 Docker，也可以手动准备 MySQL。

先在 MySQL 中创建数据库，例如：

```sql
CREATE DATABASE jintianchisha DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

然后执行 [backend/sql/init.sql](/Users/wenzy/Developer/Projects/jintianchisha/backend/sql/init.sql)。

当前只保留一份初始化脚本 [backend/sql/init.sql](/Users/wenzy/Developer/Projects/jintianchisha/backend/sql/init.sql)，其中已经包含对旧 `diet_preference` 表的清理逻辑。

### 3. 配置环境变量

可以先复制根目录的 [`.env.example`](/Users/wenzy/Developer/Projects/jintianchisha/.env.example) 为根目录 `.env`。前端和后端现在都会自动读取这份根目录 `.env`：

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha
cp .env.example .env
```

后端默认读取以下变量：

```bash
export DB_URL='jdbc:mysql://localhost:3306/jintianchisha?useUnicode=true&characterEncoding=UTF-8&connectionCollation=utf8mb4_unicode_ci&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
export DB_USERNAME='root'
export DB_PASSWORD='root'
export SESSION_TIMEOUT_HOURS='72'
```

说明：MySQL 场景里建议统一使用 `utf8mb4`，它才是完整的 UTF-8 实现；项目默认建库、建表和连接初始化都已经按 `utf8mb4` 处理，能避免中文和 emoji 乱码。

还需要配置模型调用参数：

```bash
export OPENAI_API_KEY='your-api-key'
export OPENAI_MODEL='gpt-4o-mini'
export OPENAI_TEMPERATURE='0.7'
```

如果你接的是 OpenAI 兼容服务，例如部分 DeepSeek / 通义千问代理网关，再额外设置：

```bash
export SPRING_AI_OPENAI_BASE_URL='https://your-openai-compatible-endpoint'
```

不配置 `OPENAI_API_KEY` 时，后端仍可启动，但 `/api/diet/recommend` 和 `/api/diet/regenerate` 会返回“模型未配置”的友好提示，前端登录页和推荐页也会展示对应告警。

## 推荐结果结构

后端现在返回结构化推荐结果对象，核心字段包括：

- `recommendation`：主推荐方案
- `reason`：推荐理由
- `budgetReference`：预算参考
- `nutritionAdvice`：营养建议
- `executionTips`：点单或简单做法建议
- `alternatives`：替换方案数组

数据库中的 `diet_recommend_record.ai_result` 也会保存为标准 JSON 文本，便于历史记录、收藏和后台统一展示。

可选的本地缓存配置：

```bash
export APP_RECOMMEND_CACHE_TTL_MINUTES='15'
```

不配置这组变量也可以正常运行，系统会使用默认的本地缓存过期时间。

如果你直接使用上面的 `docker compose`，数据库默认配置已经与后端默认环境变量对齐，通常不用再额外修改 `DB_URL`。

### 4. 启动后端

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha/backend
mvn spring-boot:run
```

默认地址：`http://localhost:8080`

演示账号：

- `test01 / 123456`

### 5. 启动前端

```bash
cd /Users/wenzy/Developer/Projects/jintianchisha/frontend
npm install
npm run dev
```

默认地址：`http://localhost:5173`

如需切换后端地址，可在根目录 `.env` 中设置：

```bash
VITE_API_BASE_URL=http://localhost:8080
```

## 下一步建议

1. 把 Spring AI 文本结果升级成结构化 JSON 输出，并在前端按字段展示。
2. 继续完善登录态控制，例如黑名单或刷新 token 机制。
3. 补 Prompt 启停、更多筛选条件和接口测试。
4. 为前端增加路由拆包和更细的权限控制，收掉当前的大包告警。

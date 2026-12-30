# red-wangping

红韵王坪 —— 基于 SpringBoot + Vue3 的乡村研学系统

## 项目简介

- **自主研发交互**：双端系统，游客负责线上献花和评论，智能体分配路线和历史解读（配对专属知识库）
- **管理员负责**：资源补充、客户管理、评论协调配置等

## 项目文档

- [查看 docs 目录（系统演示截图）](docs/)

## 项目版本 / 配置

- **JDK**：17
- **Spring Boot**：4.1.1
- **构建工具**：带 Maven Wrapper（`mvnw` / `mvnw.cmd`），wrapper 指定的 Maven 为 3.10.0
- **关键依赖**：`spring-boot-starter-webmvc`、`data-jpa`、`data-redis`、`websocket`、`validation`、`mysql-connector-j`、`jackson-databind`；没有 Lombok，不需要注解处理器配置
- **编译插件**：没单独写 `maven-compiler-plugin`，完全继承 Boot 4.1.1 的配置，按 `java.version=17` 编译
- **前端**：Vue 3.5.44、Vite 8.3.4、Element Plus 2.14.7、Pinia 2、vue-router 4、ECharts 6、three 0.186；`package.json` 没写 engines，但 Vite 8 要求 Node ≥20.19 / ≥22.12

## 快速开始

### 1. 后端

- 在 MySQL 中创建 `red_wangping` 数据库，并导入 `src/main/resources/db/` 下的 `schema.sql`、`seed.sql`、`seed-demo-martyrs.sql`
- 按需修改 `src/main/resources/application.yaml` 中的数据库账号密码
- 用 IDEA 打开项目根目录，确认 JDK 为 17，运行 `RedWangpingApplication`（端口 8080）

### 2. 前端

```bash
cd frontend
npm install
npm run dev

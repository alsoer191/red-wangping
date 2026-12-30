# red-wangping
#红韵王坪-基于SpringBoot+Vue3的乡村研学系统

#自主研发交互：双端系统，游客负责交互线上献花和评论，智能体分配路线和历史解读（配对专属知识库）

#管理员负责：资源补充，客户管理，评论协调配置等。

#项目	版本 / 配置

#JDK	17

#Spring Boot	4.1.1

#构建工具	带 Maven Wrapper（mvnw / mvnw.cmd），wrapper 指定的 Maven 为 3.10.0

#关键依赖	spring-boot-starter-webmvc、data-jpa、data-redis、websocket、validation、mysql-connector-j、jackson-databind；没有 Lombok，不需要注解处理器配置

#编译插件	没单独写 maven-compiler-plugin，完全继承 Boot 4.1.1 的配置，按 java.version=17 编译

#前端	Vue 3.5.44、Vite 8.3.4、Element Plus 2.14.7、Pinia 2、vue-router 4、ECharts 6、three 0.186；package.json 没写 engines，但 Vite 8 要求 Node ≥20.19 / ≥22.12，使用前需npm install

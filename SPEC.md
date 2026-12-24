# SPEC.md - test-xxl-job

## 1. Project Overview

- **Project Name**: test-xxl-job
- **Project Type**: Maven Java Project (Spring Boot, single module)
- **Description**: XXL-JOB 分布式任务调度平台的学习测试项目，演示任务调度、定时任务、分片任务、失败重试等核心功能。
- **Location**: /Users/junw/Documents/GitHub/test-xxl-job

## 2. Build Status

**Compilation: PASS**（2026-12-24 实测）

- `mvn -q test`：12 个测试文件、19 个用例，0 failures / 0 errors（使用 H2 内存库，不依赖外部 MySQL）
- `mvn -q -DskipTests package`：PASS，生成 `target/test-xxl-job-0.0.1-SNAPSHOT.jar`
- 早期「缺少 MyBatis / Servlet 依赖」的编译失败已通过升级到 Spring Boot 4.2.1 + MyBatis-Plus 3.5.19（boot4 starter）修复。

## 3. Project Structure

```
test-xxl-job/
├── pom.xml
├── README.md
├── SPEC.md
├── src/main/java/
│   ├── com/xxl/job/core/                # vendored：XXL-JOB 2.4.x 协议/工具类 19 个（biz/enums/util）
│   └── wo1261931870/testxxljob/
│       ├── TestXxlJobApplication.java   # 本项目 Spring Boot 启动类
│       ├── controller/                  # vendored：上游 xxl-job-admin 2.4.1-SNAPSHOT
│       ├── core/                        # vendored：alarm/complete/conf/cron/model/route/scheduler/thread/trigger/util 等
│       ├── dao/                         # vendored：MyBatis Mapper 接口
│       └── service/                     # vendored：管理端服务
├── src/main/resources/
│   ├── application.yml / application.properties
│   ├── banner.txt / logback.xml
│   ├── i18n/                            # vendored：admin_version=2.4.1-SNAPSHOT
│   ├── mybatis-mapper/                  # vendored：7 个 Mapper XML
│   ├── static/                          # vendored：AdminLTE 静态资源
│   └── templates/                       # vendored：FreeMarker 页面模板
├── src/test/java/
│   ├── com/xxl/job/admin/**             # 上游测试改造（controller / dao / util），使用 H2
│   ├── com/xxl/job/adminbiz/AdminBizTest.java
│   ├── com/xxl/job/executorbiz/ExecutorBizTest.java
│   └── wo1261931870/testxxljob/TestXxlJobApplicationTests.java
└── src/test/resources/
    ├── application-test.yml             # H2 数据源、关闭调度器
    └── schema-h2.sql                    # 测试库表结构
```

## 4. Technology Stack

- Java 25（`pom.xml`：`java.version=25`、`maven.compiler.source/target=25`、`release=25`）
- Spring Boot 4.2.1
- MyBatis-Plus 3.5.19（`mybatis-plus-spring-boot4-starter`、`mybatis-plus-jsqlparser`）
- XXL-JOB：Maven 依赖 `com.xuxueli:xxl-job-core:3.5.0`；vendored 管理端 `2.4.1-SNAPSHOT` + 本地 `com.xxl.job.core` 协议类 `2.4.x`（与 3.5.0 jar 无同名类重叠）
- MySQL（`mysql-connector-j`，runtime）；H2 2.6.260（test）
- FreeMarker、Lombok 1.18.48
- Maven 3.9+（自带 `mvnw`）

## 5. Vendored Upstream Code

本仓库为单模块工程，管理端未拆独立 module，以下为直接拷贝并最小改造的上游源码（详见 README「上游代码（Vendored）说明」）：

- `src/main/java/wo1261931870/testxxljob/**`（启动类除外）：XXL-JOB `xxl-job-admin` 2.4.1-SNAPSHOT，包名改为 `wo1261931870.testxxljob` 并适配 Spring Boot 4 / Jakarta / MyBatis-Plus 3.5.19。
- `src/main/java/com/xxl/job/core/**`（19 类）：XXL-JOB 2.4.x 的 `biz` / `enums` / `util` 协议与工具类子集。
- `src/main/resources/{templates,static,mybatis-mapper,i18n}/**`、`logback.xml`、`banner.txt`：上游管理端资源。
- `src/test/java/com/xxl/job/admin/**`、`adminbiz/**`、`executorbiz/**`：上游测试改造，改用 H2。

约束：不要随意修改 vendored 目录；升级时用官方 release 整体替换并保留 `TestXxlJobApplication.java` 与 `src/test/resources/**`，再跑 `mvn -q test`。
未直接替换为官方 Maven 依赖的原因：`xxl-job-admin` 不是可嵌入 starter，controller/service/dao/模板深度耦合；`xxl-job-core:3.5.0` 的 API 与 2.4.1 管理端不兼容（`biz.model` → `openapi.*`）。长期建议独立部署官方 `xxl-job-admin`，本仓库只保留执行器示例。

## 6. TODO 与 MD5

**TODO（4 处，均为上游 vendored 代码）：**

- `src/main/java/wo1261931870/testxxljob/core/cron/CronExpression.java:359`：`FUTURE_TODO: (QUARTZ-481)`，上游 Quartz CronExpression。
- `src/main/java/wo1261931870/testxxljob/core/cron/CronExpression.java:1594`、`:1603`：`FUTURE_TODO: implement QUARTZ-423`，上游 Quartz CronExpression。
- `src/main/java/wo1261931870/testxxljob/controller/JobLogController.java:141`：`todo, need to improve performance`，上游 xxl-job-admin 2.4.1。

**MD5（均为上游 vendored 代码，本项目未新增）：**

- `src/main/java/wo1261931870/testxxljob/core/route/strategy/ExecutorRouteConsistentHash.java:34`：一致性哈希路由，非安全用途。
- `src/main/java/wo1261931870/testxxljob/controller/UserController.java:96,127,166`、`service/LoginService.java:56`：上游登录密码/remember-me token 的 MD5 摘要，为兼容上游登录协议与存量密码保持原样。

## 7. Testing

```bash
cd /Users/junw/Documents/GitHub/test-xxl-job && mvn -q test
mvn -q -DskipTests package
```

最近一次实测：`Tests run: 19, Failures: 0, Errors: 0, Skipped: 0`（12 个测试文件）。

- `TestXxlJobApplicationTests`：Spring Boot 上下文加载（`test` profile，H2）
- `com.xxl.job.admin.*`：DAO（H2）、`JobInfoControllerTest`、`JacksonUtilTest`、`I18nUtilTest`
- `com.xxl.job.adminbiz.AdminBizTest`、`com.xxl.job.executorbiz.ExecutorBizTest`：基于 `com.xxl.job.core` 客户端/服务端协议测试

## 8. Build Commands

```bash
mvn -q test                    # 测试（H2，无外部依赖）
mvn -q -DskipTests package     # 打包
mvn spring-boot:run            # 运行（需 MySQL xxl_job 库表 + SPRING_DATASOURCE_PASSWORD）
```

## 9. Gitignore

- 已忽略 `.idea/`、`*.iml`（`.gitignore:28`），`.idea` 不再被 git 跟踪（commit `23fc5ba`）
- 已忽略 `target/`、`*.log`、`.DS_Store` 等

## 10. README Status

- README.md：已更新（实际版本、vendored 上游标注、TODO 归属、MD5 说明、可执行启动步骤）
- SPEC.md：CREATED / UPDATED（本文件）

## 11. Last Updated

2026-12-24

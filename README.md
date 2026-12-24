# ⏰ test-xxl-job - 分布式任务调度测试

![Java](https://img.shields.io/badge/Java-25-orange?logo=java)
![XXL-JOB](https://img.shields.io/badge/XXL--JOB-2.4.1--SNAPSHOT%20(admin)%20%2F%203.5.0%20(core)-brightgreen)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-brightgreen?logo=springboot)
![License](https://img.shields.io/badge/License-AGPL--3.0-blue.svg)

## 📖 项目简介

test-xxl-job 是 XXL-JOB 分布式任务调度平台的学习测试项目，演示任务调度、定时任务、分片任务、失败重试等核心功能。

项目为**单模块 Spring Boot 应用**：管理端主体来自 XXL-JOB 2.4.1-SNAPSHOT 上游源码（vendored，见「上游代码（Vendored）说明」），已适配 Spring Boot 4.2.1 / Java 25 / MyBatis-Plus 3.5.19；测试使用 H2 内存数据库，不依赖外部 MySQL。

## 🧱 实际技术栈

| 组件 | 版本 | 说明 |
|---|---|---|
| Java | 25 | `pom.xml`：`java.version=25`、`maven.compiler.source/target=25`、`release=25` |
| Spring Boot | 4.2.1 | `spring-boot-starter-parent` 4.2.1 |
| Maven | 3.9+ | 仓库自带 `mvnw` |
| MyBatis-Plus | 3.5.19 | `mybatis-plus-spring-boot4-starter` / `mybatis-plus-jsqlparser` |
| XXL-JOB 管理端（vendored） | 2.4.1-SNAPSHOT | `src/main/java/wo1261931870/testxxljob/**`；`admin_version=2.4.1-SNAPSHOT`（见 `src/main/resources/i18n/message_zh_CN.properties`） |
| XXL-JOB 本地协议类（vendored） | 2.4.x | `src/main/java/com/xxl/job/core/**`，19 个类（`biz` / `enums` / `util`） |
| xxl-job-core（Maven 依赖） | 3.5.0 | `com.xuxueli:xxl-job-core:3.5.0`，提供 `XxlJobContext` 等执行器 API |
| MySQL | 8.x | 仅运行时（`mysql-connector-j`） |
| H2 | 2.6.260 | 仅测试（`src/test/resources/application-test.yml`） |
| FreeMarker | Spring Boot 4.2.1 管理版本 | 管理端页面模板 |

## 🏗️ 系统架构

```mermaid
graph TB
    subgraph "调度中心"
        Admin[调度中心Admin]
        DB[(调度数据库)]
        Log[执行日志]
    end
    
    subgraph "执行器集群"
        Executor1[执行器1]
        Executor2[执行器2]
        Executor3[执行器3]
    end
    
    subgraph "任务类型"
        BeanTask[Bean模式任务]
        GLUETask[GLUE模式任务]
        ScriptTask[脚本任务]
    end
    
    subgraph "调度策略"
        Cron[CRON表达式]
        Sharding[分片广播]
        Failover[故障转移]
        Retry[失败重试]
    end
    
    Admin --> DB
    Admin --> Log
    
    Admin --> Executor1
    Admin --> Executor2
    Admin --> Executor3
    
    Executor1 --> BeanTask
    Executor2 --> GLUETask
    Executor3 --> ScriptTask
    
    Admin --> Cron
    Admin --> Sharding
    Admin --> Failover
    Admin --> Retry
```

## 🚀 快速开始

环境要求：JDK 25、Maven 3.9+（或使用 `./mvnw`）。

```bash
# 1) 跑测试：使用 H2 内存库 + schema-h2.sql，不需要 MySQL
mvn -q test

# 2) 打包
mvn -q -DskipTests package

# 3) 运行（需要可用的 MySQL 与 xxl_job 库表）
#    建表 SQL 请使用 XXL-JOB 2.4.1 官方仓库中的 doc/db/tables_xxl_job.sql（本仓库未内置）
export SPRING_DATASOURCE_PASSWORD=<你的MySQL密码>
export SPRING_MAIL_FROM=xxl-job@localhost
mvn spring-boot:run

# 4) 访问管理端：http://localhost:8000/
#    application.yml 中 server.port=8000，未配置 context-path
```

常用环境变量（见 `src/main/resources/application.yml`）：`SPRING_DATASOURCE_PASSWORD`（必填）、`SPRING_MAIL_FROM`、`XXL_JOB_ACCESS_TOKEN`、`XXL_JOB_I18N`、`XXL_JOB_SCHEDULER_ENABLED`、`XXL_JOB_TRIGGERPOOL_FAST_MAX`、`XXL_JOB_TRIGGERPOOL_SLOW_MAX`、`XXL_JOB_LOG_RETENTION_DAYS`。

## 📦 上游代码（Vendored）说明

本仓库没有把 xxl-job 管理端拆成独立 Maven module。以下目录是**直接拷贝并改造的上游源码（vendored）**，不是本项目原创业务代码：

| 路径 | 来源 | 版本 | 改造内容 / 说明 |
|---|---|---|---|
| `src/main/java/wo1261931870/testxxljob/**`（`TestXxlJobApplication.java` 除外） | XXL-JOB `xxl-job-admin` | 2.4.1-SNAPSHOT（见 `src/main/resources/i18n/message_zh_CN.properties:3` 的 `admin_version`） | 包名 `com.xxl.job.admin` → `wo1261931870.testxxljob`；适配 Spring Boot 4 / Jakarta / MyBatis-Plus 3.5.19 |
| `src/main/java/com/xxl/job/core/**`（19 个类：`biz` / `enums` / `util`） | XXL-JOB `xxl-job-core` | 2.4.x | 管理端 RPC 协议与工具类子集；与官方 `xxl-job-core:3.5.0` jar 无同名类重叠（3.5.0 已改为 `openapi.*` 等包） |
| `src/main/resources/templates/**`、`static/**`、`mybatis-mapper/**`、`i18n/**`、`logback.xml`、`banner.txt` | XXL-JOB `xxl-job-admin` | 2.4.1-SNAPSHOT | 管理端页面模板、AdminLTE 静态资源、MyBatis Mapper、国际化文案 |
| `src/test/java/com/xxl/job/admin/**`、`adminbiz/**`、`executorbiz/**` | 上游测试改造 | 2.4.x | 改为 Spring Boot 4 测试写法并改用 H2（`src/test/resources/schema-h2.sql`、`application-test.yml`），不依赖外部服务 |

约束与升级方式：

- **不要修改**上述 vendored 目录中的上游逻辑（除非为编译/安全做最小适配）；本项目自己的入口与测试配置是 `TestXxlJobApplication.java`、`src/test/java/wo1261931870/testxxljob/TestXxlJobApplicationTests.java`、`src/test/resources/**`。
- 升级上游：拉取 XXL-JOB 官方 release（如 2.4.x 或后续版本）源码，整体替换 `wo1261931870/testxxljob` 管理端与 `com/xxl/job/core` 协议类，保留 `TestXxlJobApplication.java` 与 `src/test/resources` 下的 H2 测试配置，然后跑 `mvn -q test` 回归。
- 长期建议：`xxl-job-admin` 并非可嵌入的 Spring Boot starter，其 controller / service / dao / FreeMarker 模板彼此耦合，直接删除会大面积破坏可编译与可运行性；如需彻底摆脱 vendored 源码，应改为独立部署官方 `xxl-job-admin` 发行包（jar 或 Docker），本仓库仅保留执行器示例。当前为保持可编译、可运行、可测试，暂未做该拆分。

## 🧹 已知 TODO 清单（均属上游 vendored 代码）

| 位置 | 内容 | 归属 | 处理 |
|---|---|---|---|
| `src/main/java/wo1261931870/testxxljob/core/cron/CronExpression.java:359` | `//FUTURE_TODO: (QUARTZ-481) IMPROVE THIS! ...` | 上游 Quartz `CronExpression`（随 XXL-JOB 内置） | 保持原样，等上游修复/随升级替换 |
| `src/main/java/wo1261931870/testxxljob/core/cron/CronExpression.java:1594` | `// FUTURE_TODO: implement QUARTZ-423` | 同上 | 保持原样 |
| `src/main/java/wo1261931870/testxxljob/core/cron/CronExpression.java:1603` | `// FUTURE_TODO: implement QUARTZ-423` | 同上 | 保持原样 |
| `src/main/java/wo1261931870/testxxljob/controller/JobLogController.java:141` | `// todo, need to improve performance` | 上游 `xxl-job-admin` 2.4.1 | 保持原样，随上游升级替换 |

## 🔐 MD5 说明

源码中的 MD5 均为 vendored 上游代码原有实现，本项目未新增 MD5：

- `src/main/java/wo1261931870/testxxljob/core/route/strategy/ExecutorRouteConsistentHash.java:34`：一致性哈希路由用 MD5 计算任务在哈希环上的位置，只用于路由寻址，不是安全用途（上游 `xxl-job-core`）。
- `src/main/java/wo1261931870/testxxljob/controller/UserController.java:96,127,166` 与 `src/main/java/wo1261931870/testxxljob/service/LoginService.java:56`：上游 XXL-JOB 2.4.1 管理端登录密码摘要与 remember-me token 生成使用 `DigestUtils.md5DigestAsHex`；为兼容上游登录协议与数据库存量密码，未做本地替换。生产使用建议部署官方新版 `xxl-job-admin`，或随上游升级一并替换为更强摘要算法。

## 💡 核心示例（示意）

> 以下为 XXL-JOB Bean 模式 / 分片广播 / 参数传递的示例代码片段，用于学习参考，并非本仓库已包含的类；实际可运行的管理端位于 `wo1261931870.testxxljob`。

### Bean模式任务

```java
@Component
public class SampleXxlJob {
    
    @XxlJob("demoJobHandler")
    public void demoJobHandler() throws Exception {
        XxlJobHelper.log("XXL-JOB, Hello World.");
        
        // 业务逻辑
        for (int i = 0; i < 5; i++) {
            XxlJobHelper.log("beat at:" + i);
            TimeUnit.SECONDS.sleep(2);
        }
        
        // 默认返回成功
    }
}
```

### 分片广播任务

```java
@Component
public class ShardingXxlJob {
    
    @XxlJob("shardingJobHandler")
    public void shardingJobHandler() throws Exception {
        // 分片参数
        int shardIndex = XxlJobHelper.getShardIndex();
        int shardTotal = XxlJobHelper.getShardTotal();
        
        XxlJobHelper.log("分片参数: 当前分片序号={}, 总分片数={}", 
                        shardIndex, shardTotal);
        
        // 业务逻辑
        List<Integer> allData = getAllData();
        List<Integer> shardingData = allData.stream()
            .filter(i -> i % shardTotal == shardIndex)
            .collect(Collectors.toList());
        
        process(shardingData);
    }
}
```

### 任务参数传递

```java
@Component
public class ParamXxlJob {
    
    @XxlJob("paramJobHandler")
    public void paramJobHandler() throws Exception {
        // 获取任务参数
        String param = XxlJobHelper.getJobParam();
        
        XxlJobHelper.log("任务参数: {}", param);
        
        // 解析参数
        JSONObject json = JSON.parseObject(param);
        String type = json.getString("type");
        Integer count = json.getInteger("count");
        
        // 执行业务逻辑
        processByType(type, count);
    }
}
```

## 📊 执行器配置

```yaml
xxl:
  job:
    admin:
      addresses: http://localhost:8080/xxl-job-admin
    executor:
      appname: xxl-job-executor
      address:
      ip:
      port: 9999
      logpath: /data/applogs/xxl-job/jobhandler
      logretentiondays: 30
    accessToken: ***SECRET***
```

## 🎯 核心特性

- **可视化管理**: Web界面管理任务
- **弹性扩容**: 执行器动态注册
- **故障转移**: 执行器故障自动转移
- **失败重试**: 任务失败自动重试
- **分片广播**: 大数据分片处理
- **任务依赖**: 子任务触发

## 📝 更新日志

### v1.0.0 (2024-01-01)
- ✨ 初始版本发布
- ✨ 完成Bean模式任务
- ✨ 完成分片广播任务
- ✨ 完成失败重试测试

---

⭐ 如果这个项目对你有帮助,欢迎Star支持!

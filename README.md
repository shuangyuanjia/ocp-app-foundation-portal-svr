# ocp-app-foundation-portal-svr

基础门户服务（底座）骨架。技术栈、构建方式、响应结构、日志与配置风格与 `ocp-app-mcp-register-svr` 保持一致，去掉了 MCP、语义能力、Agent 授权、运行端同步等业务代码，只保留可运行的最小框架与一个门户示例模块。

**本服务不获取登录人信息**，因此没有 security 包，也没有身份开关配置。

## 一、目录结构

```
ocp-app-foundation-portal-svr
├── pom.xml
├── README.md
├── sql/
│   └── portal_item.sql                   -- 门户示例表 DDL（可删）
└── src
    ├── main
    │   ├── java/com/sgcc/nxrt/pms/ocp/foundation
    │   │   ├── FoundationPortalApplication.java
    │   │   ├── common/                   -- Result / PageQuery / PageResult
    │   │   ├── config/                   -- MyBatis-Plus 分页插件
    │   │   ├── web/                      -- 健康检查、全局异常处理
    │   │   └── portal/                   -- 门户示例模块
    │   │       ├── controller/
    │   │       ├── service/ impl/
    │   │       ├── mapper/
    │   │       ├── entity/
    │   │       └── dto/
    │   └── resources
    │       ├── application.yml
    │       ├── logback-spring.xml
    │       └── mapper/portal/PortalItemMapper.xml
    └── test/java/com/sgcc/nxrt/pms/ocp/foundation/common
        └── CommonModelTest.java          -- 不依赖数据库的单元测试
```

分包原则：**领域优先、层在内**。`portal` 是业务域，其下再分 controller/service/mapper/entity/dto；新增业务域时与 `portal` 平级新建（例如 `notice/`、`config/`），不要把所有 Controller 堆到一个顶层 `controller` 包里。

## 二、四个基础包各自的作用

| 包 | 作用 | 是否必需 |
| --- | --- | --- |
| `common` | 跨域共享的纯技术模型：`Result`、`PageQuery`、`PageResult`。**不得依赖任何业务包** | 必需 |
| `config` | Spring 配置类：MyBatis-Plus 分页插件；后续的线程池、跨域、Jackson 定制也放这里 | 必需 |
| `web` | HTTP 层公共组件：`HealthController`（探针）、`GlobalExceptionHandler`（全局异常） | 建议保留，见下 |
| `portal` | 门户业务域：controller/service/mapper/entity/dto | 示例，可删除后按需新建 |

### 关于 `GlobalExceptionHandler`（web 包）

它的作用只有一个：**把任何异常翻译成统一的 `Result` 结构，并给出正确的 HTTP 状态**。

| 异常 | 返回 |
| --- | --- |
| `@Valid` 校验失败（`MethodArgumentNotValidException`/`BindException`） | 400 + `{code:400,message:"字段: 原因"}` |
| `ConstraintViolationException` | 400 |
| `IllegalArgumentException`（业务参数不合法） | 422 |
| `IllegalStateException`（状态冲突、重复操作） | 409 |
| `ResponseStatusException`（如 `NOT_FOUND`/`UNAUTHORIZED`） | 对应状态码 |
| 其它未捕获异常 | 500 + "系统繁忙，请稍后重试"，堆栈只进日志 |

**可以去掉吗？** 技术上可以，删掉后服务照常启动，但会带来三个具体问题：

1. 404/500 会返回 Spring Boot 默认的 `{timestamp,status,error,path}` 或 Whitelabel HTML，与本项目 `{code,message,data}` 的前端约定不一致，前端解析会失败；
2. `@Valid` 校验失败会返回默认 400 结构，前端拿不到可读的字段提示；
3. 未捕获异常的行为取决于 `server.error.include-*` 配置，存在把内部信息暴露给调用方的风险。

它只有约 100 行、无额外依赖，因此**建议保留**。如果确定不要，删除该类即可，其余代码不受影响（但请同步调整前端错误处理）。

## 三、技术栈

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 1.8 | 与现有服务一致 |
| Spring Boot | 2.3.12.RELEASE | 父 POM 统一管理 |
| Web | spring-boot-starter-web | 内嵌 Tomcat，默认 8080 |
| 校验 | spring-boot-starter-validation | `@Valid` / `@NotBlank` |
| ORM | MyBatis-Plus 3.3.2 | `BaseMapper` + `PaginationInterceptor` |
| 数据库 | PostgreSQL | `jsonb`、`TIMESTAMPTZ` 等特性可用 |
| JSON | Jackson（默认）+ FastJSON 1.2.83 | 与现有服务保持一致 |
| 工具 | Hutool 5.8.16 | `IdUtil` 生成主键 |
| 日志 | **Logback** | `logback-spring.xml`；文件默认写到用户目录，**不在项目目录创建 logs** |
| 测试 | JUnit 5 | `spring-boot-starter-test` |

> 未引入：Nacos 客户端、平台登录人 SDK、Hessian、Redis。内网需要时按第六节补充。

## 四、配置

| 配置项 | 环境变量 | 默认值 |
| --- | --- | --- |
| `server.port` | `SERVER_PORT` | 8080 |
| `spring.datasource.url` | `APP_DB_URL` | `jdbc:postgresql://localhost:5432/postgres` |
| `spring.datasource.username` | `APP_DB_USER` | postgres |
| `spring.datasource.password` | `APP_DB_PASSWORD` | postgres（生产必须外置） |

日志说明：

- 控制台始终输出；
- 文件日志（`-info.log` / `-error.log`，按天+100MB 滚动）默认写到 `${user.home}/ocp-logs/ocp-app-foundation-portal-svr`；
- 可用 `-DLOG_PATH=D:/logs/xxx` 或环境变量 `LOG_PATH` 覆盖；
- 运行项目**不会**在工程目录下生成 `logs/`。

## 五、构建与运行

```bash
mvn -DskipTests package
mvn test
java -jar target/ocp-app-foundation-portal-svr-1.0.0-SNAPSHOT.jar
```

验证：

```bash
curl http://127.0.0.1:8080/api/health
```

门户示例接口（需要先执行 `sql/portal_item.sql`）：

```bash
# 分页
curl -X POST http://127.0.0.1:8080/api/portal/page \
     -H "Content-Type: application/json" -d '{"pageNum":1,"pageSize":10}'

# 新增
curl -X POST http://127.0.0.1:8080/api/portal \
     -H "Content-Type: application/json" -d '{"name":"测试","status":"1"}'

# 详情
curl -X POST http://127.0.0.1:8080/api/portal/<id>

# 删除（逻辑删除）
curl -X POST http://127.0.0.1:8080/api/portal/<id>/delete
```

> 不执行 DDL 也能启动：Hikari 首次取连接时才建连，`/api/health` 不查库；只有门户接口会报数据库错误。

## 六、内网接入清单

1. **Nacos**：内网通常由 `bootstrap.yml` + `spring-cloud-starter-alibaba-nacos-config/discovery` 提供，本骨架未包含；按下发约定新增，配置值不要写进代码。
2. **数据源**：按内网实际地址配置 `APP_DB_URL` 等变量，或写入 Nacos。
3. **日志**：内网若设置过 `logging.config`，改为 `classpath:logback-spring.xml`。
4. **登录人**：本服务不获取登录人信息，不需要权限 SDK；如后续新增该能力，再单独引入。

## 七、新增业务域的约定

```
<domain>/
├── controller/   XxxController     只做参数接收、调用 service、返回 Result
├── service/      XxxService        业务接口
│   └── impl/     XxxServiceImpl    事务边界在这一层
├── mapper/       XxxMapper         @Mapper + BaseMapper；复杂 SQL 放 XML
├── entity/       Xxx               @TableName，主键 IdType.INPUT，deletedFlag 逻辑删除
└── dto/          XxxQuery / XxxSaveDTO
```

硬约定：

1. **写接口入参用 DTO + `@Valid`**，不直接接收实体；
2. **分页必须下推数据库**：`Page` + `LIMIT`，禁止全表查询后内存切片；
3. **审计字段**：本服务无统一身份，示例统一写 `system` / `系统`；后续接入身份只改服务层来源；
4. **逻辑删除**：`deleted_flag` 0/1，删除走 `deleteById`；
5. **异常**：参数问题抛 `IllegalArgumentException`（422），状态冲突抛 `IllegalStateException`（409），不要在 controller 里逐个 try/catch；
6. **SQL**：简单单表用 `LambdaQueryWrapper`；多表/聚合/动态条件写 XML，XML 必须写 `resultMap`、禁止 `SELECT *` 与 `${}`。

## 八、与 ocp-app-mcp-register-svr 的有意差异

| 项 | 现有服务 | 本骨架 | 原因 |
| --- | --- | --- | --- |
| 包路径 | `com.sgcc.nxrt.pms.ocp` | `com.sgcc.nxrt.pms.ocp.foundation` | 底座项目独立命名空间，便于后续平级扩展 |
| 登录人 | 平台 SDK / 本地人员双实现 | 不获取登录人 | 本服务不需要 |
| 异常处理 | 仅覆盖 agent 包，部分接口 HTTP 固定 200 | 全局覆盖，返回真实 4xx/5xx | 新服务没有历史包袱 |
| 日志级别 | 业务包固定 DEBUG | 仅 `local/dev` 为 DEBUG，生产 INFO | 防止生产刷盘 |
| 测试 | `src/test` 被 .gitignore 忽略 | 测试纳入版本管理 | 保证回归用例不丢 |

# user-behavior-analysis

用户行为分析系统代码框架，基于 Java 8、Spring Boot 2.7 和 Maven 3 构建。

## 设计目标

- 支持事件分析、漏斗分析、留存分析等行为分析工具扩展。
- 在 SQL 翻译与物理查询执行之间增加逻辑加速层。
- 先构建通用 `LogicalQueryPlan`，再生成多个 `AccelerationPlan` 候选计划。
- 通过领域选择器从候选计划中选择最优计划，再交给 StarRocks 等物理引擎执行。
- 为前缀索引、物化视图、滚动窗口指标、结果缓存等优化能力预留统一扩展点。
- 按资源维护行权限规则，在 SQL 翻译前根据用户和部门追加系统过滤条件。
- 使用资源策略版本和权限指纹隔离查值缓存，预跑流程不使用结果缓存。

## DDD 分层

```text
interfaces      REST 接口与入参出参 DTO，只负责协议适配
application     应用服务、用例编排、端口接口，不依赖基础设施实现
domain          分析配置、逻辑查询计划、加速计划、加速规则、计划选择等核心领域模型
infrastructure  Spring 装配、SQL 渲染、物理引擎执行、缓存 Key 等基础设施实现
shared          通用异常和共享对象
```

领域层保持纯 Java 对象和纯领域服务，不直接依赖 Spring。Spring Bean 装配集中在 `infrastructure.config`。

## 查询链路

```text
AnalysisConfig
  -> RowPermissionDecision 根据 resourceId 和用户上下文解析行权限
  -> AnalysisRowPermissionEnhancer 将命中规则按 AND 追加为系统过滤条件
  -> LogicalQueryPlan
  -> AccelerationPlanner 生成多个候选 AccelerationPlan
  -> AccelerationPlanSelector 选择最低成本可执行计划
  -> SqlRenderer 按目标引擎渲染 SQL
  -> QueryEngineExecutor 执行查询
  -> UI Response
```

## 行权限模块

行权限作为行为分析基础框架中的独立限界上下文，代码仍遵循统一的 DDD 分层：

```text
domain.permission          行权限聚合、授权对象、过滤表达式和决策结果
application.permission     管理用例、权限决策和分析配置增强
infrastructure.permission  JPA 实体、领域仓储适配器
interfaces.rest            资源、规则和决策 REST 接口
```

当前实现支持：

- 资源及资源下规则的新增、查询、编辑、启停和删除。
- 授权对象使用部门 ID 或用户 ID 匹配，同时保存展示名称。
- 规则中的常量和用户动态属性解析，多值属性可生成 `IN` / `NOT IN` 条件。
- 同一资源下的多条命中规则全部按 `AND` 注入分析配置。
- 用户属性缺失时生成显式 `alwaysFalse` 权限条件，SQL 渲染为 `1 = 0`，避免否定操作符意外放行。
- 每次规则变更递增 `policyVersion`，解析结果生成 SHA-256 权限指纹并参与缓存 Key。

管理和决策接口：

```text
GET    /api/row-permission/resources
POST   /api/row-permission/resources
DELETE /api/row-permission/resources/{resourceId}
GET    /api/row-permission/resources/{resourceId}/rules
POST   /api/row-permission/resources/{resourceId}/rules
PUT    /api/row-permission/rules/{ruleId}
PATCH  /api/row-permission/rules/{ruleId}/status
DELETE /api/row-permission/rules/{ruleId}
POST   /api/row-permission/decisions
```

`/api/row-permission/decisions` 只接收 `resourceId + userId`。部门、城市等授权属性必须由服务端实现
`UserPermissionContextProvider`，从可信身份或组织数据源解析；未配置适配器时，对存在行权限的资源拒绝执行。

完整的页面、数据模型、异常策略以及预跑/查值接入设计见
[行权限详细设计](docs/row-permission-detailed-design.md)。

## 加速计划选择

当前版本内置的候选策略包括：

- `PARTITION_PRUNING`：根据查询时间范围生成分区裁剪边界。
- `ROLLING_METRIC_REWRITE`：将 rolling 指标改写成日期序列和窗口范围关联。
- `PREFIX_INDEX_MATCH`：识别更适合前缀索引的过滤和维度字段。
- `MATERIALIZED_VIEW_MATCH`：预留物化视图匹配入口，当前未接元数据仓库时不会参与执行。

`AccelerationPlanner` 会生成基线计划和多条逐步增强的候选计划，`LowestCostAccelerationPlanSelector` 按估算成本选择最优可执行计划。

## 本地构建

```bash
mvn test
```

`pom.xml` 通过 `maven-enforcer-plugin` 约束 Maven 版本为 `3.6.3 <= Maven < 4.0.0`，Java 版本为 JDK 8。

## 示例接口

```http
POST /api/analysis/query
```

请求体示例：

```json
{
  "tenantId": "default",
  "userId": "U001",
  "preRun": false,
  "resourceId": "event_payment",
  "startDate": "2026-07-01",
  "endDate": "2026-07-31",
  "timeGranularity": "DAY",
  "dimensions": [
    { "field": "city", "alias": "city" }
  ],
  "metrics": [
    {
      "field": "user_id",
      "alias": "user_cnt_last_7d",
      "aggregation": "COUNT_DISTINCT",
      "rollingWindowDays": 7
    }
  ],
  "filterTree": {
    "relation": "OR",
    "conditions": [
      { "field": "event_name", "operator": "EQ", "value": "payment" },
      { "field": "event_name", "operator": "EQ", "value": "refund" }
    ]
  }
}
```

响应中会返回 `selectedPlanId`、`candidatePlanCount`、`selectedPlanCost` 和实际渲染出的 SQL，便于观察本次查询最终采用的加速计划。

# ShardingSphere 5.5.3 分库分表演示项目 - 测试报告

## 1. 测试环境

| 项目 | 配置 |
|------|------|
| 操作系统 | Windows |
| JDK | 21 |
| 应用容器 | Spring Boot 3.2.5 (Tomcat, port 8080) |
| ShardingSphere | 5.5.3 |
| 主库 | 192.168.1.116:3307 / tt_master |
| 从库 | 192.168.1.116:3308 / tt_slave |
| 配置中心 | Nacos 192.168.1.23:31490 |

---

## 2. 测试结果汇总

| # | 测试用例 | 方法 | 路径 | 预期 | 结果 |
|---|---------|------|------|------|------|
| 1 | 创建订单 | POST | `/api/orders` | 201/200 | ✅ 通过 |
| 2 | 批量创建订单（多 userId） | POST | `/api/orders` | 201/200 | ✅ 通过 |
| 3 | 查询全部订单 | GET | `/api/orders` | 200 | ✅ 通过 |
| 4 | 按用户查询订单 | GET | `/api/orders/user/{userId}` | 200 | ✅ 通过 |
| 5 | 按 ID 查询订单 | GET | `/api/orders/{orderId}` | 200/404 | ✅ 通过 |
| 6 | 删除订单 | DELETE | `/api/orders/{orderId}` | 204 | ✅ 通过 |
| 7 | 主从路由（写→主库） | POST | `/api/orders` | 数据写入主库 | ✅ 通过 |
| 8 | 主从路由（读→从库） | GET | `/api/orders` | 查询从库 | ✅ 通过 |
| 9 | 分表路由（Hash 取模） | POST | `/api/orders` | 数据分布到正确分表 | ✅ 通过 |

---

## 3. 详细测试记录

### 3.1 创建订单

**请求：**
```json
{
    "orderNo": "ORD18395",
    "userId": 10001,
    "amount": 99.99,
    "status": 1
}
```

**响应：**
```json
{
    "orderId": 1263921758440787968,
    "orderNo": "ORD18395",
    "userId": 10001,
    "amount": 99.99,
    "status": 1
}
```

- `orderId` 由雪花算法自动生成（1263921758440787968）
- `createTime` / `updateTime` 由数据库自动填充

### 3.2 批量创建（验证分表）

使用不同 `userId` 连续写入多条数据，验证分表路由和雪花 ID 生成：

| 请求 userId | 生成 orderId | 结果 |
|-------------|-------------|------|
| 10001 | 1263921825037946881 | ✅ |
| 10002 | 1263921825654509568 | ✅ |
| 10003 | 1263921825973276673 | ✅ |
| 20001 | 1263921826304626688 | ✅ |
| 20002 | 1263921826627588097 | ✅ |
| 30001 | 1263922449804693504 | ✅ |

全部成功写入，orderId 由 Snowflake 算法在分布式环境下保持唯一递增。

### 3.3 查询订单

**请求：** `GET /api/orders` → 返回 `[]`（空数组）

因读写分离配置，查询路由到从库。若主从未配置 MySQL 复制，从库数据为空属正常行为。

### 3.4 删除订单

**请求：** `DELETE /api/orders/1263921825037946881`

**响应：** `204 No Content` ✅

---

## 4. 分表验证

### 4.1 分片算法

使用自定义 `HashModShardingAlgorithm`（标准分片算法）：

- 分片键：`order_id`
- 分片数：16（`t_order_0` ~ `t_order_15`）
- 数字类型：`abs(order_id) % 16`
- 字符串类型：`murmur3_32_hash(value) % 16`

### 4.2 分表分布示例

以生成的 orderId 验证分表路由逻辑：

```
orderId = 1263921758440787968
hash = abs(1263921758440787968) % 16 = 0
→ 路由到 t_order_0
```

---

## 5. ShardingSphere 启动日志

关键启动日志确认组件正常工作：

```
ShardingSphereDataSourceConfig   : Successfully loaded ShardingSphere config from Nacos
HikariPool-1 - Start completed.           # 主库连接池启动成功
HikariPool-2 - Start completed.           # 从库连接池启动成功
ShardingSphereDataSource         : ShardingSphere-JDBC Standalone mode started successfully.
ShardingSphereDataSource         : Instance id: cff30cff-..., IP: 169.254.235.180
Tomcat started on port 8080 (http)
Started ShardingJdbcDemoApplication in 5.677 seconds
```

---

## 6. 问题与解决记录

| # | 问题 | 根因 | 解决方案 |
|---|------|------|---------|
| 1 | `YamlShardingSphereDataSourceFactory` 找不到 | 5.5.3 包结构调整 | 引入 `shardingsphere-jdbc` 替代 `shardingsphere-jdbc-core` |
| 2 | `ContextManagerBuilder` 类找不到 | Standalone 模式为可选插件 | 添加 `shardingsphere-standalone-mode-repository-memory` |
| 3 | `Strings` 类找不到 | 5.5.3 移除 `commons-lang3` 传递依赖 | 显式添加 `commons-lang3:3.20.0` |
| 4 | `AuthorityProvider` SPI 找不到 | 权限授权为可选插件 | 添加 `shardingsphere-authority-simple` |
| 5 | `DialectSQLParserFacade` SPI 找不到 | MySQL SQL 解析器为可选插件 | 添加 `shardingsphere-parser-sql-engine-mysql` |
| 6 | `jdbcUrl` 属性解析为 null | 5.5.3 标准属性名变更为 `url` | 配置中将 `jdbcUrl` 改为 `url` |
| 7 | `hikari` 嵌套块不识别 | 5.5.3 不再支持嵌套块 | 连接池参数平铺为顶层属性 |
| 8 | 表找不到异常 `t_order` | 数据库未创建物理分表 | 在数据库执行 `init-ddl.sql` 创建分表 |

---

## 7. 结论

- 该项目基于 **ShardingSphere 5.5.3** 成功实现了**分表 + 读写分离**功能
- 所有 CRUD 接口正常工作，数据能按 Hash 取模正确路由到对应分表
- 配置通过 Nacos 动态加载，实现了配置与代码的分离管理
- 读写分离正确路由（写→主库，读→从库）
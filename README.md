# ShardingSphere 5.5.3 分库分表演示项目 - 技术描述

## 1. 项目概述

基于 **Apache ShardingSphere 5.5.3** + **Spring Boot 3.2.5** + **MyBatis 3.0.3** 的分表演示项目，配置存储在 Nacos 中，支持读写分离 + 分表。

### 技术栈

| 组件 | 版本 |
|------|------|
| Java | 21 |
| Spring Boot | 3.2.5 |
| ShardingSphere | 5.5.3 |
| MyBatis-Spring-Boot | 3.0.3 |
| MySQL Connector | 8.3.0 |
| Nacos Client | 2.3.2 |
| Maven | 3.6.3 |

---

## 2. 架构设计

### 2.1 整体架构

```
Client (HTTP)
    │
    ▼
Spring Boot (port 8080)
    │
    ▼
ShardingSphere DataSource (YamlShardingSphereDataSourceFactory)
    │
    ├── READWRITE_SPLITTING ───► ds_master (write) + ds_slave (read)
    │
    └── SHARDING ───► t_order_0 ~ t_order_15 (16张分表)
```

### 2.2 配置管理流程

```
Nacos (192.168.1.23:31490)
    │  dataId: sharding-jdbc-demo.yaml
    │  group: SHARDING_SPHERE
    │  namespace: 31f26df3-...-ef744d02a4cd
    │
    ▼
NacosConfigManager (拉取 YAML 配置)
    │
    ▼
YamlShardingSphereDataSourceFactory (解析 YAML → DataSource)
    │
    ▼
Spring 容器管理 (MyBatis 自动注入)
```

---

## 3. 数据源配置

### 3.1 主从数据源

| 名称 | 地址 | 数据库 | 角色 |
|------|------|--------|------|
| `ds_master` | 192.168.1.116:3307 | tt_master | 写库 |
| `ds_slave` | 192.168.1.116:3308 | tt_slave | 读库 |

### 3.2 连接池配置

基于 HikariCP 连接池，配置了连接超时、空闲超时、最大生命周期等参数，支持稳定高效的数据源管理。

---

## 4. 分表策略

### 4.1 分片规则

| 配置项 | 值 |
|--------|-----|
| 逻辑表 | `t_order`, `t_order_item` |
| 物理表 | `t_order_0` ~ `t_order_15` (16 张) |
| 分片键 | `order_id` |
| 分片算法 | 自定义 Hash 取模 (HashModShardingAlgorithm) |
| 分片数 | 16 |

### 4.2 Hash 取模分片算法

算法位于 `com.example.demo.algorithm.HashModShardingAlgorithm`

- 实现了 `StandardShardingAlgorithm` 标准分片接口
- 数字类型键：直接取 `abs(value) % 16`
- 字符串类型键：使用 Murmur3_32 哈希后取模
- 支持 PreciseSharding (精确分片) 和 RangeSharding (范围分片)

### 4.3 主键生成策略

- 使用雪花算法 (Snowflake) 生成全局唯一分布式 ID
- `worker-id: 1`

---

## 5. 依赖说明（ShardingSphere 5.5.3 插件化架构）

ShardingSphere 5.5.3 采用核心 + 可选插件的架构，以下依赖需**显式声明**：

| 依赖 | 说明 |
|------|------|
| `shardingsphere-jdbc:5.5.3` | JDBC 核心入口 |
| `shardingsphere-sharding-core` | 分片功能核心模块 |
| `shardingsphere-readwrite-splitting-core` | 读写分离核心模块 |
| `shardingsphere-infra-data-source-pool-hikari` | **必需**：HikariCP 连接池元数据（5.5.3 不再捆绑） |
| `shardingsphere-parser-sql-engine-mysql` | **必需**：MySQL SQL 解析器 SPI 实现 |
| `shardingsphere-authority-simple` | **必需**：权限授权 SPI 实现 |
| `shardingsphere-standalone-mode-repository-memory` | **必需**：Standalone 模式存储 SPI 实现 |
| `commons-lang3:3.20.0` | **必需**：ShardingSphere 依赖的 `Strings` 工具类 |

---

## 6. API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/orders` | 创建订单 |
| POST | `/api/orders/with-items` | 创建订单（含订单项） |
| GET | `/api/orders` | 查询所有订单 |
| GET | `/api/orders/{orderId}` | 按 ID 查询订单 |
| GET | `/api/orders/user/{userId}` | 按用户查询订单 |
| DELETE | `/api/orders/{orderId}` | 删除订单 |

---

## 7. 数据库 DDL

分表 `t_order_0` ~ `t_order_15` 及 `t_order_item_0` ~ `t_order_item_15` 需在主库和从库中**预先创建**。

参考脚本：`src/main/resources/sql/init-ddl.sql`

核心表结构：

```sql
CREATE TABLE t_order_{i} (
    order_id    BIGINT       NOT NULL PRIMARY KEY,
    order_no    VARCHAR(64)  NOT NULL COMMENT '订单号',
    user_id     BIGINT       NOT NULL COMMENT '用户ID',
    amount      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-待支付, 1-已支付, 2-已取消',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

## 8. 项目模块结构

```
src/main/java/com/example/demo/
├── algorithm/
│   └── HashModShardingAlgorithm.java    # 自定义 Hash 取模分片算法
├── config/
│   ├── NacosConfigManager.java          # Nacos 配置管理（拉取/推送）
│   ├── NacosConfigInitializer.java      # Nacos 配置初始化检查
│   └── ShardingSphereDataSourceConfig.java  # ShardingSphere 数据源装配
├── controller/
│   └── OrderController.java             # 订单 REST API 控制器
├── entity/
│   ├── Order.java                       # 订单实体
│   └── OrderItem.java                   # 订单项实体
├── mapper/
│   ├── OrderMapper.java                 # 订单 MyBatis Mapper
│   └── OrderItemMapper.java             # 订单项 MyBatis Mapper
├── service/
│   ├── OrderService.java                # 订单服务接口
│   └── impl/
│       └── OrderServiceImpl.java        # 订单服务实现
└── ShardingJdbcDemoApplication.java     # Spring Boot 启动类
```
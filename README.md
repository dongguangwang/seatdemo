# Spring Cloud Alibaba 整合 Seata 分布式事务示例

本项目演示如何在 Spring Cloud Alibaba 微服务架构中整合 Seata 实现分布式事务管理。

## 📋 项目简介

Seata 是一款开源的分布式事务解决方案，致力于提供高性能和简单易用的分布式事务服务。本项目基于 Spring Cloud Alibaba，展示了如何使用 Seata 的 AT 模式处理跨服务的分布式事务问题。

### 核心特性

- ✅ 基于 Spring Cloud Alibaba 微服务架构
- ✅ 集成 Seata 1.x/2.x 版本
- ✅ 支持 AT 模式分布式事务
- ✅ 多服务协同事务示例
- ✅ 完整的异常回滚演示

## 🏗️ 系统架构

```
┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
│   Order Service │      │  Account Service│      │  Storage Service│
│                 │      │                 │      │                 │
│  @GlobalTransactional │  │                 │      │                 │
└────────┬────────┘      └────────┬────────┘      └────────┬────────┘
         │                        │                        │
         └────────────────────────┼────────────────────────┘
                                  │
                         ┌────────▼────────┐
                         │   Seata Server  │
                         │   (TC)          │
                         └────────┬────────┘
                                  │
                         ┌────────▼────────┐
                         │   MySQL DB      │
                         └─────────────────┘
```

## 🛠️ 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.x / 3.x | 基础框架 |
| Spring Cloud | 2021.x / 2022.x | 微服务框架 |
| Spring Cloud Alibaba | 2021.x / 2022.x | 阿里云微服务生态 |
| Seata | 1.x / 2.x | 分布式事务解决方案 |
| Nacos | 2.x | 服务注册与配置中心 |
| MySQL | 8.0+ | 关系型数据库 |
| MyBatis-Plus | 3.5.x | ORM 框架 |

## 📦 项目结构

```
project-root/
├── order-service/          # 订单服务（事务发起方）
│   ├── src/main/java/
│   │   └── controller/     # REST 控制器
│   │   ├── service/        # 业务逻辑层
│   │   └── mapper/         # 数据访问层
│   └── src/main/resources/
│       └── application.yml # 配置文件
├── account-service/        # 账户服务
├── storage-service/        # 库存服务
├── common/                 # 公共模块
└── sql/                    # 数据库脚本
```

## 🚀 快速开始

### 前置要求

- JDK 1.8+ (推荐 JDK 11/17)
- Maven 3.6+
- MySQL 8.0+
- Nacos Server 2.x
- Seata Server 1.x/2.x

### 1. 克隆项目

```bash
git clone <your-repo-url>.git
cd project-root
```

### 2. 数据库初始化

执行 `sql/` 目录下的 SQL 脚本：

```bash
# 创建数据库
mysql -u root -p < sql/init_database.sql

# 导入 Seata 相关表
mysql -u root -p < sql/seata_undo_log.sql

# 导入业务表
mysql -u root -p < sql/business_tables.sql
```

### 3. 启动 Nacos Server

```bash
# 下载并启动 Nacos
cd nacos/bin
sh startup.sh -m standalone  # Linux/Mac
startup.cmd -m standalone    # Windows
```

访问 Nacos 控制台：http://localhost:8848/nacos

### 4. 启动 Seata Server

```bash
# 方式一：直接运行
cd seata/bin
sh seata-server.sh -h localhost -p 8091 -m file

# 方式二：Docker 启动
docker run -d --name seata \
  -p 8091:8091 \
  -e SEATA_IP=localhost \
  -e SEATA_PORT=8091 \
  seataio/seata-server:latest
```

### 5. 配置修改

修改各服务的 `application.yml` 文件中的以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_db?useSSL=false&serverTimezone=UTC
    username: your_username
    password: your_password

cloud:
  nacos:
    server-addr: localhost:8848
    
seata:
  enabled: true
  application-id: ${spring.application.name}
  tx-service-group: default_tx_group
  service:
    vgroup-mapping:
      default_tx_group: default
    grouplist:
      default: localhost:8091
  registry:
    type: nacos
    nacos:
      server-addr: localhost:8848
  config:
    type: nacos
    nacos:
      server-addr: localhost:8848
      data-id: seataServer.properties
```

### 6. 启动服务

按以下顺序启动各微服务：

```bash
# 启动订单服务
cd order-service
mvn spring-boot:run

# 启动账户服务
cd ../account-service
mvn spring-boot:run

# 启动库存服务
cd ../storage-service
mvn spring-boot:run
```

## 💡 使用示例

### 全局事务注解

在订单服务的事务发起方法上添加 `@GlobalTransactional` 注解：

```java
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private StorageService storageService;
    
    @Override
    @GlobalTransactional(timeoutMills = 300000, name = "create-order-tx")
    public void createOrder(Order order) {
        // 1. 创建订单
        orderMapper.insert(order);
        
        // 2. 扣减库存
        storageService.decrease(order.getProductId(), order.getCount());
        
        // 3. 扣减账户余额
        accountService.decrease(order.getUserId(), order.getAmount());
        
        // 如果任何一步抛出异常，整个事务将回滚
    }
}
```

### 测试接口

```bash
# 创建订单（成功场景）
curl -X POST http://localhost:8081/order/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 100,
    "count": 2,
    "amount": 200.00
  }'

# 创建订单（模拟异常，触发回滚）
curl -X POST http://localhost:8081/order/create/test-rollback \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 100,
    "count": 2,
    "amount": 200.00
  }'
```

## 🔍 核心配置说明

### Seata 配置项

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `seata.enabled` | 是否启用 Seata | true |
| `seata.application-id` | 应用标识 | 应用名 |
| `seata.tx-service-group` | 事务组名称 | default_tx_group |
| `seata.service.vgroup-mapping` | 事务组与集群映射 | - |
| `seata.registry.type` | 注册中心类型 | file |
| `seata.config.type` | 配置中心类型 | file |

### undo_log 表

每个参与分布式事务的数据库都需要创建 `undo_log` 表：

```sql
CREATE TABLE IF NOT EXISTS `undo_log` (
  `branch_id` BIGINT NOT NULL COMMENT 'branch transaction id',
  `xid` VARCHAR(128) NOT NULL COMMENT 'global transaction id',
  `context` VARCHAR(128) NOT NULL COMMENT 'undo_log context,such as serialization',
  `rollback_info` LONGBLOB NOT NULL COMMENT 'rollback info',
  `log_status` INT(11) NOT NULL DEFAULT '0' COMMENT '0:normal status,1:defense status',
  `log_created` DATETIME(6) NOT NULL COMMENT 'create datetime',
  `log_modified` DATETIME(6) NOT NULL COMMENT 'modify datetime',
  UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='AT transaction mode undo table';
```

## 🧪 测试验证

### 成功提交测试

1. 确保账户余额和库存充足
2. 调用创建订单接口
3. 验证订单、账户、库存数据一致性

### 异常回滚测试

1. 调用模拟异常的接口
2. 验证所有服务数据是否回滚到事务前状态
3. 检查 `undo_log` 表的记录变化

## 📊 监控与管理

### Seata 控制台

如果使用 Seata 2.x，可以访问 Seata Console 查看事务详情：

```bash
# 启动 Seata Console
docker run -d --name seata-console \
  -p 7091:7091 \
  apache/seata-server:latest
```

### 日志查看

```bash
# 查看 Seata 服务端日志
tail -f seata/logs/seata/seata.log

# 查看客户端日志
tail -f order-service/logs/app.log
```

## ⚠️ 注意事项

1. **数据库要求**：必须使用支持本地事务的关系型数据库
2. **undo_log 表**：每个业务库都必须创建 `undo_log` 表
3. **主键要求**：业务表必须有主键
4. **隔离级别**：建议数据库隔离级别为 READ COMMITTED
5. **性能考虑**：分布式事务会带来一定性能开销，合理使用

## 🐛 常见问题

### Q1: 事务不生效？

- 检查 `@GlobalTransactional` 注解是否正确添加
- 确认 Seata 数据源代理是否生效
- 检查 `seata.enabled` 配置是否为 true

### Q2: 连接 Seata Server 失败？

- 确认 Seata Server 已启动
- 检查 `seata.service.grouplist` 配置
- 验证网络连通性

### Q3: 回滚失败？

- 检查 `undo_log` 表是否存在
- 查看 Seata Server 日志
- 确认数据库权限充足

## 📚 参考资料

- [Seata 官方文档](https://seata.io/zh-cn/)
- [Spring Cloud Alibaba 文档](https://spring-cloud-alibaba-group.github.io/github-pages/hoxton/zh-cn/index.html)
- [Seata GitHub 仓库](https://github.com/seata/seata)
- [AT 模式原理](https://seata.io/zh-cn/docs/user/mode/at.html)

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

本项目采用 Apache License 2.0 开源协议。

---

**作者**: Your Name  
**邮箱**: your.email@example.com  
**创建时间**: 2024 年

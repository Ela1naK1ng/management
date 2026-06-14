# 民宿管理系统后端服务

## 项目简介

基于 Spring Boot 3.x 的民宿管理系统后端服务，采用标准分层架构：Controller → Service → Mapper → Entity。

## 技术栈

- **框架**: Spring Boot 3.2.5
- **数据库**: SQLite (开发环境) / MySQL (生产环境)
- **ORM**: MyBatis Plus 3.5.5
- **认证**: JWT
- **加密**: BCrypt

## 模块划分

1. **登录认证模块** - 账号密码登录、手机验证码登录、注册、找回密码、JWT令牌签发校验
2. **用户管理模块** - 租客/房东账号管理、审核入驻、权限管理
3. **民宿&房间管理模块** - 民宿新增编辑、房间管理、图片上传
4. **房源查询模块** - 多条件检索、分页查询、热门推荐
5. **订单管理模块** - 订单创建、取消、确认预订、入住退房
6. **支付模块** - 模拟支付、支付回调、退款逻辑
7. **评价&互动模块** - 评价发表、回复、管理

## 项目结构

```
backend/
├── src/main/java/com/example/homestay/
│   ├── controller/     # REST API 控制层
│   ├── service/        # 业务逻辑层
│   ├── mapper/         # 数据访问层
│   ├── entity/         # 数据库实体
│   ├── dto/            # 数据传输对象
│   ├── config/         # 配置类
│   ├── util/           # 工具类
│   ├── exception/      # 异常处理
│   └── HomestayApplication.java
├── src/main/resources/
│   ├── application.yml # 应用配置
│   └── schema.sql      # 数据库初始化脚本
└── pom.xml             # Maven 配置
```

## 角色说明

| 角色ID | 角色名称 | 说明 |
|--------|----------|------|
| 1 | 管理员 | 系统管理员，拥有所有权限 |
| 2 | 租客 | 普通用户，可预订民宿 |
| 3 | 房东 | 民宿所有者，可管理房源 |

## 订单状态

| 状态码 | 状态名称 | 说明 |
|--------|----------|------|
| 1 | 待确认 | 订单已创建，等待房东确认 |
| 2 | 已确认 | 房东已确认，等待入住 |
| 3 | 已入住 | 租客已办理入住 |
| 4 | 已完成 | 租客已退房，订单完成 |
| 5 | 已取消 | 订单已取消 |

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.8+

### 启动步骤

1. 克隆项目到本地
2. 进入项目目录：`cd backend`
3. 运行命令：`mvn spring-boot:run`
4. 服务启动后访问：`http://localhost:8080`

### 默认账号

- 管理员: `admin / admin123`

## API 接口

### 认证接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/auth/login` | POST | 用户登录 |
| `/api/auth/register` | POST | 用户注册 |
| `/api/auth/send-sms` | POST | 发送验证码 |

### 用户管理 (管理员)

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/admin/tenants` | GET | 获取租客列表 |
| `/api/admin/owners` | GET | 获取房东列表 |
| `/api/admin/users/{userId}` | GET | 获取用户详情 |
| `/api/admin/users/{userId}/disable` | PUT | 禁用用户 |
| `/api/admin/users/{userId}/enable` | PUT | 启用用户 |

### 民宿管理

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/hotels` | GET | 搜索民宿列表 |
| `/api/hotels/{hotelId}` | GET | 获取民宿详情 |
| `/api/hotels/popular` | GET | 获取热门民宿 |
| `/api/owner/hotels` | POST | 创建民宿 |
| `/api/admin/hotels/{hotelId}/audit` | PUT | 审核民宿 |

### 订单管理

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/orders` | POST | 创建订单 |
| `/api/orders` | GET | 获取个人订单 |
| `/api/owner/orders/{orderId}/confirm` | PUT | 确认订单 |
| `/api/owner/orders/{orderId}/check-in` | PUT | 办理入住 |
| `/api/owner/orders/{orderId}/check-out` | PUT | 办理退房 |

## 配置说明

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:sqlite:./example_db.sqlite
    driver-class-name: org.sqlite.JDBC

jwt:
  secret: homestay-management-system-secret-key-2024
  expiration: 86400000
```

## License

MIT License
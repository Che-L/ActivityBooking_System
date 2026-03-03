# 活动/课程预约抢名额系统 — 开发日志

**项目目标**：  
使用 Spring Boot + MySQL + Redis 实现一个多人同时抢名额的活动预约系统，支持用户注册登录、活动管理、抢名额功能，重点展示高并发处理能力与工程化实践。

---

## 📅 开发进度

### ✅ 步骤 1：Spring Boot 项目初始化
**完成内容**：
1. 在 IntelliJ IDEA 中创建 Spring Boot 项目（Maven 构建，Java 19，Spring Boot 4.0.2）
2. 添加依赖：Spring Web、Spring Data JPA、MySQL Driver、Spring Security、Spring Data Redis、Lombok
3. 配置 application.properties（数据库连接、Redis、JWT、端口等）
4. 搭建项目基础包结构：
```
com.project.activitybooking
├── config
│   ├── JwtFilter.java
│   ├── JwtUtil.java
│   ├── RedisConfig.java
│   └── SecurityConfig.java
├── controller
│   ├── ActivityBookingController.java
│   ├── ActivityController.java
│   ├── GlobalExceptionHandler.java
│   ├── RedisController.java
│   └── UserController.java
├── entity
│   ├── Activity.java
│   ├── ActivityBooking.java
│   └── User.java
├── repository
│   ├── ActivityBookingRepository.java
│   ├── ActivityRepository.java
│   └── UserRepository.java
├── service
│   ├── ActivityBookingService.java
│   ├── ActivityService.java
│   ├── BookingQueueConsumer.java
│   ├── RedisService.java
│   └── UserService.java
└── ActivityBookingSystemApplication.java
```

---

### ✅ 步骤 2：Docker 环境搭建
**完成内容**：
- 使用 Docker Compose 启动 MySQL 和 Redis
- MySQL 配置：
    - 数据库：activity_booking
    - 用户：bowen / 密码：bowen123
- Redis 使用默认端口 6379
- 验证容器运行正常

---

### ✅ 步骤 3：数据库建表
**完成内容**：

1. **用户表 `user`**
```sql
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
);
```

2. **活动表 `activity`**
```sql
CREATE TABLE `activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `description` TEXT,
  `totalSlots` INT NOT NULL,
  `remainingSlots` INT NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  `startTime` DATETIME,
  `endTime` DATETIME,
  `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
);
```

3. **报名记录表 `activity_booking`**（唯一约束防止重复报名）
```sql
CREATE TABLE `activity_booking` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `userId` BIGINT NOT NULL,
  `activityId` BIGINT NOT NULL,
  `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_user` FOREIGN KEY (`userId`) REFERENCES `user`(`id`),
  CONSTRAINT `fk_activity` FOREIGN KEY (`activityId`) REFERENCES `activity`(`id`),
  UNIQUE KEY `uk_user_activity` (`userId`, `activityId`)
);
```

---

### ✅ 步骤 4：用户模块实现
**完成内容**：
- User 实体 + Repository + Service + Controller
- 用户注册接口 `POST /users/register`
- 用户登录接口 `POST /users/login`，返回 JWT Token

---

### ✅ 步骤 5：活动模块实现
**完成内容**：
- Activity 实体 + Repository + Service + Controller
- 活动 CRUD 接口：
    - `POST /activity/create`
    - `GET /activity/list`
    - `GET /activity/{id}`
    - `PUT /activity/update`
    - `DELETE /activity/{id}`

---

### ✅ 步骤 6：基础抢名额功能（Redis 原子减库存）
**完成内容**：
- ActivityBooking 实体 + Repository
- Redis 原子减库存（`decrement`）防止超卖
- 防重复报名校验
- Controller `POST /booking/book`
- Redis 库存初始化 `POST /booking/initAllRedis`

---

### ✅ 步骤 7：Lua 脚本抢名额（高并发安全）
**完成内容**：
- Lua 脚本原子执行三步操作：
    1. 检查库存是否 > 0
    2. 检查用户是否已报名
    3. 扣减库存 + 加入已报名用户集合
- Controller `POST /booking/bookLua`
- Redis 数据结构：
    - `activity_slots:<activityId>` → String（库存数量）
    - `activity_user:<activityId>` → Set（已报名用户 ID）

**意义**：防止超卖和重复报名，性能优于基础版

---

### ✅ 步骤 8：异步落库
**完成内容**：
- `bookLua` 抢名额成功后将记录推入 Redis List 队列 `booking_queue`
- `BookingQueueConsumer` 每 20ms 消费队列，异步写入数据库
- 启动类添加 `@EnableScheduling` 启用定时任务
- 系统启动时自动执行 `initAllRedis` 初始化 Redis 库存

**意义**：前端响应更快，数据库写入压力均匀分摊

---

### ✅ 步骤 9：全局异常处理
**完成内容**：
- 新增 `GlobalExceptionHandler`（`@RestControllerAdvice`）
- 统一捕获 `RuntimeException` 和 `Exception`，返回规范错误信息
- 所有 Controller 去除 `try-catch`，代码更简洁

---

### ✅ 步骤 10：JWT 鉴权
**完成内容**：
- 引入 `jwt` 依赖，实现 `JwtUtil`（生成/解析/验证 Token）
- 实现 `JwtFilter`（`OncePerRequestFilter`，拦截所有请求验证 Token）
- 更新 `SecurityConfig`：
    - `/users/register`、`/users/login` 放行
    - 其余所有接口需携带有效 JWT Token
- Token 携带用户名和角色信息（`STUDENT` / `ADMIN`）

**意义**：接口安全保护，生产级鉴权方案

---

### ✅ 步骤 11：Docker 完整部署
**完成内容**：
- 编写 `Dockerfile`，将 Spring Boot 应用打包为 Docker 镜像
- 更新 `docker-compose.yml`，整合 MySQL + Redis + Spring Boot 三个服务
- 配置服务依赖顺序（Spring Boot 等待 MySQL 和 Redis 就绪后启动）
- 实现 `docker-compose up -d` 一键启动完整演示环境

**意义**：无需本地配置环境，一键启动所有服务，具备生产级部署能力

---

### ✅ 步骤 12：全链路日志（AOP）
**完成内容**：
- 新增 `LogAspect`（`@Aspect` + `@Component`）
- 使用 `@Around` 拦截所有 Controller 请求，记录：
  - 请求方法（GET / POST 等）
  - 请求路径
  - 当前登录用户
  - 请求参数
  - 接口耗时
  - 执行状态（SUCCESS / ERROR）
- 日志示例：
```
[POST] /booking/bookLua | user=user1 | params=[1, 1] | 耗时=18ms | 状态=SUCCESS
[POST] /booking/bookLua | user=user1 | params=[1, 1] | 耗时=5ms | 状态=ERROR: No slots remaining
```

**意义**：每次请求全程可追踪，便于排查问题和性能分析

---

## 📌 接口总览

| 方法 | 路径 | 说明 | 是否需要 Token |
|------|------|------|--------------|
| POST | /users/register | 用户注册 | ❌ |
| POST | /users/login | 用户登录，返回 JWT | ❌ |
| POST | /activity/create | 创建活动 | ✅ |
| GET  | /activity/list | 查询所有活动 | ✅ |
| GET  | /activity/{id} | 查询单个活动 | ✅ |
| PUT  | /activity/update | 更新活动 | ✅ |
| DELETE | /activity/{id} | 删除活动 | ✅ |
| POST | /booking/initAllRedis | 初始化 Redis 库存 | ✅ |
| POST | /booking/book | 基础版抢名额 | ✅ |
| POST | /booking/bookLua | Lua 脚本抢名额（推荐）| ✅ |

---

## 🔹 技术栈

| 技术 | 用途 |
|------|------|
| Spring Boot 4.0.2 | 主框架 |
| Spring Security + JWT | 鉴权 |
| MySQL 8.0 | 持久化存储 |
| Redis 7 | 库存缓存 + 异步队列 |
| Lua 脚本 | Redis 原子操作 |
| Docker Compose | 环境部署 |
| Hibernate / JPA | ORM |
| Lombok | 简化代码 |
| AOP（AspectJ） | 全链路日志 |


---

## 🔹 项目总结

### 核心亮点
1. **Redis + Lua 原子操作** — 高并发下防超卖、防重复报名，秒杀级安全
2. **异步落库** — Redis Queue 缓冲写请求，数据库压力均匀分摊，响应更快
3. **JWT 无状态鉴权** — 登录返回 Token，接口全面保护，适合分布式部署
4. **AOP 全链路日志** — 无侵入式记录每次请求，系统可观测性强
5. **Docker Compose 一键部署** — MySQL + Redis + Spring Boot 三服务统一管理

### 启动方式
```bash
# 一键启动
docker-compose up -d

# 重新打包部署（代码有修改时）
mvn clean package -DskipTests
docker-compose down
docker-compose up -d --build
```

### 后续可扩展方向
- **限流策略** — Redis + Lua 令牌桶，防止接口被瞬时刷爆
- **活动状态管理** — 根据 `startTime/endTime` 自动控制抢名额时间窗口
- **密码加密** — 引入 BCrypt 对用户密码加密存储
- **消息队列升级** — 将 Redis Queue 替换为 RabbitMQ / Kafka，提升可靠性
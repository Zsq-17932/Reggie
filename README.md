# 瑞吉外卖（Reggie Takeout）

> 《Spring Boot 企业级开发》第 10 章综合实战项目 —— 一套完整的**外卖订餐系统**，包含管理端（商家后台）与用户端（顾客点餐），并在其上完成了 5 个**登录与安全**练习。

<p>
<img src="docs/screenshots/07-admin-login.png" width="330" alt="管理端登录">
<img src="docs/screenshots/06-front-login.png" width="330" alt="用户端登录">
</p>

---

## 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [功能清单](#功能清单)
- [快速开始](#快速开始)
- [默认账号](#默认账号)
- [接口一览](#接口一览)
- [项目结构](#项目结构)
- [登录与安全设计（5 个练习）](#登录与安全设计5-个练习)
- [数据库表](#数据库表)
- [常见问题](#常见问题)

---

## 项目简介

一套面向教学的外卖系统，覆盖「员工管理 → 菜品/套餐维护 → 顾客下单 → 订单处理」的完整业务闭环。

- **管理端**：员工登录、分类管理、菜品管理（图片上传、口味）、套餐管理、订单明细
- **用户端**：手机验证码登录、地址簿、菜品展示、购物车、下单、我的订单
- **安全设计**：登录拦截过滤器、公共字段自动填充（ThreadLocal）、登录失败锁定、令牌版本号失效机制

## 技术栈

| 分类 | 选型 |
|---|---|
| 框架 | Spring Boot 2.7.18 |
| 持久层 | MyBatis-Plus 3.5.3.1 |
| 数据库 | MySQL 8.0 |
| 模板/前端 | 原生 HTML + CSS + 原生 fetch（无 CDN 依赖，离线可用） |
| JSON | Jackson（自定义 `JacksonObjectMapper`）+ fastjson（过滤器响应） |
| 工具 | Lombok 1.18.34、Hutool Style 工具类 |
| 构建 | Maven，编译目标 Java 11（实测可在 JDK 17 / 22 上编译运行） |

## 功能清单

### 管理端

| 模块 | 功能点 |
|---|---|
| 登录管理 | 员工登录（MD5 密码）、退出、过滤器拦截未登录访问 |
| 分类管理 | 增删改查、分页、删除前校验是否被菜品/套餐关联 |
| 菜品管理 | 增删改查、图片上传与回显、口味管理（先删后加）、启售/停售、批量删除 |
| 套餐管理 | 增删改查、套餐菜品关系（份数）、启售/停售、批量删除 |
| 订单明细 | 订单分页、订单号与时间范围筛选、查看明细、派送/完成 |

### 用户端

| 模块 | 功能点 |
|---|---|
| 登录 | 手机号 + 验证码，验证码打印到控制台（教学演示），手机号不存在自动注册 |
| 地址簿 | 增删改查、设置默认地址（先清零再置一） |
| 菜品展示 | 左侧分类 + 右侧菜品/套餐卡片，菜品可选口味 |
| 购物车 | 加购、加减数量、清空 |
| 下单 | 组装订单 + 订单明细 + 清空购物车（单事务） |
| 我的订单 | 查询本人订单及明细 |

## 快速开始

### 1. 建库

```bash
mysql -uroot -p < sql/db_reggie.sql
```

或用 Navicat 导入 `sql/db_reggie.sql`，会自动创建 `reggie` 库、11 张表与初始化数据。

### 2. 修改配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/reggie?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: 你的数据库密码        # ← 改这里

reggie:
  path: D:\img\                    # ← 菜品图片上传目录，Windows 注意用双反斜杠，目录不存在会自动创建
```

### 3. 启动

在 IDEA 中运行 `com.itheima.reggie.ReggieApplication`，或：

```bash
mvn spring-boot:run
```

看到 `Tomcat started on port(s): 8080` 即成功。

### 4. 访问

| 端 | 地址 | 说明 |
|---|---|---|
| 管理端 | http://localhost:8080/login.html | 员工后台 |
| 用户端 | http://localhost:8080/front/login.html | 建议按 F12 切手机模式查看 |

## 默认账号

| 账号 | 密码 / 验证码 |
|---|---|
| 管理端 `admin` | `123456` |
| 用户端 | 任意 11 位手机号，验证码打印在 **IDEA 控制台**（搜索「短信验证码」） |

## 接口一览

### 员工 / 文件

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/employee/login` | 员工登录（失败 5 次锁定 5 分钟） |
| POST | `/employee/logout` | 员工退出 |
| POST | `/employee/changePassword` | 修改密码（使旧会话立即失效） |
| POST | `/common/upload` | 图片上传 |
| GET | `/common/download?name=` | 图片下载 |

### 员工管理扩展接口（课后任务）

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/admin/employee/{id}` | 按编号查询账号；编号不存在时返回 `code=200, data=null`，并隐藏 `password`、`tokenVersion` |
| GET | `/admin/employees?name=&status=` | 带可选条件的员工列表；`name` 模糊匹配、`status` 精确匹配，两个参数可任意组合 |
| PUT | `/admin/employees/disable` | **任务三：批量停用员工**；请求体为员工 id 的 JSON 数组，成功时 `data` 为本次实际停用数量 |

### 分类 / 菜品 / 套餐

| 方法 | 路径 | 说明 |
|---|---|---|
| GET / POST / PUT / DELETE | `/category` | 分类增删改查 |
| GET | `/category/page?page&pageSize` | 分类分页 |
| GET | `/category/list?type=` | 分类下拉（1 菜品 / 2 套餐） |
| GET / POST / PUT / DELETE | `/dish` | 菜品增删改查（含口味） |
| GET | `/dish/page?page&pageSize&name` | 菜品分页（带分类名） |
| POST | `/dish/status/{status}?ids=` | 菜品启售/停售 |
| GET | `/dish/list?categoryId&status` | 菜品列表（带口味） |
| GET / POST / PUT / DELETE | `/setmeal` | 套餐增删改查（含套餐菜品关系） |
| GET | `/setmeal/list?categoryId&status` | 套餐列表 |

### 用户端

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/user/sendMsg` | 发送验证码（打印控制台） |
| POST | `/user/login` | 手机号登录 / 自动注册 |
| POST | `/user/logout` | 退出登录 |
| GET / POST / PUT / DELETE | `/addressBook` | 地址簿 |
| PUT | `/addressBook/default` | 设置默认地址 |
| GET | `/addressBook/default` | 查询默认地址 |
| GET / POST / DELETE | `/shoppingCart/list` `/add` `/sub` `/clean` | 购物车 |
| POST | `/order/submit` | 提交订单 |
| GET | `/order/userPage` | 我的订单 |
| GET | `/order/page` | 订单分页（管理端） |
| PUT | `/order` | 修改订单状态 |

## 项目结构

```
reggie
├── pom.xml
├── sql/                                  建库脚本与变更脚本
└── src/main
    ├── java/com/itheima/reggie
    │   ├── ReggieApplication.java        @MapperScan + @ServletComponentScan
    │   ├── common/                       R、BaseContext、异常处理、Jackson 映射器、
    │   │                                 MyMetaObjectHandler、LoginAttemptLimiter
    │   ├── config/                       MybatisPlusConfig（分页）、SpringMvcConfig（静态资源 + JSON）
    │   ├── controller/                   Employee/Category/Dish/Setmeal/Order/User/
    │   │                                 AddressBook/ShoppingCart/Common
    │   ├── dto/                          DishDto、SetmealDto、OrdersDto
    │   ├── entity/                       11 张表实体
    │   ├── filter/                       LoginCheckFilter（登录拦截 + 令牌版本 + ThreadLocal 清理）
    │   ├── mapper/                       BaseMapper 接口
    │   ├── service/ + service/impl/      IService 分层
    │   └── utils/                        ValidateCodeUtils
    ├── resources
    │   ├── application.yml
    │   └── static/                       管理端 5 页 + front/ 用户端 5 页
    └── test/java/com/itheima/reggie       EnvCheckTest、ThreadLocalLeakTest
```

## 登录与安全设计（5 个练习）

### 练习 1：验证码真随机，不回传前端

6 位随机码只写入 Session 并打印到控制台，接口响应不含验证码；登录成功后立即从 Session 移除（用过即焚）。

<img src="docs/screenshots/01-captcha.png" width="720">

### 练习 2：登录失败次数限制

`ConcurrentHashMap` 记录每个账号的失败次数与锁定时间：5 分钟内失败 5 次 → 锁定 5 分钟，登录成功清零。锁定期间正确密码也拒绝。

<img src="docs/screenshots/02-login-limit.png" width="720">

> 内存实现，应用重启即清零；生产环境应改为 Redis（带 TTL，多实例共享）。

### 练习 3：用户端退出登录

`POST /user/logout` 直接 `session.invalidate()`，服务端会话立即销毁。

<img src="docs/screenshots/03-logout.png" width="720">

**JWT 方案对比（思考题）**：JWT 无状态，服务端默认无法让旧令牌失效（没有 Session 可删）。要实现「退出即失效」必须引入外部状态，三选一：

1. **Redis 黑名单** —— 退出时把 token / jti 写入黑名单，TTL = 令牌剩余有效期
2. **token_version** —— 用户表存版本号，签发时写入载荷，校验时比对（见练习 4）
3. **短有效期 access token + 可撤销 refresh token**

> 结论：JWT 用「不可撤销」换来了「无状态、易水平扩展」。

### 练习 4：改密码后旧令牌立即失效

`employee` 表新增 `token_version`；登录时把版本号写入 Session；过滤器每次请求比对 Session 与数据库版本，不一致则销毁会话并返回 `NOTLOGIN`；修改密码时版本号 +1。

<img src="docs/screenshots/04-token-version.png" width="720">

> 每个请求读一次数据库，生产可用 Redis 缓存版本号。过滤器不是 Spring Bean，通过 `WebApplicationContextUtils` 取出 Mapper。

### 练习 5：ThreadLocal 泄漏复现与修复

`BaseContext` 用 ThreadLocal 保存当前登录用户 id。Tomcat 线程池复用线程，**不清理**就会把上一个用户的数据带给下一个请求。修复：过滤器整段逻辑置于 `try`，`finally` 中 `BaseContext.remove()`。

<img src="docs/screenshots/05-threadlocal.png" width="720">

`ThreadLocalLeakTest` 用单线程池模拟线程复用，两个用例分别验证「不清理 → 读到 1001」与「已清理 → 读到 null」。

## 课后任务三：批量停用员工

对应作业「把这四个接口补完，打成 jar 交上来」的第 3 项；第 1、2 项此前已提交，本次同时验证了打包后的 jar 可以直接运行。

### 接口

```http
PUT /admin/employees/disable
Content-Type: application/json

[2, 3]
```

需先登录管理端账号；未登录会被 `LoginCheckFilter` 拦截并返回 `{"code":401,"msg":"NOTLOGIN"}`。

成功响应示例（`data` 是本次实际停用的员工数量）：

```json
{"code":200,"msg":"操作成功","data":2,"count":null}
```

### 实现要点

- **控制器** `AdminEmployeeController#disable`：校验请求体必须是非空的正整数 id 数组；先按 `LinkedHashSet` 去重，再调用 Service。
- **Service** `EmployeeServiceImpl#disableByIds`：一次查出真实存在的员工，只处理启用中的账号；在一个事务里批量把 `status` 置为 `0`，并自动填充 `updateTime`、`updateUser`。
- **停用立即生效**：停用时把 `tokenVersion + 1`。`LoginCheckFilter` 每次请求都会比对 Session 与数据库中的令牌版本，因此被停用员工的旧 Session 下一次请求即返回 401；重新登录时由既有登录逻辑返回 `4003 账号已被禁用`。
- **幂等**：已停用的账号、不存在的 id 直接跳过；重复的 id 只处理一次。重复调用返回 `data=0`，不会重复累加令牌版本。
- **异常约定**：空数组、缺失请求体、`null`、非正数 id、非数组/非法 JSON 均返回 `code=400`；未登录返回 `code=401`。

### 验证

`AdminEmployeeControllerTest` 覆盖参数校验与去重，`AdminEmployeeDisableTest` 连接真实 MySQL 并用测试事务回滚，覆盖批量停用、跳过已停用/不存在账号、令牌版本递增与幂等。`mvn clean package` 共 8 个测试全部通过，生成可执行 jar `target/reggie-1.0-SNAPSHOT.jar`。

实际运行截图（`java -jar` 启动打包后的 jar 后，用 curl 正常与异常调用）：

![批量停用运行结果](docs/screenshots/08-employee-batch-disable.png)

![批量停用数据库落库与异常路径](docs/screenshots/09-employee-batch-disable-db.png)

> 截图中的 `9001`–`9004` 是为验证临时插入的测试员工，验证后已从本地数据库清理，不影响原库数据。

## 数据库表

| 表 | 说明 |
|---|---|
| `employee` | 员工（含 token_version） |
| `category` | 菜品/套餐分类 |
| `dish` / `dish_flavor` | 菜品 / 菜品口味 |
| `setmeal` / `setmeal_dish` | 套餐 / 套餐菜品关系 |
| `user` | 用户（C 端顾客） |
| `address_book` | 地址簿 |
| `shopping_cart` | 购物车 |
| `orders` / `order_detail` | 订单 / 订单明细 |

## 常见问题

| 现象 | 原因与解决 |
|---|---|
| 页面 404 | 继承了 `WebMvcConfigurationSupport` 会导致静态资源自动映射失效，需在 `SpringMvcConfig#addResourceHandlers` 手动映射 `classpath:/static/` |
| `Port 8080 was already in use` | 有残留 java 进程占用端口，任务管理器结束 `java.exe` 或改 `server.port` |
| 用户端登录提示验证码失效 | 验证码存在 Session 中，刷新页面会换 Session，重新点「获取验证码」 |
| 菜品/套餐新增报 `code cannot be null` | `dish.code` / `setmeal.code` 为 NOT NULL，后端已自动生成 6 位商品码；旧库需执行 `sql/alter_dish_code.sql` |
| 菜品新增报 `token_version` 相关错误 | 执行 `sql/alter_add_token_version.sql` 为旧库补充字段 |
| 上传图片后列表不显示 | 检查 `reggie.path` 目录是否存在（不存在会自动创建），且 `/common/**` 在过滤器白名单内 |

---

## 说明

本项目为课程教学实践，未接入真实支付与短信服务（下单直接置为「待派送」，验证码输出到控制台）。

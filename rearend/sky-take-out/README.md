# 拾味智能点餐服务平台

> 🏗️ Spring Boot 3.5 + Java 17 + MyBatis + MySQL + Redis + Spring AI + WebSocket

O2O 外卖点餐管理平台，涵盖用户端（微信小程序点餐）与管理端（商家后台管理），独立完成后端 70+ RESTful 接口。

---

## ✨ 功能模块

### 管理端（/admin）
- 员工管理（登录/增删改查/状态切换）
- 菜品分类管理、菜品 CRUD（含口味管理）
- 套餐管理（套餐+菜品关联）
- 订单管理（接单/拒单/派送/完成/取消/退款）
- 数据统计（营业额/用户/订单/销量 Top10）
- 运营报表导出（Excel）

### 用户端（/user）
- 微信小程序登录
- 菜品浏览/搜索、套餐浏览
- 购物车管理
- 下单 + 微信支付
- 地址管理
- 历史订单/再来一单/催单
- **AI 智能点餐助手** — 自然语言对话式点餐

---

## 🛠️ 技术栈

| 层级 | 技术 |
|------|------|
| 核心框架 | Spring Boot 3.5, Spring MVC, Spring AOP |
| ORM | MyBatis, PageHelper |
| 数据库 | MySQL 8.0, Druid 连接池 |
| 缓存 | Redis (Spring Data Redis) |
| 认证 | JJWT 双 Token (管理端 + 用户端) |
| API 文档 | Knife4j (OpenAPI 3.0) |
| 文件存储 | 阿里云 OSS |
| 支付 | 微信支付 API v3 |
| 地图 | 百度地图 API |
| AI | Spring AI 1.0.0 + DeepSeek (Function Calling + SSE) |
| 实时通信 | WebSocket (Jakarta) |
| 报表 | Apache POI (Excel) |
| 工具 | Lombok, FastJSON, Jackson, HttpClient |

---

## 📁 项目结构

```
sky-take-out/
├── sky-common/       # 公共模块：常量、枚举、异常、工具类、统一响应
├── sky-pojo/         # 数据模型：Entity、DTO、VO
├── sky-server/       # 业务核心：Controller、Service、Mapper、AOP、WebSocket、AI
└── pom.xml           # Maven 父 POM（多模块管理）
```

---

## 🚀 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+

### 1. 克隆项目
```bash
git clone https://github.com/你的用户名/sky-take-out.git
cd sky-take-out
```

### 2. 配置环境
```bash
# 复制配置模板
cp sky-server/src/main/resources/application-dev.yml.example \
   sky-server/src/main/resources/application-dev.yml

# 编辑 application-dev.yml，填入你的数据库/Redis/OSS/微信/DeepSeek 配置
```

### 3. 初始化数据库
```sql
CREATE DATABASE sky_take_out DEFAULT CHARACTER SET utf8mb4;
-- 然后导入项目提供的 SQL 初始化脚本（如果有）
```

### 4. 启动项目
```bash
mvn clean install -DskipTests
cd sky-server
mvn spring-boot:run
```

### 5. 访问
- 管理端 API 文档: http://localhost:8080/doc.html
- AI 点餐接口: POST http://localhost:8080/user/ai/chat

---

## 🔒 安全提示

- `application-dev.yml` 已在 `.gitignore` 中排除，包含真实密钥的配置不会被提交
- 请使用 `application-dev.yml.example` 作为配置模板
- 建议生产环境使用环境变量或配置中心管理敏感信息

---

## 📝 License

本项目仅用于学习交流，不用于商业用途。

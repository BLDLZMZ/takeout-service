# 🍜 拾味智能点餐平台 (Sky Take-Out)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk)](https://openjdk.org/projects/jdk/17/)
[![Vue](https://img.shields.io/badge/Vue-3.x-4FC08D?logo=vuedotjs)](https://vuejs.org)

O2O 外卖点餐管理平台，涵盖**用户端**（微信小程序点餐 + AI 智能点餐助手）与**管理端**（商家后台管理），独立完成 70+ RESTful API 接口。

---

## ✨ 功能亮点

### 🔧 管理端 (`/admin`)
- 👥 员工管理 — 登录认证、增删改查、账号状态切换
- 🍱 菜品管理 — 分类管理、菜品 CRUD（含口味规格）
- 📦 套餐管理 — 套餐与菜品关联绑定
- 📋 订单管理 — 接单/拒单/派送/完成/取消/退款全流程
- 📊 数据统计 — 营业额/用户/订单/销量 Top10 报表
- 📑 运营报表 — Apache POI 导出 Excel 报表

### 👤 用户端 (`/user`)
- 🔐 微信小程序一键登录
- 🔍 菜品/套餐浏览与搜索
- 🛒 购物车管理
- 💰 下单 + 微信支付（API v3）
- 📍 地址管理（百度地图集成）
- 📝 历史订单 / 再来一单 / 催单
- 🤖 **AI 智能点餐助手** — 自然语言对话式点餐（Spring AI + DeepSeek + SSE 流式输出）

### 💡 其它特性
- 🔔 商家端 WebSocket 实时来单提醒
- ⏰ 订单状态定时自动处理（Spring Task）
- 🗂️ 阿里云 OSS 文件上传
- 📖 Knife4j 在线 API 文档

---

## 🛠️ 技术栈

| 层级 | 技术 |
|------|------|
| 核心框架 | Spring Boot 3.5、Spring MVC、Spring AOP |
| ORM | MyBatis + PageHelper 分页 |
| 数据库 | MySQL 8.0 + Druid 连接池 |
| 缓存 | Redis（Spring Data Redis） |
| 认证授权 | JJWT（双 Token：管理端 + 用户端） |
| API 文档 | Knife4j（OpenAPI 3.0） |
| 文件存储 | 阿里云 OSS |
| 支付 | 微信支付 API v3 |
| 地图服务 | 百度地图 API |
| AI 大模型 | Spring AI 1.0.0 + DeepSeek（Function Calling + SSE 流式） |
| 实时通信 | WebSocket（Jakarta） |
| 报表导出 | Apache POI（Excel） |
| 工具库 | Lombok、FastJSON、Jackson、Apache HttpClient |

---

## 📁 项目结构

```
takeout_service/
├── dataBase/                    # 数据库脚本与设计文档
│   ├── sky.sql                 # 数据库初始化 SQL
│   └── 数据库设计文档.md        # 数据库表结构说明
├── frontend/                    # 前端项目
│   ├── nginx-1.20.2/           # Nginx 部署配置（管理端 Web）
│   │   └── html/sky/           # Vue 管理端（编译产物）
│   └── mp-weixin/              # 微信小程序（uni-app → 用户端）
├── rearend/                     # 后端项目
│   └── sky-take-out/           # Maven 多模块父工程
│       ├── sky-common/         # 公共模块：常量、枚举、异常、工具类
│       ├── sky-pojo/           # 数据模型：Entity、DTO、VO
│       ├── sky-server/         # 业务核心：Controller、Service、Mapper
│       └── pom.xml             # Maven 父 POM
├── .gitignore
├── LICENSE
└── README.md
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
cp rearend/sky-take-out/sky-server/src/main/resources/application-dev.yml.example \
   rearend/sky-take-out/sky-server/src/main/resources/application-dev.yml

# 编辑 application-dev.yml，填入你的数据库/Redis/OSS/微信/DeepSeek 等配置
# ⚠️ 该文件已在 .gitignore 中排除，不会被提交到仓库
```

### 3. 初始化数据库
```sql
-- 创建数据库
CREATE DATABASE sky_take_out DEFAULT CHARACTER SET utf8mb4;

-- 导入项目提供的 SQL 脚本
source dataBase/sky.sql;
```

### 4. 启动后端
```bash
cd rearend/sky-take-out
mvn clean install -DskipTests
cd sky-server
mvn spring-boot:run
```

### 5. 访问
| 地址 | 说明 |
|------|------|
| http://localhost:8080/doc.html | Knife4j API 文档 |
| http://localhost:8080 | 后端服务 |
| `frontend/mp-weixin/` | 微信小程序（用微信开发者工具打开） |

---

## 🔒 安全说明

- `application-dev.yml` 已在 `.gitignore` 中排除，含真实密钥的配置**永远不会**被提交
- 使用 `application-dev.yml.example` 作为配置模板（已脱敏）
- **强烈建议**：将 API 密钥（OSS、微信、DeepSeek、百度地图）在对应平台重新生成，避免本地泄露风险

---

## 📝 License

本项目基于 [MIT License](LICENSE) 开源，仅供学习交流使用。

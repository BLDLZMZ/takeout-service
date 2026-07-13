<div align="center">

<img src="frontend/nginx-1.20.2/html/sky/img/logo.38b01728.png" width="120" alt="logo">

# 🍜 拾味 · 智能点餐服务平台

*Sky Take-Out — O2O 外卖点餐一站式解决方案*

[![License](https://img.shields.io/badge/license-MIT-yellow?style=flat-square)](LICENSE)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-6.x-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.x-000000?style=flat-square&logo=mybatis&logoColor=white)](https://mybatis.org/)
[![WebSocket](https://img.shields.io/badge/WebSocket-Jakarta-010101?style=flat-square&logo=websocket&logoColor=white)](https://jakarta.ee/)
[![uni-app](https://img.shields.io/badge/uni--app-3.x-2B9939?style=flat-square&logo=vue.js&logoColor=white)](https://uniapp.dcloud.net.cn/)
[![Vue](https://img.shields.io/badge/Vue-3.x-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white)](https://vuejs.org/)
[![DeepSeek](https://img.shields.io/badge/AI-DeepSeek-536DFE?style=flat-square&logo=openai&logoColor=white)](https://deepseek.com/)
[![WeChat](https://img.shields.io/badge/支付-微信_v3-07C160?style=flat-square&logo=wechat&logoColor=white)](https://pay.weixin.qq.com/)

</div>

---

## 📖 项目简介

> 从路边小馆到连锁餐厅，外卖点餐正从"人工接单"走向"智能服务"。

**拾味智能点餐平台** 是一套完整的 O2O 外卖管理系统，专为中小型餐饮商家打造。项目采用 **前后端分离 + 双端协同** 架构：

| 端 | 用户 | 载体 | 核心能力 |
|---|------|------|----------|
| 🛠 **管理端** | 餐厅老板/员工 | Web 后台（Vue 3） | 菜品上架、订单处理、数据看板、报表导出 |
| 📱 **用户端** | 消费者 | 微信小程序（uni-app） | 浏览点餐、微信支付、地址管理、AI 智能推荐 |

🎯 独立完成 **70+ RESTful 接口**，覆盖从菜品管理到支付回调的完整业务闭环。

---

## 🏗 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        客户端层                              │
│   ┌──────────────────┐       ┌──────────────────┐          │
│   │  Vue 3 管理端 🖥   │       │  uni-app 小程序 📱  │          │
│   │  (Nginx 部署)     │       │  (微信开发者工具)    │          │
│   └────────┬─────────┘       └────────┬─────────┘          │
└────────────┼──────────────────────────┼────────────────────┘
             │         HTTP/REST        │
             ▼                          ▼
┌─────────────────────────────────────────────────────────────┐
│                      网关 / 认证层                           │
│   ┌──────────────────────────────────────────────────┐     │
│   │   JJWT 双 Token 认证 (admin-token / user-token)   │     │
│   │   Spring MVC Interceptor + ThreadLocal 上下文     │     │
│   └──────────────────────┬───────────────────────────┘     │
└──────────────────────────┼─────────────────────────────────┘
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    业务服务层 (Spring Boot 3.5)              │
│  ┌──────────┬──────────┬───────────┬──────────────────┐   │
│  │ 员工管理  │ 菜品套餐  │  订单处理  │  数据统计+报表    │   │
│  ├──────────┼──────────┼───────────┼──────────────────┤   │
│  │ 微信登录  │ 购物车    │  微信支付  │  WebSocket 推送   │   │
│  ├──────────┼──────────┼───────────┼──────────────────┤   │
│  │ 地址管理  │ AI 点餐 🤖│  定时任务  │  文件上传 OSS     │   │
│  └──────────┴──────────┴───────────┴──────────────────┘   │
└──────────────────────────┬─────────────────────────────────┘
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      数据 / 基础设施层                        │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │ MySQL 8  │  │ Redis 6  │  │ 阿里 OSS  │  │ DeepSeek │  │
│  │ 业务数据  │  │ 缓存/会话 │  │ 图片存储  │  │ AI 大模型 │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
│  ┌──────────┐  ┌──────────────┐                            │
│  │ 微信支付  │  │  百度地图 API │                            │
│  │ API v3   │  │  地址解析    │                            │
│  └──────────┘  └──────────────┘                            │
└─────────────────────────────────────────────────────────────┘
```

---

## ✨ 核心功能

### 🛠 管理端 — 商家后台

<table>
<tr>
<td width="50%">

**员工 & 权限**
- 员工登录 / 退出（JWT 认证）
- 新增、编辑、分页查询员工
- 账号启用 / 禁用状态切换
- 修改密码

**菜品管理**
- 菜品分类 CRUD
- 菜品新增（含多口味规格）
- 菜品图片上传（阿里云 OSS）
- 菜品起售 / 停售、修改、删除

</td>
<td width="50%">

**订单 & 报表**
- 📋 订单全流程：接单 → 派送 → 完成
- ❌ 异常处理：拒单、取消、退款
- 🔍 多条件搜索 + 分页查询
- 📊 可视化数据统计（营业额 / 用户 / 订单量）
- 🏆 销量 Top10 排行榜
- 📑 Excel 运营报表导出（Apache POI）

**实时 & 自动化**
- 🔔 WebSocket 来单语音提醒
- ⏰ Spring Task 定时处理超时订单

</td>
</tr>
</table>

### 📱 用户端 — 微信小程序

<table>
<tr>
<td width="50%">

**浏览 & 点餐**
- 🔐 微信一键授权登录
- 🏠 首页菜品 / 套餐展示
- 🔍 搜索菜品
- 📝 菜品详情（含口味选择）
- 🛒 购物车增删改查
- 📍 收货地址管理（百度地图）

</td>
<td width="50%">

**下单 & 支付**
- 💰 下单 + 微信支付（API v3）
- 📦 历史订单查询
- 🔄 再来一单
- ⏱ 催单提醒
- ❌ 取消订单

**🤖 AI 智能点餐（亮点功能）**
- 💬 自然语言对话交互
- 🧠 DeepSeek 大模型 Function Calling
- 📡 SSE 流式实时响应
- 🛒 一句话完成"帮我点一份宫保鸡丁"

</td>
</tr>
</table>

---

## 🛠 技术栈详解

| 层级 | 技术选型 | 说明 |
|:---|:---|:---|
| 🏗 **核心框架** | Spring Boot 3.5 · Spring MVC · Spring AOP | 依赖注入、REST 接口、切面自动填充 |
| 🗄 **ORM** | MyBatis 3.0.4 · PageHelper | XML 映射 + 物理分页 |
| 🐬 **数据库** | MySQL 8.0 · Druid 1.2.23 | 连接池监控 |
| 🚀 **缓存** | Redis 6.x · Spring Data Redis | 菜品/套餐缓存、用户会话 |
| 🔐 **认证** | JJWT 0.12.6 | 双 Token 体系（admin / user），RSA 签名 |
| 📖 **API 文档** | Knife4j 4.6.0 · OpenAPI 3.0 | 在线调试 + 离线导出 |
| 🗂 **对象存储** | 阿里云 OSS SDK 3.10.2 | 菜品图片、Excel 报表 |
| 💳 **支付** | 微信支付 API v3 · HttpClient | 统一下单、回调通知、退款 |
| 🗺 **地图** | 百度地图 API | 地址解析、坐标转换 |
| 🤖 **AI** | Spring AI 1.0.0-M6 · DeepSeek | Function Calling · SSE Streaming |
| 📡 **实时推送** | WebSocket (Jakarta) | 商家端来单提醒 |
| 📊 **报表** | Apache POI 5.2.5 | Excel 动态模板导出 |
| 🔧 **工具** | Lombok · FastJSON 2.0 · Jackson · Apache HttpClient | 简化开发 |

---

## 🔄 核心业务流程

```
用户端                                  商家端
  │                                       │
  ├─ 微信登录 ──────────────────────────→ 员工登录
  │  (wx.login + JWT签发)                 │  (账号密码 + JWT签发)
  │                                       │
  ├─ 浏览菜品/套餐 ──Redis缓存─────────→ 菜品/套餐管理
  │  (分类展示、搜索)                     │  (CRUD + 上下架)
  │                                       │
  ├─ 加入购物车 ──────────────────────→  │
  │  (Redis 存储)                         │
  │                                       │
  ├─ 下单 ──→ 库存校验 ──→ 生成订单 ──→ WebSocket 推送给商家 📳
  │  │                                    │
  │  ├─ 微信支付 ←── 统一下单 ←──┘       ├─ 接单 / 拒单
  │  │  (API v3 + 回调通知)              │  │
  │  ├─ 支付成功 ─────────────────────→  ├─ 派送
  │  │                                    │  │
  │  ├─ 催单 ──────────────────────────→ ├─ 完成 ✅
  │  │                                    │
  │  └─ 再来一单 ←── 历史订单查询 ────→ 数据看板 📊
  │                                       │
  ├─ 🤖 AI 点餐:                        │
  │  "我想吃辣的" ──→ DeepSeek ──→ 推荐菜单 + 自动下单
  │  (SSE 流式输出)                       │
```

---

## 📁 项目结构

```
takeout-service/
│
├── 📂 dataBase/                        # 📊 数据库
│   ├── sky.sql                         #   完整建表 + 初始化数据
│   └── 数据库设计文档.md                 #   11 张表详细说明
│
├── 📂 frontend/                        # 🎨 前端
│   ├── nginx-1.20.2/                   #   管理端 Web
│   │   ├── conf/nginx.conf             #     Nginx 反向代理配置
│   │   └── html/sky/                   #     Vue 3 管理端静态资源
│   └── mp-weixin/                      #   用户端小程序
│       ├── pages/                      #     页面（首页/下单/支付/AI对话等）
│       ├── components/                 #     通用组件
│       └── static/                     #     静态资源
│
├── 📂 rearend/sky-take-out/            # ⚙️ 后端
│   ├── sky-common/                     #   公共模块
│   │   └── src/main/java/com/sky/
│   │       ├── constant/               #     系统常量
│   │       ├── context/                #     ThreadLocal 上下文
│   │       ├── enumeration/            #     枚举定义
│   │       ├── exception/              #     自定义异常（11 种）
│   │       ├── json/                   #     Jackson 序列化配置
│   │       ├── properties/             #     配置属性类
│   │       ├── result/                 #     统一响应格式
│   │       └── utils/                  #     工具类（JWT/OSS/Http/微信支付）
│   │
│   ├── sky-pojo/                       #   数据模型
│   │   └── src/main/java/com/sky/
│   │       ├── entity/                 #     数据库实体（11 张表）
│   │       ├── dto/                    #     数据传输对象（20+）
│   │       └── vo/                     #     视图对象（15+）
│   │
│   ├── sky-server/                     #   业务核心
│   │   └── src/main/java/com/sky/
│   │       ├── controller/             #     控制器（admin + user 共 18 个）
│   │       ├── service/                #     服务接口 + 实现
│   │       ├── mapper/                 #     MyBatis 映射接口
│   │       ├── config/                 #     配置类（OSS/Redis/WebSocket/Knife4j）
│   │       ├── interceptor/            #     JWT 拦截器
│   │       ├── aspect/                 #     AOP 自动填充
│   │       ├── task/                   #     定时任务
│   │       ├── tool/                   #     AI Function 工具定义
│   │       ├── websocket/              #     WebSocket 服务
│   │       └── handler/                #     全局异常处理器
│   │   └── src/main/resources/
│   │       ├── application.yml         #     主配置
│   │       ├── application-dev.yml.example  # 配置模板（已脱敏）
│   │       └── mapper/                 #     MyBatis XML 映射文件
│   │
│   └── pom.xml                         #   Maven 父 POM
│
├── .gitignore
├── LICENSE
└── README.md
```

---

## 🚀 快速开始

### 📋 环境要求

| 软件 | 版本 | 用途 |
|:---|:---|:---|
| ☕ JDK | 17+ | Java 运行环境 |
| 🔨 Maven | 3.8+ | 项目构建 |
| 🐬 MySQL | 8.0+ | 业务数据库 |
| 🚀 Redis | 6.0+ | 缓存 & Session |
| 📱 微信开发者工具 | 最新版 | 小程序预览调试 |

### ① 克隆项目

```bash
git clone https://github.com/BLDLZMZ/takeout-service.git
cd takeout-service
```

### ② 配置环境变量

```bash
# 复制配置模板
cp rearend/sky-take-out/sky-server/src/main/resources/application-dev.yml.example \
   rearend/sky-take-out/sky-server/src/main/resources/application-dev.yml
```

编辑 `application-dev.yml`，填入你的配置：

```yaml
sky:
  datasource:
    username: 你的数据库用户名
    password: 你的数据库密码
  redis:
    password: 你的Redis密码
  alioss:
    access-key-id: 你的阿里云AK
    access-key-secret: 你的阿里云SK
    bucket-name: 你的OSS桶名
  wechat:
    appid: 你的小程序AppID
    secret: 你的小程序AppSecret
  ai:
    openai:
      api-key: 你的DeepSeek_API_Key
  baidu:
    ak: 你的百度地图AK
```

### ③ 初始化数据库

```sql
CREATE DATABASE sky_take_out DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sky_take_out;
SOURCE dataBase/sky.sql;
```

### ④ 启动后端

```bash
cd rearend/sky-take-out
mvn clean install -DskipTests
cd sky-server
mvn spring-boot:run
```

### ⑤ 启动前端

```bash
# 管理端 — 启动 Nginx
cd frontend/nginx-1.20.2
start nginx
# 访问 http://localhost

# 用户端 — 微信开发者工具
# 1. 打开微信开发者工具
# 2. 导入项目 → 选择 frontend/mp-weixin 目录
# 3. 填写你自己的 AppID
```

### ⑥ 访问入口

| 入口 | 地址 | 说明 |
|:---|:---|:---|
| 📖 API 文档 | http://localhost:8080/doc.html | Knife4j 在线调试 |
| 🖥 后端服务 | http://localhost:8080 | REST API 服务 |
| 🏪 管理端 | http://localhost | Nginx → Vue 3 后台 |
| 📱 小程序 | 微信开发者工具预览 | uni-app 用户端 |

---

## 🤖 AI 点餐演示

```
用户: 你好，帮我推荐一些辣的菜

AI: 您好！为您推荐以下辣味菜品 🔥
    1. 🌶 麻辣小龙虾 — ¥68.00
       鲜香麻辣，壳薄肉多，越吃越过瘾！
    2. 🫕 水煮牛肉 — ¥42.00
       川味经典，麻辣鲜香烫
    3. 🍗 辣子鸡丁 — ¥32.00
       外酥里嫩，香辣可口
    ————————————————
    需要我帮您下单哪一个呢？😋

用户: 帮我下一份水煮牛肉吧

AI: 好的！已为您下单 🫕 水煮牛肉 ×1
    💰 金额：¥42.00
    📍 请确认收货地址后完成支付～
```

---

## ⚠️ 安全必读

- ✅ `application-dev.yml` 已配置 `.gitignore`，**永远不会提交**
- ✅ `application-dev.yml.example` 为脱敏模板，可安全提交
- ⚠️ **本仓库曾经在本地 git 历史中包含真实 API 密钥**
  - 请在**阿里云 / 微信开放平台 / DeepSeek / 百度地图**重新生成新密钥并作废旧密钥
  - 推送前已使用 `git filter-branch` 彻底清除所有敏感历史

---

## 🗺 路线图

- [x] 员工管理 + JWT 双端认证
- [x] 菜品 / 套餐 / 分类管理
- [x] 微信小程序登录
- [x] 购物车 + 微信支付
- [x] 地址管理（百度地图）
- [x] 订单全生命周期
- [x] 数据统计 + Excel 报表
- [x] WebSocket 实时推送
- [x] Spring Task 定时任务
- [x] 🤖 AI 智能点餐（DeepSeek）
- [ ] Docker 一键部署
- [ ] 单元测试覆盖
- [ ] 优惠券系统
- [ ] 多门店支持

---

## 🙏 致谢

本项目基于 **黑马程序员·苍穹外卖** 课程学习开发，后端代码独立完成，前端素材由课程提供。

---

## 📝 License

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Copyright © 2025 **BLDLZMZ** · 基于 MIT 协议开源 · 仅供学习交流

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star！**

[![Star History](https://img.shields.io/badge/Star-⭐_收藏-lightgrey?style=social)](https://github.com/BLDLZMZ/takeout-service)

</div>

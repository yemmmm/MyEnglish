# MyEnglish - 英语学习应用

一个功能完整的英语学习系统,包含Android客户端和Python Flask后端服务器。

## 项目概述

MyEnglish 是一个现代化的英语学习应用,采用前后端分离架构:

- **Android客户端**: 使用 Kotlin + Jetpack Compose + MVVM 架构
- **后端服务器**: 使用 Python Flask + SQLAlchemy + JWT 认证
- **AI集成**: 使用阿里云通义千问进行智能关键词提取

## 功能模块

### 第1页 - 单词学习 (首页)
- 抽卡式学习界面
- SM-2间隔重复算法
- 滑动手势操作(认识/不认识)
- 学习进度追踪

### 第2页 - 添加单词
- 单个单词输入
- 批量导入(CSV/TXT)
- 语音输入(Speech-to-Text)
- 自动获取音标和例句

### 第3页 - AI提取
- 使用阿里云通义千问智能提取关键词
- 难度级别选择
- 结果预览和编辑
- 批量添加到词库

### 第4页 - 个人账户
- 用户注册/登录
- 学习统计图表
- 每日目标设置
- 数据同步和备份

## 技术栈

### Android客户端
- **UI框架**: Jetpack Compose + Material3
- **架构**: MVVM + Clean Architecture
- **本地数据库**: Room
- **依赖注入**: Hilt
- **网络**: Retrofit + OkHttp
- **导航**: Navigation Compose
- **异步**: Coroutines + Flow
- **数据存储**: DataStore
- **后台任务**: WorkManager

### Flask服务器
- **框架**: Flask 3.0
- **数据库**: SQLAlchemy + SQLite
- **认证**: JWT (Flask-JWT-Extended)
- **API文档**: Flask-CORS
- **AI服务**: 阿里云通义千问 (dashscope)

## 项目结构

```
MyEnglish/
├── app/                                    # Android应用
│   ├── src/main/java/com/example/myenglish/
│   │   ├── MainActivity.kt                 # 主Activity
│   │   ├── MyEnglishApplication.kt         # Application类
│   │   ├── core/                           # 核心功能
│   │   │   ├── database/                   # Room数据库
│   │   │   ├── navigation/                 # 导航系统
│   │   │   ├── network/                    # 网络层
│   │   │   └── data/                       # 数据仓库
│   │   ├── di/                             # 依赖注入
│   │   └── feature/                        # 功能模块
│   │       ├── home/                       # 第1页: 单词学习
│   │       ├── wordadd/                    # 第2页: 添加单词
│   │       ├── aiextract/                  # 第3页: AI提取
│   │       └── profile/                    # 第4页: 个人账户
│   └── build.gradle.kts                    # 构建配置
│
└── server/                                 # Flask服务器
    ├── app/                                # 应用代码
    │   ├── __init__.py                     # App工厂
    │   ├── models/                         # 数据库模型
    │   ├── api/                            # API蓝图
    │   │   ├── auth/                       # 认证API
    │   │   ├── words/                      # 单词API
    │   │   ├── users/                      # 用户API
    │   │   └── ai/                         # AI API
    │   └── services/                       # 业务逻辑
    ├── config.py                           # 配置文件
    ├── run.py                              # 入口文件
    └── requirements.txt                    # 依赖
```

## 快速开始

### Android客户端

#### 前置要求
- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 11 或更高版本
- Android SDK 36 (target)

#### 运行步骤
1. 克隆项目到本地
2. 在 Android Studio 中打开项目
3. Gradle 会自动同步依赖
4. 连接 Android 设备或启动模拟器
5. 点击 Run 按钮

### Flask服务器

#### 前置要求
- Python 3.8 或更高版本
- pip

#### 运行步骤
1. 进入 server 目录:
   ```bash
   cd server
   ```

2. 安装依赖:
   ```bash
   pip install -r requirements.txt
   ```

3. 配置环境变量:
   ```bash
   cp .env.example .env
   # 编辑 .env 文件,填入你的配置
   ```

4. 初始化数据库:
   ```bash
   flask db init
   flask db migrate -m "Initial migration"
   flask db upgrade
   ```

5. 运行服务器:
   ```bash
   python run.py
   ```

服务器将在 `http://localhost:5000` 启动

## API端点

### 认证API (`/api/auth`)
- `POST /register` - 用户注册
- `POST /login` - 用户登录
- `GET /verify` - 验证token

### 单词API (`/api/words`)
- `GET /` - 获取单词列表
- `POST /` - 添加单词
- `GET /{id}` - 获取单词详情
- `PUT /{id}` - 更新单词
- `DELETE /{id}` - 删除单词

### 用户API (`/api/users`)
- `GET /profile` - 获取用户信息
- `GET /statistics` - 学习统计

### AI API (`/api/ai`)
- `POST /extract-keywords` - AI提取关键词

## 数据库设计

### Android Room数据库
- **words**: 单词表
- **users**: 用户表
- **learning_progress**: 学习进度表

### 服务器数据库
使用相同的表结构,通过SQLAlchemy ORM管理

## 开发状态

### ✅ 已完成
- [x] Android基础架构搭建
  - [x] Room数据库配置
  - [x] Hilt依赖注入
  - [x] Navigation导航系统
  - [x] 4个页面基础框架
- [x] Flask服务器初始化
  - [x] 数据库模型
  - [x] 认证API基础
  - [x] API蓝图结构

### 🚧 进行中
- [ ] 第1页完整功能(单词学习)
- [ ] 第2页完整功能(单词添加)
- [ ] 第3页完整功能(AI提取)
- [ ] 第4页完整功能(个人账户)
- [ ] 数据同步功能

### 📋 计划中
- [ ] 第三方登录(微信/QQ)
- [ ] 推送通知
- [ ] 语音播放(TTS)
- [ ] 学习统计图表
- [ ] 备份和恢复

## 贡献指南

欢迎贡献! 请遵循以下步骤:

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 许可证

本项目采用 MIT 许可证

## 联系方式

如有问题或建议,请提交 Issue 或 Pull Request

---

**注意**: 这是一个开发中的项目,部分功能尚未完成。当前版本为 v0.1.0 (alpha)

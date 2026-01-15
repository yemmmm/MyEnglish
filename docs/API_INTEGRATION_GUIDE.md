# API对接文档

## 概述

本文档描述了MyEnglish安卓客户端与Flask后端服务器的API对接实现。

## 后端服务器配置

### 启动后端服务器

1. **安装依赖**
```bash
cd C:\Users\yangx\LocalProject\MyEnglishBackend
pip install -r requirements.txt
```

2. **配置环境变量**（可选）
创建 `.env` 文件：
```
SECRET_KEY=your-secret-key
JWT_SECRET_KEY=your-jwt-secret-key
FLASK_ENV=development
```

3. **启动服务器**
```bash
python run.py
```
服务器将在 `http://localhost:5000` 启动

### Android模拟器访问localhost

由于Android模拟器运行在独立的网络环境中，需要使用特殊地址访问宿主机的localhost：
- **模拟器访问地址**: `http://10.0.2.2:5000/`
- **真机访问地址**: `http://YOUR_PC_IP:5000/`（需要确保在同一网络）

当前配置在 `RetrofitClient.kt` 中：
```kotlin
private const val BASE_URL = "http://10.0.2.2:5000/"  // 模拟器
// 真机使用: "http://192.168.x.x:5000/"
```

## API端点

### 1. 认证API (`/api/auth`)

#### 1.1 用户注册
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123",
  "nickname": "Test User" (optional)
}
```

**响应**:
```json
{
  "success": true,
  "data": {
    "user": {
      "id": 1,
      "username": "testuser",
      "email": "test@example.com",
      "nickname": "Test User",
      "total_words_learned": 0,
      "total_reviews": 0
    },
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

#### 1.2 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```

**响应**: 同注册响应

#### 1.3 获取当前用户信息
```http
GET /api/auth/me
Authorization: Bearer <token>
```

### 2. 单词API (`/api/words`)

#### 2.1 获取所有单词
```http
GET /api/words
```

#### 2.2 获取待复习单词
```http
GET /api/words?user_id=1&due_only=true
```

#### 2.3 创建单词
```http
POST /api/words
Content-Type: application/json

{
  "english": "serendipity",
  "chinese": "意外发现；机缘巧合",
  "phonetic": "/ˌserənˈdɪpɪti/",
  "example_sentence": "The discovery was a happy serendipity.",
  "difficulty": 5
}
```

#### 2.4 批量创建单词
```http
POST /api/words/batch
Content-Type: application/json

{
  "words": [
    {
      "english": "hello",
      "chinese": "你好",
      "phonetic": "/həˈloʊ/",
      "difficulty": 1
    },
    {
      "english": "world",
      "chinese": "世界",
      "difficulty": 1
    }
  ]
}
```

### 3. 学习进度API (`/api/progress`)

#### 3.1 获取用户待复习单词
```http
GET /api/progress/user/{user_id}/due
```

#### 3.2 提交学习评分
```http
POST /api/progress/user/{user_id}/word/{word_id}/review
Content-Type: application/json

{
  "rating": 3  // 1=Again, 2=Hard, 3=Good, 4=Easy
}
```

#### 3.3 获取用户学习统计
```http
GET /api/progress/user/{user_id}/statistics
```

**响应**:
```json
{
  "success": true,
  "data": {
    "total_words": 100,
    "total_reviews": 500,
    "total_correct": 420,
    "accuracy": 84.0,
    "state_distribution": {
      "new": 10,
      "learning": 20,
      "review": 65,
      "relearning": 5
    }
  }
}
```

## 安卓端实现

### 数据流架构

```
UI Layer (HomeScreen)
    ↓
ViewModel (HomeViewModel)
    ↓
Repository (WordRepository)
    ├→ Local Source (Room Database)
    └→ Remote Source (Retrofit API)
```

### 关键组件

#### 1. 网络层 (`core.network`)

- **DTOs**: 数据传输对象
  - `AuthResponse.kt` - 认证响应
  - `WordResponse.kt` - 单词响应
  - `ProgressResponse.kt` - 进度响应

- **API接口**: Retrofit接口定义
  - `AuthApi.kt` - 认证API
  - `WordsApi.kt` - 单词API
  - `ProgressApi.kt` - 进度API

- **RetrofitClient**: Retrofit客户端工厂
  - 配置基础URL
  - 添加拦截器（日志、认证）

#### 2. 数据层 (`core.data`)

- **TokenManager**: 使用DataStore持久化Token
- **Repository**: 数据仓库
  - `AuthRepository` - 认证数据仓库
  - `WordRepository` - 单词数据仓库（支持本地+远程）

#### 3. 依赖注入 (`di`)

- **NetworkModule**: 提供Retrofit API实例
- **AppModule**: 提供Repository实例

### 使用示例

#### 用户登录
```kotlin
// 在ViewModel中
viewModelScope.launch {
    val result = authRepository.login(
        username = "testuser",
        password = "password123"
    )
    result.onSuccess { user ->
        // 登录成功，user包含用户信息
        // Token已自动保存到DataStore
    }.onFailure { exception ->
        // 登录失败
        errorMessage = exception.message
    }
}
```

#### 加载待学习单词
```kotlin
// HomeViewModel中已实现
fun loadDueWords(userId: String) {
    // 1. 尝试从远程服务器获取
    // 2. 失败则使用本地数据库
    // 3. 自动同步到本地
}
```

#### 提交学习评分
```kotlin
// HomeViewModel中已实现
fun submitRating(userId: String, rating: Int) {
    // 1. 立即更新本地数据库
    // 2. 异步同步到远程服务器
    // 3. 远程失败不影响本地使用
}
```

## 测试步骤

### 1. 启动后端服务器

```bash
cd C:\Users\yangx\LocalProject\MyEnglishBackend
python run.py
```

预期输出：
```
 * Running on http://0.0.0.0:5000
```

### 2. 测试API（使用curl或Postman）

#### 注册用户
```bash
curl -X POST http://localhost:5000/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"testuser\",\"email\":\"test@example.com\",\"password\":\"password123\"}"
```

#### 登录
```bash
curl -X POST http://localhost:5000/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"testuser\",\"password\":\"password123\"}"
```

#### 创建单词
```bash
curl -X POST http://localhost:5000/api/words \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d "{\"english\":\"hello\",\"chinese\":\"你好\"}"
```

### 3. 运行安卓应用

1. **构建APK**
```bash
cd C:\Users\yangx\AndroidStudioProjects\MyEnglish
gradlew.bat assembleDebug
```

2. **安装到模拟器**
```bash
gradlew.bat installDebug
```

3. **查看日志**
```bash
adb logcat | grep "MyEnglish"
```

### 4. 验证功能

1. **用户登录**
   - 打开应用
   - 使用注册的账号登录
   - 检查Token是否正确保存

2. **单词学习**
   - 查看待学习单词列表
   - 翻转卡片查看答案
   - 提交评分
   - 检查后端数据库是否更新

3. **网络日志**
   - 查看Retrofit日志输出
   - 验证API请求和响应格式

## 常见问题

### 1. 无法连接到服务器

**问题**: 安卓应用无法连接到后端服务器

**解决方案**:
- 检查后端服务器是否正在运行
- 确认`BASE_URL`配置正确（模拟器使用10.0.2.2，真机使用实际IP）
- 检查防火墙是否允许5000端口
- 确保设备和电脑在同一网络（真机测试）

### 2. 认证失败

**问题**: 401 Unauthorized错误

**解决方案**:
- 检查Token是否正确保存
- 验证Token是否过期
- 查看`Authorization`头格式是否正确

### 3. 数据同步问题

**问题**: 本地数据和服务器不一致

**解决方案**:
- 检查网络连接
- 查看服务器日志
- 验证API响应格式

## 下一步工作

- [ ] 添加AI关键词提取功能
- [ ] 实现离线模式支持
- [ ] 添加数据同步冲突解决
- [ ] 实现用户个人资料管理
- [ ] 添加学习统计图表

## 文件清单

### 后端文件
```
C:\Users\yangx\LocalProject\MyEnglishBackend\
├── app/
│   ├── models/
│   │   ├── user.py
│   │   ├── word.py
│   │   └── learning_progress.py
│   ├── api/
│   │   ├── auth/
│   │   │   └── routes.py
│   │   ├── words/
│   │   │   └── routes.py
│   │   └── progress/
│   │       └── routes.py
│   └── __init__.py
├── run.py
└── requirements.txt
```

### 安卓文件
```
app/src/main/java/com/example/myenglish/
├── core/
│   ├── network/
│   │   ├── dto/
│   │   │   ├── AuthResponse.kt
│   │   │   ├── WordResponse.kt
│   │   │   ├── ProgressResponse.kt
│   │   │   └── AuthRequest.kt
│   │   ├── api/
│   │   │   ├── AuthApi.kt
│   │   │   ├── WordsApi.kt
│   │   │   └── ProgressApi.kt
│   │   └── RetrofitClient.kt
│   └── data/
│       ├── preferences/
│       │   └── TokenManager.kt
│       └── repository/
│           ├── AuthRepository.kt
│           ├── WordRepository.kt
│           └── WordRepositoryImpl.kt
├── di/
│   └── NetworkModule.kt
└── feature/home/
    ├── HomeViewModel.kt
    └── HomeScreen.kt
```

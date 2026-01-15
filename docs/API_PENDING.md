# MyEnglish 后端API接口文档

## 概述

本文档记录了 MyEnglish 项目待实现的后端接口列表。这些接口将支持 Android 应用的完整功能，包括用户认证、单词学习、进度追踪、统计分析等。

**基础URL**: `http://localhost:5000` (开发环境)

**认证方式**: JWT Bearer Token

**通用响应格式**:
```json
{
  "success": true/false,
  "data": { ... },
  "error": {
    "code": "ERROR_CODE",
    "message": "错误描述"
  }
}
```

---

## 1. 用户学习进度接口

### 1.1 获取待学习单词列表

**接口路径**: `GET /api/users/{userId}/learning-progress`

**功能说明**: 获取用户当前待学习的单词列表（到期复习的单词）

**请求参数**:
- `userId` (路径参数): 用户ID
- `due_before` (查询参数，可选): 时间戳（毫秒），默认为当前时间
- `limit` (查询参数，可选): 返回数量限制，默认20

**请求示例**:
```http
GET /api/users/abc123/learning-progress?due_before=1705305600000&limit=20
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "due_cards": [
      {
        "word_id": 1,
        "english": "serendipity",
        "chinese": "意外发现；机缘巧合",
        "phonetic": "/ˌserənˈdɪpɪti/",
        "example_sentence": "The discovery was a happy serendipity.",
        "difficulty": 5,
        "fsrs_data": {
          "due": "2025-01-15T10:00:00Z",
          "stability": 0.5,
          "difficulty": 5.0,
          "state": "new",
          "reps": 0,
          "lapses": 0
        },
        "progress_id": 123,
        "review_count": 0,
        "last_review_at": null
      }
    ],
    "total_due": 25,
    "user_id": "abc123"
  }
}
```

**错误响应**:
```json
{
  "success": false,
  "error": {
    "code": "USER_NOT_FOUND",
    "message": "用户不存在"
  }
}
```

**实现优先级**: P0（核心功能）

---

### 1.2 提交学习评分

**接口路径**: `POST /api/users/{userId}/learning-progress/{wordId}/review`

**功能说明**: 提交用户对某个单词的学习评分，系统应用FSRS算法计算下次复习时间

**请求头**:
```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**请求体**:
```json
{
  "rating": 3,
  "review_time": "2025-01-15T10:05:00Z",
  "time_taken": 5
}
```

**参数说明**:
- `rating` (必填): 评分 1-4
  - `1`: Again (忘记了)
  - `2`: Hard (困难)
  - `3`: Good (一般)
  - `4`: Easy (简单)
- `review_time` (可选): 复习时间（ISO 8601格式），默认为当前时间
- `time_taken` (可选): 回答用时（秒）

**响应示例**:
```json
{
  "success": true,
  "data": {
    "progress_id": 123,
    "updated_fsrs_data": {
      "due": "2025-01-18T10:05:00Z",
      "stability": 2.1,
      "difficulty": 4.8,
      "state": "review",
      "reps": 1,
      "lapses": 0
    },
    "next_review_at": "2025-01-18T10:05:00Z",
    "rating_name": "Good"
  }
}
```

**实现优先级**: P0（核心功能）

---

## 2. 学习会话接口

### 2.1 创建学习会话

**接口路径**: `POST /api/users/{userId}/study-sessions`

**功能说明**: 创建一个新的学习会话记录

**请求头**:
```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**请求体**:
```json
{
  "session_type": "review"
}
```

**参数说明**:
- `session_type` (必填): 会话类型
  - `review`: 复习会话
  - `learning`: 学习新单词

**响应示例**:
```json
{
  "success": true,
  "data": {
    "session_id": 456,
    "user_id": "abc123",
    "start_time": "2025-01-15T10:00:00Z",
    "session_type": "review",
    "status": "active"
  }
}
```

**实现优先级**: P1（重要功能）

---

### 2.2 结束学习会话

**接口路径**: `PUT /api/users/{userId}/study-sessions/{sessionId}`

**功能说明**: 结束学习会话并记录统计数据

**请求头**:
```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**请求体**:
```json
{
  "end_time": "2025-01-15T10:30:00Z",
  "duration_seconds": 1800,
  "words_reviewed": 25,
  "correct_count": 20,
  "incorrect_count": 5
}
```

**参数说明**:
- `end_time` (必填): 结束时间（ISO 8601格式）
- `duration_seconds` (必填): 会话时长（秒）
- `words_reviewed` (必填): 复习的单词数量
- `correct_count` (必填): 正确数量
- `incorrect_count` (必填): 错误数量

**响应示例**:
```json
{
  "success": true,
  "data": {
    "session_id": 456,
    "end_time": "2025-01-15T10:30:00Z",
    "duration_seconds": 1800,
    "words_reviewed": 25,
    "correct_count": 20,
    "incorrect_count": 5,
    "accuracy": 0.8,
    "status": "completed"
  }
}
```

**实现优先级**: P1（重要功能）

---

### 2.3 获取学习会话历史

**接口路径**: `GET /api/users/{userId}/study-sessions`

**功能说明**: 获取用户的学习会话历史记录

**请求参数**:
- `limit` (查询参数，可选): 返回数量，默认10
- `offset` (查询参数，可选): 偏移量，默认0

**请求示例**:
```http
GET /api/users/abc123/study-sessions?limit=10&offset=0
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "sessions": [
      {
        "session_id": 456,
        "start_time": "2025-01-15T10:00:00Z",
        "end_time": "2025-01-15T10:30:00Z",
        "duration_seconds": 1800,
        "words_reviewed": 25,
        "correct_count": 20,
        "incorrect_count": 5,
        "accuracy": 0.8,
        "session_type": "review"
      }
    ],
    "total_count": 50
  }
}
```

**实现优先级**: P2（统计功能）

---

## 3. 单词接口

### 3.1 批量获取单词

**接口路径**: `GET /api/words/batch`

**功能说明**: 批量获取单词详情

**请求参数**:
- `ids` (查询参数，必填): 单词ID列表，逗号分隔

**请求示例**:
```http
GET /api/words/batch?ids=1,2,3,4,5
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "english": "serendipity",
      "chinese": "意外发现；机缘巧合",
      "phonetic": "/ˌserənˈdɪpɪti/",
      "example_sentence": "The discovery was a happy serendipity.",
      "difficulty": 5,
      "created_at": "2025-01-01T00:00:00Z"
    }
  ]
}
```

**实现优先级**: P1（重要功能）

---

### 3.2 搜索单词

**接口路径**: `GET /api/words/search`

**功能说明**: 根据关键词搜索单词（支持英文或中文）

**请求参数**:
- `q` (查询参数，必填): 搜索关键词
- `limit` (查询参数，可选): 返回数量，默认10

**请求示例**:
```http
GET /api/words/search?q=ephemeral&limit=10
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "words": [
      {
        "id": 2,
        "english": "ephemeral",
        "chinese": "短暂的；瞬息的",
        "phonetic": "/ɪˈfemərəl/",
        "example_sentence": "Fashion is ephemeral, changing with every season.",
        "difficulty": 4
      }
    ],
    "total_count": 1
  }
}
```

**实现优先级**: P1（重要功能）

---

### 3.3 添加单词

**接口路径**: `POST /api/words`

**功能说明**: 添加新的单词到词库

**请求头**:
```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**请求体**:
```json
{
  "english": "ubiquitous",
  "chinese": "无处不在的",
  "phonetic": "/juːˈbɪkwɪtəs/",
  "example_sentence": "Smartphones have become ubiquitous in modern life.",
  "difficulty": 4
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "id": 31,
    "english": "ubiquitous",
    "chinese": "无处不在的",
    "message": "单词添加成功"
  }
}
```

**实现优先级**: P3（增强功能）

---

## 4. 统计接口

### 4.1 获取用户学习统计

**接口路径**: `GET /api/users/{userId}/statistics`

**功能说明**: 获取用户的学习统计数据

**请求示例**:
```http
GET /api/users/abc123/statistics
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "user_id": "abc123",
    "total_words_learned": 150,
    "total_reviews": 1250,
    "current_streak": 7,
    "longest_streak": 30,
    "due_today": 25,
    "reviewed_today": 20,
    "accuracy_rate": 0.85,
    "fsrs_retention": 0.92,
    "study_time_today": 1800,
    "study_time_total": 36000
  }
}
```

**字段说明**:
- `total_words_learned`: 累计学习的单词数
- `total_reviews`: 累计复习次数
- `current_streak`: 当前连续学习天数
- `longest_streak`: 最长连续学习天数
- `due_today`: 今日待复习单词数
- `reviewed_today`: 今日已复习单词数
- `accuracy_rate`: 正确率（0.0-1.0）
- `fsrs_retention`: FSRS记忆保持率（0.0-1.0）
- `study_time_today`: 今日学习时长（秒）
- `study_time_total`: 累计学习时长（秒）

**实现优先级**: P2（统计功能）

---

### 4.2 获取学习统计图表数据

**接口路径**: `GET /api/users/{userId}/statistics/charts`

**功能说明**: 获取用于绘制统计图表的数据

**请求参数**:
- `type` (查询参数，必填): 图表类型
  - `daily`: 每日学习量（最近30天）
  - `accuracy`: 正确率趋势
  - `streak`: 连续学习天数
- `days` (查询参数，可选): 天数，默认30

**请求示例**:
```http
GET /api/users/abc123/statistics/charts?type=daily&days=30
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "chart_type": "daily",
    "period": {
      "start": "2024-12-16T00:00:00Z",
      "end": "2025-01-15T00:00:00Z",
      "days": 30
    },
    "data_points": [
      {
        "date": "2025-01-15T00:00:00Z",
        "words_learned": 10,
        "words_reviewed": 25,
        "accuracy": 0.85,
        "study_time_seconds": 1800
      }
    ]
  }
}
```

**实现优先级**: P2（统计功能）

---

## 5. 用户接口

### 5.1 获取用户信息

**接口路径**: `GET /api/users/{userId}`

**功能说明**: 获取用户的基本信息和设置

**请求示例**:
```http
GET /api/users/abc123
Authorization: Bearer <jwt_token>
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "user_id": "abc123",
    "username": "student123",
    "email": "student@example.com",
    "created_at": "2024-01-01T00:00:00Z",
    "last_login_at": "2025-01-15T10:00:00Z",
    "settings": {
      "daily_goal": 20,
      "fsrs_retention": 0.9,
      "notification_enabled": true
    }
  }
}
```

**实现优先级**: P3（增强功能）

---

### 5.2 更新用户设置

**接口路径**: `PUT /api/users/{userId}/settings`

**功能说明**: 更新用户的学习设置

**请求头**:
```http
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

**请求体**:
```json
{
  "daily_goal": 30,
  "fsrs_retention": 0.85,
  "notification_enabled": false
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "updated_fields": ["daily_goal", "fsrs_retention", "notification_enabled"],
    "settings": {
      "daily_goal": 30,
      "fsrs_retention": 0.85,
      "notification_enabled": false
    }
  }
}
```

**实现优先级**: P3（增强功能）

---

## 6. 认证接口

### 6.1 用户注册

**接口路径**: `POST /api/auth/register`

**功能说明**: 注册新用户

**请求体**:
```json
{
  "username": "student123",
  "email": "student@example.com",
  "password": "SecurePassword123!"
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "user_id": "abc123",
    "username": "student123",
    "email": "student@example.com",
    "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "token_type": "Bearer",
    "expires_in": 3600
  }
}
```

**实现优先级**: P0（核心功能）

---

### 6.2 用户登录

**接口路径**: `POST /api/auth/login`

**功能说明**: 用户登录验证

**请求体**:
```json
{
  "email": "student@example.com",
  "password": "SecurePassword123!"
}
```

**响应示例**:
```json
{
  "success": true,
  "data": {
    "user_id": "abc123",
    "username": "student123",
    "email": "student@example.com",
    "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "token_type": "Bearer",
    "expires_in": 3600
  }
}
```

**实现优先级**: P0（核心功能）

---

## 7. 错误码说明

| 错误码 | HTTP状态码 | 描述 |
|--------|-----------|------|
| `UNAUTHORIZED` | 401 | 未授权，token无效或过期 |
| `USER_NOT_FOUND` | 404 | 用户不存在 |
| `WORD_NOT_FOUND` | 404 | 单词不存在 |
| `INVALID_RATING` | 400 | 评分参数无效（必须为1-4） |
| `INVALID_PARAMS` | 400 | 请求参数无效 |
| `DUPLICATE_USER` | 409 | 用户已存在 |
| `SERVER_ERROR` | 500 | 服务器内部错误 |

---

## 8. 实现优先级说明

### P0 - 核心功能（必须实现）
1. ✅ POST /api/auth/register - 用户注册
2. ✅ POST /api/auth/login - 用户登录
3. ✅ GET /api/users/{userId}/learning-progress - 获取待学习单词
4. ✅ POST /api/users/{userId}/learning-progress/{wordId}/review - 提交学习评分

### P1 - 重要功能（尽快实现）
5. ✅ POST /api/users/{userId}/study-sessions - 创建学习会话
6. ✅ PUT /api/users/{userId}/study-sessions/{sessionId} - 结束学习会话
7. ✅ GET /api/words/batch - 批量获取单词
8. ✅ GET /api/words/search - 搜索单词

### P2 - 统计功能（后续实现）
9. ⏳ GET /api/users/{userId}/statistics - 获取用户统计
10. ⏳ GET /api/users/{userId}/statistics/charts - 获取统计图表数据
11. ⏳ GET /api/users/{userId}/study-sessions - 获取学习会话历史

### P3 - 增强功能（可选实现）
12. ⏳ GET /api/users/{userId} - 获取用户信息
13. ⏳ PUT /api/users/{userId}/settings - 更新用户设置
14. ⏳ POST /api/words - 添加单词
15. ⏳ DELETE /api/words/{wordId} - 删除单词

**图例**:
- ✅ 已完成（前端已实现，等待后端开发）
- 🚧 开发中
- ⏳ 待开发

---

## 9. 技术栈建议

### 后端框架
- Flask 3.0（Python）- 轻量级Web框架
- 参考：`C:\Users\yangx\LocalProject` 中的FSRS Flask项目

### 数据库
- SQLAlchemy ORM
- SQLite（开发）/ PostgreSQL（生产）

### 算法库
- py-fsrs 2.4.0 - FSRS间隔重复算法
- 文档：https://github.com/open-spaced-repetition/py-fsrs

### 认证
- Flask-JWT-Extended - JWT令牌管理

### CORS
- Flask-CORS - 跨域资源共享支持

---

## 10. 数据同步策略

### 离线优先
- Android应用优先使用本地数据库
- 网络可用时自动同步到服务器

### 冲突解决
- 使用 `serverWordId` 字段追踪服务器ID
- 以服务器数据为准
- 本地未同步数据优先上传

### 同步字段
- `synced`: 标记是否已同步
- `serverWordId`: 服务器端单词ID
- `serverSessionId`: 服务器端会话ID

---

**文档创建时间**: 2025-01-15
**最后更新**: 2025-01-15
**维护者**: MyEnglish Development Team

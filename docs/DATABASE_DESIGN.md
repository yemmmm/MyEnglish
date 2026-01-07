# MyEnglish 数据结构设计文档

## 1. 概述

MyEnglish应用采用双层数据存储架构：
- **客户端（Android）**: 使用Room数据库（SQLite）进行本地数据存储和离线支持
- **服务端（Flask）**: 使用SQLAlchemy（支持SQLite/PostgreSQL/MySQL）进行集中数据管理

本文档详细描述应用的核心数据结构、表关系、字段设计及数据同步机制。

---

## 2. 数据库表设计

### 2.1 用户表（users）

存储用户账户信息和统计数据。

#### Android Room实体
**文件**: `app/src/main/java/com/example/myenglish/core/database/entity/UserEntity.kt`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| userId | String | PRIMARY KEY | 本地用户唯一标识 |
| username | String | NOT NULL | 用户名 |
| email | String | NOT NULL | 邮箱 |
| avatarUrl | String? | nullable | 头像URL |
| totalWordsLearned | Int | DEFAULT 0 | 总学习词汇数 |
| totalReviewCount | Int | DEFAULT 0 | 总复习次数 |
| currentStreak | Int | DEFAULT 0 | 连续学习天数 |
| lastActiveAt | Long | NOT NULL | 最后活跃时间（时间戳） |
| isLoggedIn | Boolean | DEFAULT false | 登录状态 |
| authToken | String? | nullable | JWT访问令牌 |
| refreshToken | String? | nullable | JWT刷新令牌 |
| tokenExpiresAt | Long? | nullable | 令牌过期时间 |

#### Flask SQLAlchemy模型
**文件**: `server/app/models/user.py`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Integer | PRIMARY KEY | 用户ID（自增） |
| username | String(80) | UNIQUE, NOT NULL | 用户名 |
| email | String(120) | UNIQUE, NOT NULL | 邮箱 |
| password_hash | String(255) | NOT NULL | 密码哈希（bcrypt） |
| avatar_url | String(255) | nullable | 头像URL |
| auth_provider | String(50) | nullable | 认证提供者（local/wechat/qq） |
| provider_id | String(100) | nullable | 第三方用户ID |
| total_words | Integer | DEFAULT 0 | 总学习词汇数 |
| total_reviews | Integer | DEFAULT 0 | 总复习次数 |
| current_streak | Integer | DEFAULT 0 | 连续学习天数 |
| last_active | DateTime | DEFAULT utcnow | 最后活跃时间 |

**关系**:
- 一个用户拥有多个词汇（一对多）
- 一个用户拥有多个学习进度记录（一对多）

---

### 2.2 词汇表（words）

存储英语词汇及其翻译、音标、例句等信息。

#### Android Room实体
**文件**: `app/src/main/java/com/example/myenglish/core/database/entity/WordEntity.kt`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Long | PRIMARY KEY AUTO | 本地词汇ID |
| english | String | NOT NULL | 英语单词 |
| chinese | String | NOT NULL | 中文翻译 |
| phonetic | String? | nullable | 音标（IPA） |
| exampleSentence | String? | nullable | 例句 |
| difficulty | Int | DEFAULT 1 | 难度等级（1-5） |
| masteryLevel | Int | DEFAULT 0 | 掌握程度（0-100） |
| reviewCount | Int | DEFAULT 0 | 复习次数 |
| lastReviewAt | Long? | nullable | 最后复习时间 |
| nextReviewAt | Long? | nullable | 下次复习时间 |
| createdAt | Long | NOT NULL | 创建时间 |
| updatedAt | Long | NOT NULL | 更新时间 |
| synced | Boolean | DEFAULT false | 是否已同步到服务器 |
| serverWordId | Long? | nullable | 服务器词汇ID |

#### Flask SQLAlchemy模型
**文件**: `server/app/models/word.py`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Integer | PRIMARY KEY | 词汇ID（自增） |
| user_id | Integer | FOREIGN KEY -> users.id | 所属用户ID |
| english | String(200) | NOT NULL | 英语单词 |
| chinese | String(200) | NOT NULL | 中文翻译 |
| phonetic | String(100) | nullable | 音标（IPA） |
| example_sentence | Text | nullable | 例句 |
| difficulty | Integer | DEFAULT 1 | 难度等级（1-5） |
| mastery_level | Integer | DEFAULT 0 | 掌握程度（0-100） |
| created_at | DateTime | DEFAULT utcnow | 创建时间 |
| updated_at | DateTime | DEFAULT utcnow, onupdate | 更新时间 |

**索引**:
- INDEX(user_id) - 快速查询用户词汇
- INDEX(english) - 支持单词搜索
- INDEX(created_at) - 按时间排序

**关系**:
- 一个词汇属于一个用户（多对一）
- 一个词汇有多个学习进度记录（一对多）

---

### 2.3 学习进度表（learning_progress）

存储用户对每个词汇的学习进度，实现SM-2间隔重复算法。

#### Android Room实体
**文件**: `app/src/main/java/com/example/myenglish/core/database/entity/LearningProgressEntity.kt`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Long | PRIMARY KEY AUTO | 进度记录ID |
| userId | String | FOREIGN KEY -> users.userId | 用户ID |
| wordId | Long | FOREIGN KEY -> words.id | 词汇ID |
| correctCount | Int | DEFAULT 0 | 正确次数 |
| incorrectCount | Int | DEFAULT 0 | 错误次数 |
| lastReviewAt | Long | NOT NULL | 最后复习时间 |
| nextReviewAt | Long | NOT NULL | 下次复习时间 |
| easinessFactor | Float | DEFAULT 2.5 | SM-2易度因子 |
| interval | Int | DEFAULT 1 | 复习间隔（天） |

**外键约束**:
```kotlin
foreignKeys = [
    ForeignKey(
        entity = WordEntity::class,
        parentColumns = ["id"],
        childColumns = ["wordId"],
        onDelete = ForeignKey.CASCADE
    )
]
```

**索引**:
- INDEX(userId)
- INDEX(wordId)
- UNIQUE INDEX(userId, wordId) - 每个用户对每个词只有一条进度记录

#### Flask SQLAlchemy模型
**文件**: `server/app/models/learning_progress.py`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Integer | PRIMARY KEY | 进度记录ID |
| user_id | Integer | FOREIGN KEY -> users.id | 用户ID |
| word_id | Integer | FOREIGN KEY -> words.id | 词汇ID |
| correct_count | Integer | DEFAULT 0 | 正确次数 |
| incorrect_count | Integer | DEFAULT 0 | 错误次数 |
| last_review | DateTime | nullable | 最后复习时间 |
| next_review | DateTime | nullable | 下次复习时间 |
| easiness_factor | Float | DEFAULT 2.5 | SM-2易度因子 |
| interval | Integer | DEFAULT 1 | 复习间隔（天） |
| created_at | DateTime | DEFAULT utcnow | 创建时间 |

**唯一约束**:
```python
__table_args__ = (
    db.UniqueConstraint('user_id', 'word_id', name='unique_user_word'),
)
```

**SM-2算法说明**:
- **easinessFactor**: 易度因子，默认2.5，范围[1.3, ∞)，越低表示越难记忆
- **interval**: 复习间隔（天），根据用户反馈动态调整
- **计算公式**:
  - 正确回答: `EF' = EF + (0.1 - (5-q)*(0.08 + (5-q)*0.02))`
  - 错误回答: 重置为初始状态

---

### 2.4 词汇分类表（word_categories）【新增】

支持词汇标签和分类管理，如"四级词汇"、"托福高频"、"日常用语"等。

#### Android Room实体
**文件**: `app/src/main/java/com/example/myenglish/core/database/entity/WordCategoryEntity.kt`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Long | PRIMARY KEY AUTO | 分类ID |
| name | String | UNIQUE, NOT NULL | 分类名称 |
| description | String? | nullable | 分类描述 |
| color | String? | nullable | 分类颜色（Hex） |
| icon | String? | nullable | 分类图标 |
| createdAt | Long | NOT NULL | 创建时间 |
| synced | Boolean | DEFAULT false | 是否已同步 |
| serverCategoryId | Long? | nullable | 服务器分类ID |

#### Flask SQLAlchemy模型
**文件**: `server/app/models/word_category.py`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Integer | PRIMARY KEY | 分类ID |
| user_id | Integer | FOREIGN KEY -> users.id | 创建用户ID（NULL表示系统分类） |
| name | String(100) | UNIQUE, NOT NULL | 分类名称 |
| description | String(255) | nullable | 分类描述 |
| color | String(7) | nullable | 分类颜色（#RRGGBB） |
| icon | String(50) | nullable | 分类图标名称 |
| is_system | Boolean | DEFAULT false | 是否为系统分类 |
| created_at | DateTime | DEFAULT utcnow | 创建时间 |

---

### 2.5 词汇-分类关联表（word_category_relations）【新增】

多对多关系表，一个词汇可以属于多个分类。

#### Android Room实体
**文件**: `app/src/main/java/com/example/myenglish/core/database/entity/WordCategoryRelationEntity.kt`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Long | PRIMARY KEY AUTO | 关联ID |
| wordId | Long | FOREIGN KEY -> words.id | 词汇ID |
| categoryId | Long | FOREIGN KEY -> word_categories.id | 分类ID |
| createdAt | Long | NOT NULL | 创建时间 |

**复合唯一索引**: UNIQUE(wordId, categoryId)

#### Flask SQLAlchemy模型
**文件**: `server/app/models/word_category_relation.py`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Integer | PRIMARY KEY | 关联ID |
| word_id | Integer | FOREIGN KEY -> words.id | 词汇ID |
| category_id | Integer | FOREIGN KEY -> word_categories.id | 分类ID |
| created_at | DateTime | DEFAULT utcnow | 创建时间 |

**唯一约束**: UNIQUE(word_id, category_id)

---

### 2.6 学习会话表（study_sessions）【新增】

记录每次学习会话的统计数据，用于学习分析和成就系统。

#### Android Room实体
**文件**: `app/src/main/java/com/example/myenglish/core/database/entity/StudySessionEntity.kt`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Long | PRIMARY KEY AUTO | 会话ID |
| userId | String | FOREIGN KEY -> users.userId | 用户ID |
| startTime | Long | NOT NULL | 开始时间 |
| endTime | Long? | nullable | 结束时间 |
| durationSeconds | Int | DEFAULT 0 | 持续时长（秒） |
| wordsReviewed | Int | DEFAULT 0 | 复习词汇数 |
| correctCount | Int | DEFAULT 0 | 正确数 |
| incorrectCount | Int | DEFAULT 0 | 错误数 |
| sessionType | String | NOT NULL | 会话类型（learn/review/test） |
| synced | Boolean | DEFAULT false | 是否已同步 |
| serverSessionId | Long? | nullable | 服务器会话ID |

#### Flask SQLAlchemy模型
**文件**: `server/app/models/study_session.py`

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | Integer | PRIMARY KEY | 会话ID |
| user_id | Integer | FOREIGN KEY -> users.id | 用户ID |
| start_time | DateTime | NOT NULL | 开始时间 |
| end_time | DateTime | nullable | 结束时间 |
| duration_seconds | Integer | DEFAULT 0 | 持续时长（秒） |
| words_reviewed | Integer | DEFAULT 0 | 复习词汇数 |
| correct_count | Integer | DEFAULT 0 | 正确数 |
| incorrect_count | Integer | DEFAULT 0 | 错误数 |
| session_type | String(20) | NOT NULL | 会话类型（learn/review/test） |
| created_at | DateTime | DEFAULT utcnow | 创建时间 |

**索引**:
- INDEX(user_id, start_time) - 查询用户历史会话

---

## 3. 实体关系图（ERD）

```
┌─────────────┐
│   users     │
├─────────────┤
│ id (PK)     │◄──────┐
│ username    │       │
│ email       │       │
│ password... │       │
│ ...         │       │
└─────────────┘       │
      │              │
      │ 1           │ │
      │              │
      │ N            │ │ 1
      ▼              │
┌─────────────┐       │    ┌──────────────────────┐
│   words     │       │    │ word_categories       │
├─────────────┤       │    ├──────────────────────┤
│ id (PK)     │       │    │ id (PK)               │
│ user_id (FK)│       │    │ user_id (FK, nullable)│
│ english     │       │    │ name                  │
│ chinese     │       │    │ description           │
│ phonetic    │       │    │ color                 │
│ difficulty  │       │    │ icon                  │
│ ...         │       │    │ is_system             │
└─────────────┘       │    └──────────────────────┘
      │              │
      │ 1            │
      │              │
      │ N            │ N
      ▼              ▼
┌─────────────────────┐       ┌──────────────────────┐
│ learning_progress   │       │ word_category_relat.. │
├─────────────────────┘       ├──────────────────────┤
│ id (PK)             │       │ id (PK)              │
│ user_id (FK)        │       │ word_id (FK)         │───┐
│ word_id (FK)        │       │ category_id (FK)     │   │
│ correct_count       │       └──────────────────────┘   │
│ incorrect_count     │                                   │
│ easiness_factor     │                                   │
│ interval            │                                   │
│ next_review         │                                   │
└─────────────────────┘                                   │
                                                           │
┌─────────────────────┐                                   │
│ study_sessions      │                                   │
├─────────────────────┤                                   │
│ id (PK)             │                                   │
│ user_id (FK)        │                                   │
│ start_time          │                                   │
│ duration_seconds    │                                   │
│ words_reviewed      │                                   │
│ session_type        │                                   │
└─────────────────────┘                                   │
                                                           │
      ┌───────────────────────────────────────────────────┘
      │
      │ word_id
      ▼
  words.id
```

---

## 4. 数据同步机制

### 4.1 同步策略

**增量同步**:
- 客户端标记本地创建/修改的数据（`synced = false`）
- 定期将未同步数据推送到服务器
- 服务器返回新创建记录的ID，客户端更新`serverWordId`等字段

**冲突解决**:
- 以服务器数据为准（Server-wins）
- 客户端本地修改被服务器数据覆盖
- 记录冲突日志供用户查看

### 4.2 同步字段映射

| Android字段 | Flask字段 | 说明 |
|------------|-----------|------|
| id | - | 本地ID（不上传） |
| serverWordId | id | 服务器ID（用于关联） |
| createdAt | created_at | 创建时间 |
| updatedAt | updated_at | 更新时间 |

### 4.3 同步API端点

```
POST   /api/sync/upload        - 上传本地未同步数据
POST   /api/sync/download       - 下载服务器最新数据
POST   /api/sync/full           - 全量同步（首次登录）
```

---

## 5. 数据库索引设计

### 5.1 Android Room索引

**words表**:
```kotlin
indices = [
    Index(value = ["english"]),
    Index(value = ["createdAt"]),
    Index(value = ["synced"]),
    Index(value = ["nextReviewAt"])
]
```

**learning_progress表**:
```kotlin
indices = [
    Index(value = ["userId"]),
    Index(value = ["wordId"]),
    Index(value = ["userId", "wordId"], unique = true),
    Index(value = ["nextReviewAt"])
]
```

### 5.2 Flask SQLAlchemy索引

**words表**:
```python
__table_args__ = (
    db.Index('idx_words_user_id', 'user_id'),
    db.Index('idx_words_english', 'english'),
    db.Index('idx_words_created_at', 'created_at'),
)
```

**learning_progress表**:
```python
__table_args__ = (
    db.UniqueConstraint('user_id', 'word_id', name='unique_user_word'),
    db.Index('idx_progress_user_id', 'user_id'),
    db.Index('idx_progress_next_review', 'next_review'),
)
```

---

## 6. 数据完整性约束

### 6.1 外键约束

- `learning_progress.word_id` -> `words.id` (CASCADE DELETE)
- `learning_progress.user_id` -> `users.id` (CASCADE DELETE)
- `words.user_id` -> `users.id` (CASCADE DELETE)
- `word_category_relations.word_id` -> `words.id` (CASCADE DELETE)
- `word_category_relations.category_id` -> `word_categories.id` (CASCADE DELETE)

### 6.2 唯一性约束

- `users.username` - 用户名唯一
- `users.email` - 邮箱唯一
- `learning_progress.user_id + word_id` - 每个用户每个词只有一条进度
- `word_categories.name` - 分类名称唯一
- `word_category_relations.word_id + category_id` - 防止重复关联

### 6.3 检查约束

- `words.difficulty` BETWEEN 1 AND 5
- `words.mastery_level` BETWEEN 0 AND 100
- `learning_progress.easiness_factor` >= 1.3
- `study_sessions.duration_seconds` >= 0

---

## 7. 数据迁移策略

### 7.1 版本控制

**Android**: Room数据库使用版本号
- 当前版本: 1
- 迁移策略: `fallbackToDestructiveMigration()`（开发阶段）

**Flask**: Flask-Migration
- 迁移脚本: `migrations/versions/`
- 命令:
  ```bash
  flask db migrate -m "description"
  flask db upgrade
  ```

### 7.2 数据备份

- 服务器定期备份数据库（推荐每日）
- 客户端导出功能（JSON/CSV格式）
- 支持云端备份集成（如Google Drive、iCloud）

---

## 8. 性能优化建议

### 8.1 查询优化

- 使用预编译语句（Room自动处理）
- 批量操作使用事务
- 分页加载词汇列表（LIMIT + OFFSET）
- 使用Flow进行响应式查询（Android）

### 8.2 缓存策略

- 客户端缓存当前学习词汇（内存）
- 服务端使用Redis缓存热点数据
- 静态资源CDN加速（头像、音频等）

### 8.3 数据库优化

- 定期VACUUM（SQLite）
- 归 archiving旧学习记录（超过1年）
- 统计信息更新（ANALYZE）

---

## 9. 安全考虑

### 9.1 敏感数据保护

- 密码使用bcrypt哈希（Flask）
- 令牌存储在加密的SharedPreferences（Android）
- HTTPS通信（生产环境）

### 9.2 SQL注入防护

- 使用ORM参数化查询（Room/SQLAlchemy自动处理）
- 输入验证和清理
- 最小权限原则

### 9.3 数据访问控制

- JWT令牌验证（Flask）
- 用户只能访问自己的数据（WHERE user_id = ?）
- API速率限制

---

## 10. 未来扩展

### 10.1 可能的新表

- **achievements** - 成就系统
- **social_friends** - 社交功能
- **vocab_lists** - 词汇书/词表
- **pronunciation_records** - 发音练习记录

### 10.2 性能扩展

- 读写分离（主从复制）
- 分库分表（按用户ID哈希）
- 时序数据存储（InfluxDB）

---

## 附录A: 数据库初始化SQL

### Android (Room自动生成)

```sql
CREATE TABLE words (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    english TEXT NOT NULL,
    chinese TEXT NOT NULL,
    phonetic TEXT,
    exampleSentence TEXT,
    difficulty INTEGER NOT NULL DEFAULT 1,
    masteryLevel INTEGER NOT NULL DEFAULT 0,
    reviewCount INTEGER NOT NULL DEFAULT 0,
    lastReviewAt INTEGER,
    nextReviewAt INTEGER,
    createdAt INTEGER NOT NULL,
    updatedAt INTEGER NOT NULL,
    synced INTEGER NOT NULL DEFAULT 0,
    serverWordId INTEGER
);

CREATE INDEX index_words_english ON words (english);
CREATE INDEX index_words_createdAt ON words (createdAt);
CREATE INDEX index_words_synced ON words (synced);
CREATE INDEX index_words_nextReviewAt ON words (nextReviewAt);
```

### Flask (SQLAlchemy自动生成)

```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(80) UNIQUE NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(255),
    auth_provider VARCHAR(50),
    provider_id VARCHAR(100),
    total_words INTEGER DEFAULT 0,
    total_reviews INTEGER DEFAULT 0,
    current_streak INTEGER DEFAULT 0,
    last_active TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE words (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    english VARCHAR(200) NOT NULL,
    chinese VARCHAR(200) NOT NULL,
    phonetic VARCHAR(100),
    example_sentence TEXT,
    difficulty INTEGER DEFAULT 1,
    mastery_level INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_words_user_id ON words(user_id);
CREATE INDEX idx_words_english ON words(english);
```

---

**文档版本**: 1.0
**最后更新**: 2025-01-07
**维护者**: MyEnglish开发团队

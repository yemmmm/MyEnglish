# 数据结构实现总结

本文档总结了MyEnglish项目的数据结构设计实现工作。

## 实现概览

本次实现完善了项目的数据结构设计，包括：
1. 完整的数据结构设计文档
2. 新增3个数据表及其关联关系
3. Android端Room实体类和DAO接口
4. Flask后端SQLAlchemy模型类
5. 数据库版本升级

---

## 新增数据表

### 1. 词汇分类表（word_categories）

**功能**: 支持词汇标签和分类管理（如"四级词汇"、"托福高频"等）

**Android实体类**: `WordCategoryEntity.kt`
**Flask模型类**: `word_category.py`

**主要字段**:
- `id`: 主键
- `name`: 分类名称（唯一）
- `description`: 分类描述
- `color`: 分类颜色（Hex格式）
- `icon`: 分类图标
- `is_system`: 是否为系统分类（Flask）
- `synced/serverCategoryId`: 同步相关字段（Android）

**关系**:
- 一个分类可以包含多个词汇（通过关联表）

---

### 2. 词汇-分类关联表（word_category_relations）

**功能**: 实现词汇和分类的多对多关系

**Android实体类**: `WordCategoryRelationEntity.kt`
**Flask模型类**: `word_category_relation.py`

**主要字段**:
- `id`: 主键
- `wordId/word_id`: 词汇ID（外键）
- `categoryId/category_id`: 分类ID（外键）
- `createdAt/created_at`: 创建时间

**约束**:
- 复合唯一索引：(wordId, categoryId) 防止重复关联
- 级联删除：删除词汇或分类时自动删除关联

**关系**:
- 多对多关系：一个词汇可以属于多个分类，一个分类可以包含多个词汇

---

### 3. 学习会话表（study_sessions）

**功能**: 记录每次学习会话的统计数据，用于学习分析和成就系统

**Android实体类**: `StudySessionEntity.kt`
**Flask模型类**: `study_session.py`

**主要字段**:
- `id`: 主键
- `userId/user_id`: 用户ID（外键）
- `startTime/start_time`: 会话开始时间
- `endTime/end_time`: 会话结束时间（null表示进行中）
- `durationSeconds/duration_seconds`: 持续时长（秒）
- `wordsReviewed/words_reviewed`: 复习词汇数
- `correctCount/correct_count`: 正确数
- `incorrectCount/incorrect_count`: 错误数
- `sessionType/session_type`: 会话类型（learn/review/test）
- `synced/serverSessionId`: 同步相关字段（Android）

**特殊属性**（Flask）:
- `accuracy`: 计算准确率百分比
- `is_active`: 检查会话是否进行中

**索引**:
- (userId, startTime) 复合索引，用于查询用户历史会话

---

## 代码文件清单

### Android端（Kotlin + Room）

#### 实体类（Entity）
```
app/src/main/java/com/example/myenglish/core/database/entity/
├── WordCategoryEntity.kt           [新增] 词汇分类实体
├── WordCategoryRelationEntity.kt   [新增] 词汇-分类关联实体
├── StudySessionEntity.kt           [新增] 学习会话实体
├── WordEntity.kt                   [已存在]
├── UserEntity.kt                   [已存在]
└── LearningProgressEntity.kt       [已存在]
```

#### 数据访问对象（DAO）
```
app/src/main/java/com/example/myenglish/core/database/dao/
├── WordCategoryDao.kt              [新增] 分类操作接口
├── WordCategoryRelationDao.kt      [新增] 分类关系操作接口
├── StudySessionDao.kt              [新增] 会话操作接口
├── WordDao.kt                      [已存在]
├── UserDao.kt                      [已存在]
└── LearningProgressDao.kt          [已存在]
```

#### 数据库配置
```
app/src/main/java/com/example/myenglish/core/database/
└── MyEnglishDatabase.kt            [已更新]
    - 版本号: 1 -> 2
    - 新增实体: WordCategoryEntity, WordCategoryRelationEntity, StudySessionEntity
    - 新增DAO: wordCategoryDao(), wordCategoryRelationDao(), studySessionDao()
```

### Flask后端（Python + SQLAlchemy）

#### 模型类（Model）
```
server/app/models/
├── word_category.py                [新增] 词汇分类模型
├── word_category_relation.py       [新增] 词汇-分类关联模型
├── study_session.py                [新增] 学习会话模型
├── word.py                         [已存在]
├── user.py                         [已存在]
├── learning_progress.py            [已存在]
└── __init__.py                     [已更新] 导出新模型
```

---

## 数据库关系图

```
users (用户表)
  │
  ├── 1:N ──> words (词汇表)
  │              │
  │              └── 1:N ──> word_category_relations (词汇-分类关联表)
  │                                    │
  │                                    └── N:1 ──> word_categories (分类表)
  │
  ├── 1:N ──> learning_progress (学习进度表)
  │
  └── 1:N ──> study_sessions (学习会话表)
```

---

## DAO接口功能概览

### WordCategoryDao

**核心功能**:
- 获取所有分类（按创建时间降序）
- 根据ID/名称搜索分类
- 获取未同步的分类
- 插入/更新/删除分类
- 标记为已同步

**特点**:
- 使用Flow进行响应式查询
- 支持模糊搜索（LIKE查询）
- 唯一性约束：分类名称

### WordCategoryRelationDao

**核心功能**:
- 获取词汇的所有分类
- 获取分类下的所有词汇
- 检查词汇是否属于某个分类
- 批量替换词汇的分类
- 删除关联（按词汇/按分类）

**特点**:
- 事务支持：`@Transaction`注解
- 复合唯一索引防止重复关联
- 级联删除

### StudySessionDao

**核心功能**:
- 获取用户所有会话（分页）
- 获取进行中的会话
- 按类型/日期范围查询会话
- 统计用户学习数据（总会话数、总词汇数、准确率等）
- 计算连续学习天数（streak）
- 结束会话（更新结束时间和时长）

**特点**:
- 复杂查询：聚合统计（SUM、COUNT）
- 衍生数据类：`UserStatistics`
- 时间范围查询支持

---

## Flask模型特性

### WordCategory

**特性**:
- 支持系统分类（`is_system`标志）
- 用户可创建自定义分类（`user_id`外键）
- `to_dict()`方法包含词汇数量统计

### WordCategoryRelation

**特性**:
- 复合唯一约束：`(word_id, category_id)`
- 级联删除：删除词汇或分类时自动删除关联
- 双向索引优化查询性能

### StudySession

**特性**:
- 计算属性：`accuracy`（准确率）、`is_active`（是否进行中）
- 复合索引：`(user_id, start_time)`
- 支持三种会话类型：learn（学习）、review（复习）、test（测试）

---

## 数据同步设计

### 同步字段

**Android端特有字段**:
- `synced`: Boolean - 是否已同步到服务器
- `serverXxxId`: Long? - 服务器记录ID（如serverCategoryId）

**同步流程**:
1. 客户端创建新记录时设置`synced = false`
2. 定期调用`/api/sync/upload`上传未同步数据
3. 服务器返回新记录的ID，客户端更新`serverXxxId`
4. 客户端设置`synced = true`

### 冲突解决策略

- **Server-wins**: 以服务器数据为准
- **Last-write-wins**: 最后更新的数据覆盖旧数据
- **Conflict logging**: 记录冲突日志供用户查看

---

## 索引优化设计

### Android Room索引

**word_categories**:
- `name` - 唯一索引，支持按名称查询
- `synced` - 支持同步查询

**word_category_relations**:
- `wordId` - 支持查询词汇的所有分类
- `categoryId` - 支持查询分类下的所有词汇
- `(wordId, categoryId)` - 复合唯一索引

**study_sessions**:
- `userId` - 支持查询用户所有会话
- `(userId, startTime)` - 复合索引，支持时间范围查询
- `synced` - 支持同步查询

### Flask SQLAlchemy索引

**word_categories**:
- `name` - 唯一索引

**word_category_relations**:
- `word_id` - 外键索引
- `category_id` - 外键索引
- `UNIQUE(word_id, category_id)` - 唯一约束

**study_sessions**:
- `user_id` - 外键索引
- `start_time` - 时间索引
- `(user_id, start_time)` - 复合索引

---

## 数据完整性保证

### 外键约束

所有外键都设置了适当的级联操作：
- `ON DELETE CASCADE`: 删除主表记录时自动删除从表记录
- 防止孤儿记录：确保关联数据的一致性

### 唯一性约束

- `word_categories.name` - 分类名称唯一
- `word_category_relations(word_id, category_id)` - 防止重复关联
- `learning_progress(user_id, word_id)` - 每个用户每个词只有一条进度

### 检查约束

建议添加的检查约束（后续实现）:
```sql
-- words表
ALTER TABLE words ADD CONSTRAINT chk_difficulty CHECK (difficulty BETWEEN 1 AND 5);
ALTER TABLE words ADD CONSTRAINT chk_mastery CHECK (mastery_level BETWEEN 0 AND 100);

-- study_sessions表
ALTER TABLE study_sessions ADD CONSTRAINT chk_duration CHECK (duration_seconds >= 0);
ALTER TABLE study_sessions ADD CONSTRAINT chk_session_type CHECK (session_type IN ('learn', 'review', 'test'));
```

---

## 数据迁移指南

### Android Room迁移

由于使用了`fallbackToDestructiveMigration()`，升级数据库版本时会清空数据。生产环境需要实现Migration类：

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // 创建word_categories表
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS word_categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL UNIQUE,
                description TEXT,
                color TEXT,
                icon TEXT,
                createdAt INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0,
                serverCategoryId INTEGER
            )
        """)

        // 创建word_category_relations表
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS word_category_relations (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                wordId INTEGER NOT NULL,
                categoryId INTEGER NOT NULL,
                createdAt INTEGER NOT NULL,
                FOREIGN KEY(wordId) REFERENCES words(id) ON DELETE CASCADE,
                FOREIGN KEY(categoryId) REFERENCES word_categories(id) ON DELETE CASCADE,
                UNIQUE(wordId, categoryId)
            )
        """)

        // 创建study_sessions表
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS study_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId TEXT NOT NULL,
                startTime INTEGER NOT NULL,
                endTime INTEGER,
                durationSeconds INTEGER NOT NULL DEFAULT 0,
                wordsReviewed INTEGER NOT NULL DEFAULT 0,
                correctCount INTEGER NOT NULL DEFAULT 0,
                incorrectCount INTEGER NOT NULL DEFAULT 0,
                sessionType TEXT NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0,
                serverSessionId INTEGER,
                FOREIGN KEY(userId) REFERENCES users(userId) ON DELETE CASCADE
            )
        """)
    }
}
```

### Flask Migration

使用Flask-Migrate创建迁移脚本：

```bash
# 1. 生成迁移脚本
cd server
flask db migrate -m "Add word categories and study sessions"

# 2. 检查生成的迁移脚本
# 编辑 migrations/versions/xxxxx_add_word_categories.py

# 3. 应用迁移
flask db upgrade

# 4. 回滚（如需要）
flask db downgrade
```

---

## 使用示例

### 创建并关联分类

```kotlin
// Android端
val categoryDao = db.wordCategoryDao()
val relationDao = db.wordCategoryRelationDao()

// 创建分类
val category = WordCategoryEntity(
    name = "四级高频",
    description = "大学英语四级高频词汇",
    color = "#FF5733",
    icon = "ic_book"
)
val categoryId = categoryDao.insert(category)

// 关联词汇到分类
val relation = WordCategoryRelationEntity(
    wordId = 123,
    categoryId = categoryId
)
relationDao.insert(relation)
```

```python
# Flask端
from app.models import db, WordCategory, WordCategoryRelation

# 创建分类
category = WordCategory(
    name="四级高频",
    description="大学英语四级高频词汇",
    color="#FF5733",
    icon="ic_book",
    is_system=False
)
db.session.add(category)
db.session.commit()

# 关联词汇到分类
relation = WordCategoryRelation(
    word_id=123,
    category_id=category.id
)
db.session.add(relation)
db.session.commit()
```

### 记录学习会话

```kotlin
// Android端
val sessionDao = db.studySessionDao()

// 开始会话
val session = StudySessionEntity(
    userId = "user123",
    startTime = System.currentTimeMillis(),
    sessionType = "review"
)
val sessionId = sessionDao.insert(session)

// 结束会话
val endTime = System.currentTimeMillis()
val duration = ((endTime - session.startTime) / 1000).toInt()
sessionDao.endSession(sessionId, endTime, duration)
```

```python
# Flask端
from app.models import db, StudySession
from datetime import datetime

# 开始会话
session = StudySession(
    user_id=1,
    start_time=datetime.utcnow(),
    session_type="review"
)
db.session.add(session)
db.session.commit()

# 结束会话
session.end_time = datetime.utcnow()
session.duration_seconds = int((session.end_time - session.start_time).total_seconds())
session.words_reviewed = 20
session.correct_count = 15
session.incorrect_count = 5
db.session.commit()
```

### 统计查询

```kotlin
// Android端
val stats = sessionDao.getUserStatistics("user123")
println("总会话数: ${stats.totalSessions}")
println("总复习词汇: ${stats.totalWordsReviewed}")
println("准确率: ${stats.totalCorrect * 100 / (stats.totalCorrect + stats.totalIncorrect)}%")
```

```python
# Flask端
from sqlalchemy import func
from app.models import db, StudySession

stats = db.session.query(
    func.count(StudySession.id).label('total_sessions'),
    func.sum(StudySession.words_reviewed).label('total_words'),
    func.sum(StudySession.correct_count).label('total_correct'),
    func.sum(StudySession.incorrect_count).label('total_incorrect')
).filter_by(user_id=1).first()

print(f"总会话数: {stats.total_sessions}")
print(f"总复习词汇: {stats.total_words or 0}")
```

---

## 性能优化建议

### 查询优化

1. **使用索引**: 所有外键和常用查询字段都已添加索引
2. **分页加载**: 使用LIMIT + OFFSET分页查询
3. **批量操作**: 使用insertAll()进行批量插入
4. **事务处理**: 使用@Transaction注解保证原子性

### 缓存策略

1. **客户端缓存**: 缓存当前学习会话和常用分类
2. **服务端缓存**: 使用Redis缓存热点数据（如系统分类）
3. **响应式查询**: 使用Flow实现自动更新UI

---

## 后续改进方向

### 1. 成就系统
基于学习会话统计数据实现成就系统：
- 连续学习7天
- 单日学习100个单词
- 准确率达到90%

### 2. 数据分析
提供学习分析报告：
- 学习时长趋势图
- 词汇掌握度分布
- 薄弱词汇分析

### 3. 社交功能
支持词汇分享和对比：
- 用户词汇量排行
- 学习成就展示
- 词汇书推荐

### 4. 智能推荐
基于学习数据推荐：
- 遗忘曲线预测
- 个性化学习计划
- 薄弱词汇强化

---

## 总结

本次数据结构实现工作：

✅ **创建完整的设计文档** (`docs/DATABASE_DESIGN.md`)
- 6个数据表的详细设计
- ER关系图
- 索引和约束设计
- 同步机制说明

✅ **实现3个新表及其关联**
- word_categories（词汇分类）
- word_category_relations（词汇-分类关联）
- study_sessions（学习会话）

✅ **Android端实现**
- 3个Entity类
- 3个DAO接口（包含完整CRUD和高级查询）
- 数据库版本升级（1->2）

✅ **Flask后端实现**
- 3个Model类（包含to_dict()方法和关系定义）
- 模型导出更新

✅ **代码质量**
- 遵循项目代码风格
- 完整的注释和文档
- 响应式设计（Flow）
- 事务支持

所有数据结构已实现并可以投入使用。下一步需要实现对应的API接口和UI界面。

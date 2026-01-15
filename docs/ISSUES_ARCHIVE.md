# 问题归档

记录项目开发过程中遇到的问题和解决方案。

---

## 2025-01-15

### 问题1: kotlinx.serialization 依赖缺失

**错误信息:**
```
e: Unresolved reference 'serialization' in FSRSHelper.kt
```

**原因:**
- `FSRSHelper.kt` 使用了 `kotlinx.serialization` 库
- 项目的 `build.gradle.kts` 中未添加相应依赖

**解决方案:**
- 修改 `FSRSHelper.kt`，使用 Android 内置的 `org.json.JSONObject` 替代 `kotlinx.serialization`
- 避免引入额外的依赖，保持项目轻量

**影响范围:**
- `core/algorithm/fsrs/FSRSHelper.kt`

**状态:** ✅ 已解决

---

### 问题2: Flow 类型错误 - 无法直接调用 find 方法

**错误信息:**
```
e: Unresolved reference 'find'
e: Argument type mismatch: actual type is 'R?', but 'K?' was expected
e: Unresolved reference 'MockWordData'
```

**原因:**
- `getProgressByUserId()` 返回 `Flow<List<LearningProgressEntity>>`
- 代码试图直接在 Flow 上调用 `.find()` 方法，但 Flow 不支持直接调用
- 缺少 `MockWordData` 的导入

**解决方案:**
- 使用 `combine` 合并两个 Flow（wordDao.getAllWords() 和 learningProgressDao.getProgressByUserId()）
- 使用 `associateBy { it.wordId }` 创建映射表，提高查找效率
- 添加缺失的导入：`import com.example.myenglish.core.data.mock.MockWordData`

**影响范围:**
- `core/data/repository/WordRepositoryImpl.kt`

**状态:** ✅ 已解决

---

### 问题3: MutableStateFlow.update 方法未导入

**错误信息:**
```
e: Unresolved reference 'update'
e: Unresolved reference 'copy'
e: Unresolved reference 'it'
```

**原因:**
- `HomeViewModel.kt` 使用了 `MutableStateFlow.update {}` 扩展方法
- 缺少 `import kotlinx.coroutines.flow.update` 导入语句

**解决方案:**
- 添加导入：`import kotlinx.coroutines.flow.update`
- `update` 是 Kotlin coroutines 提供的扩展方法，用于函数式更新 StateFlow 的值

**影响范围:**
- `feature/home/HomeViewModel.kt`

**状态:** ✅ 已解决

---

## 后续问题

请按以下格式添加新问题：

```markdown
### 问题X: [问题标题]

**错误信息:**
```
[错误信息]
```

**原因:**
[问题原因分析]

**解决方案:**
[解决方案说明]

**影响范围:**
[影响的文件/模块]

**状态:** [✅ 已解决 / 🚧 进行中 / ⏳ 待解决]
```

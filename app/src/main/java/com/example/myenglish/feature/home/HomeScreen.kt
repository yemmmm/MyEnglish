package com.example.myenglish.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myenglish.core.data.model.WordWithProgress

/**
 * Home Screen - 单词学习首页
 * 翻卡片式学习界面，集成FSRS间隔重复算法
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    userId: String = "default_user" // TODO: 从用户管理获取
) {
    val uiState by viewModel.uiState.collectAsState()

    // 初始化时加载单词
    LaunchedEffect(Unit) {
        if (uiState.cardQueue.isEmpty() && !uiState.isLoading) {
            viewModel.loadDueWords(userId)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顶部标题
        Text(
            text = "单词学习",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        when {
            // 加载中
            uiState.isLoading -> {
                LoadingView()
            }

            // 会话完成
            uiState.sessionCompleted -> {
                SessionCompletedView(
                    totalCards = uiState.totalCards,
                    onStartNew = { viewModel.startNewSession(userId) }
                )
            }

            // 错误状态
            uiState.errorMessage != null -> {
                ErrorView(
                    message = uiState.errorMessage,
                    onRetry = { viewModel.loadDueWords(userId) }
                )
            }

            // 学习卡片
            uiState.currentCard != null -> {
                FlashcardLearningView(
                    card = uiState.currentCard!!,
                    isFlipped = uiState.isFlipped,
                    currentIndex = uiState.currentIndex,
                    totalCards = uiState.totalCards,
                    onCardClick = { viewModel.flipCard() },
                    onRating = { rating -> viewModel.submitRating(userId, rating) }
                )
            }

            // 无单词
            else -> {
                EmptyStateView(
                    onRefresh = { viewModel.loadDueWords(userId) }
                )
            }
        }
    }
}

/**
 * 加载中视图
 */
@Composable
private fun LoadingView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "加载单词中...",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

/**
 * 会话完成视图
 */
@Composable
private fun SessionCompletedView(
    totalCards: Int,
    onStartNew: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Face,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "学习完成！",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "本次学习了 $totalCards 个单词",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onStartNew,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("开始新的学习")
            }
        }
    }
}

/**
 * 错误视图
 */
@Composable
private fun ErrorView(
    message: String?,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "出错了",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message ?: "未知错误",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onRetry) {
                Text("重试")
            }
        }
    }
}

/**
 * 空状态视图
 */
@Composable
private fun EmptyStateView(
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Face,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "全部完成！",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "暂时没有需要复习的单词",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedButton(onClick = onRefresh) {
                Text("刷新")
            }
        }
    }
}

/**
 * 翻卡片学习视图 - 主界面
 */
@Composable
private fun FlashcardLearningView(
    card: WordWithProgress,
    isFlipped: Boolean,
    currentIndex: Int,
    totalCards: Int,
    onCardClick: () -> Unit,
    onRating: (Int) -> Unit
) {
    val rotation = remember { androidx.compose.animation.core.Animatable(0f) }

    // 翻转动画
    LaunchedEffect(isFlipped) {
        rotation.animateTo(
            targetValue = if (isFlipped) 180f else 0f,
            animationSpec = spring(
                dampingRatio = 0.8f,
                stiffness = 300f
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 进度指示器
        Text(
            text = "${currentIndex + 1} / $totalCards",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 翻转卡片容器
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    rotationY = rotation.value
                    // 当旋转超过90度时，需要镜像来避免背面显示为镜像
                    cameraDistance = 12f * density
                }
                .clickable(onClick = onCardClick)
        ) {
            // 正面
            if (rotation.value <= 90f) {
                CardFront(
                    word = card.word.english,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 0f }
                )
            } else {
                // 反面 - 需要旋转180度并镜像
                CardBack(
                    chinese = card.word.chinese,
                    phonetic = card.word.phonetic,
                    example = card.word.exampleSentence,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = 180f
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 评分按钮（仅在翻转后显示）
        if (isFlipped) {
            RatingButtonGroup(
                onRating = onRating
            )
        } else {
            Text(
                text = "点击卡片查看答案",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 卡片正面 - 英文单词
 */
@Composable
private fun CardFront(
    word: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = word,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/**
 * 卡片反面 - 中文、音标、例句
 */
@Composable
private fun CardBack(
    chinese: String,
    phonetic: String?,
    example: String?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 音标
            phonetic?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleMedium,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 中文翻译
            Text(
                text = chinese,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            // 例句
            example?.let {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

/**
 * 评分按钮组 - 4个选项
 */
@Composable
private fun RatingButtonGroup(
    onRating: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 忘记了 (1) - 红色
            RatingButton(
                text = "忘记了",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            ) {
                onRating(1)
            }

            // 困难 (2) - 橙色
            RatingButton(
                text = "困难",
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            ) {
                onRating(2)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 一般 (3) - 绿色
            RatingButton(
                text = "一般",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            ) {
                onRating(3)
            }

            // 简单 (4) - 蓝色
            RatingButton(
                text = "简单",
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            ) {
                onRating(4)
            }
        }
    }
}

/**
 * 评分按钮 - 单个按钮
 */
@Composable
private fun RatingButton(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

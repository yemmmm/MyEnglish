package com.example.myenglish.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myenglish.core.data.model.WordWithProgress
import com.example.myenglish.core.data.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 首页ViewModel - 管理单词学习状态
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {

    // UI状态
    private val _uiState = MutableStateFlow<FlashcardUiState>(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    /**
     * 加载待学习单词
     * 优先从远程服务器获取，失败则使用本地数据
     */
    fun loadDueWords(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                // 尝试从远程服务器加载待学习单词
                val remoteResult = wordRepository.fetchDueWordsFromRemote(userId)

                if (remoteResult.isSuccess) {
                    val words = remoteResult.getOrNull() ?: emptyList()
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            cardQueue = words,
                            currentCard = words.firstOrNull(),
                            totalCards = words.size,
                            currentIndex = 0
                        )
                    }
                } else {
                    // 远程获取失败，使用本地数据
                    loadDueWordsFromLocal(userId)
                }
            } catch (e: Exception) {
                // 发生异常，使用本地数据
                loadDueWordsFromLocal(userId)
            }
        }
    }

    /**
     * 从本地数据库加载待学习单词
     */
    private fun loadDueWordsFromLocal(userId: String) {
        viewModelScope.launch {
            try {
                // 初始化Mock数据（首次运行）
                wordRepository.initializeMockData(userId)

                // 加载待学习单词
                wordRepository.getDueWords(userId, System.currentTimeMillis())
                    .collect { words ->
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                cardQueue = words,
                                currentCard = words.firstOrNull(),
                                totalCards = words.size,
                                currentIndex = 0
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            }
        }
    }

    /**
     * 翻转卡片
     */
    fun flipCard() {
        _uiState.update { it.copy(isFlipped = !it.isFlipped) }
    }

    /**
     * 提交评分
     * 同时更新本地和远程服务器
     */
    fun submitRating(userId: String, rating: Int) {
        viewModelScope.launch {
            val currentCard = _uiState.value.currentCard ?: return@launch

            try {
                // 更新本地学习进度
                wordRepository.updateProgressWithRating(
                    userId = userId,
                    wordId = currentCard.word.id,
                    rating = rating
                )

                // 异步提交到远程服务器（不阻塞UI）
                viewModelScope.launch {
                    try {
                        wordRepository.submitRatingToRemote(
                            userId = userId,
                            wordId = currentCard.word.id,
                            rating = rating
                        )
                    } catch (e: Exception) {
                        // 远程同步失败不影响本地继续使用
                        // 可以记录日志或稍后重试
                    }
                }

                // 移动到下一张卡片
                val nextIndex = _uiState.value.currentIndex + 1
                val cardQueue = _uiState.value.cardQueue

                if (nextIndex < cardQueue.size) {
                    _uiState.update {
                        it.copy(
                            currentIndex = nextIndex,
                            currentCard = cardQueue[nextIndex],
                            isFlipped = false
                        )
                    }
                } else {
                    // 所有卡片学习完成
                    _uiState.update {
                        it.copy(
                            sessionCompleted = true,
                            currentCard = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message)
                }
            }
        }
    }

    /**
     * 开始新会话
     */
    fun startNewSession(userId: String) {
        _uiState.update { FlashcardUiState() }
        loadDueWords(userId)
    }
}

/**
 * UI状态数据类
 */
data class FlashcardUiState(
    val isLoading: Boolean = false,
    val cardQueue: List<WordWithProgress> = emptyList(),
    val currentCard: WordWithProgress? = null,
    val isFlipped: Boolean = false,
    val currentIndex: Int = 0,
    val totalCards: Int = 0,
    val sessionCompleted: Boolean = false,
    val errorMessage: String? = null
)

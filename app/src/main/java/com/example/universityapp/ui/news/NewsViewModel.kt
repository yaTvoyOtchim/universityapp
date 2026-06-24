package com.example.universityapp.ui.news

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.R
import com.example.universityapp.data.repository.NewsRepository
import com.example.universityapp.data.session.SessionManager
import com.example.universityapp.model.News
import com.example.universityapp.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsUiState(
    val newsItems: List<News> = emptyList(),
    val canManageNews: Boolean = false
)

data class NewsValidationResult(
    @StringRes val titleErrorRes: Int? = null,
    @StringRes val contentErrorRes: Int? = null
) {
    val isValid: Boolean
        get() = titleErrorRes == null && contentErrorRes == null
}

sealed interface NewsUiEffect {
    data class ShowMessage(@StringRes val messageRes: Int) : NewsUiEffect
}

class NewsViewModel(
    private val repository: NewsRepository = NewsRepository(),
    private val currentUserProvider: () -> User? = { SessionManager.currentUser.value }
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewsUiState())
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<NewsUiEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<NewsUiEffect> = _effects.asSharedFlow()

    init {
        refreshNews()
    }

    fun refreshNews() {
        viewModelScope.launch {
            val newsItems = repository.getNews()
            _uiState.update {
                it.copy(
                    newsItems = newsItems,
                    canManageNews = currentUserProvider()?.canManageNews() == true
                )
            }
        }
    }

    fun validateNews(title: String, content: String): NewsValidationResult {
        return NewsValidationResult(
            titleErrorRes = if (title.isBlank()) R.string.error_news_title_required else null,
            contentErrorRes = if (content.isBlank()) R.string.error_news_content_required else null
        )
    }

    fun addNews(news: News) {
        viewModelScope.launch {
            if (!canManageNews()) {
                _effects.emit(NewsUiEffect.ShowMessage(R.string.error_news_manage_denied))
                return@launch
            }

            if (!validateNews(news.title, news.content).isValid) {
                _effects.emit(NewsUiEffect.ShowMessage(R.string.validation_fix_fields))
                return@launch
            }

            repository.addNews(news)
            refreshState()
        }
    }

    fun updateNews(news: News) {
        viewModelScope.launch {
            if (!canManageNews()) {
                _effects.emit(NewsUiEffect.ShowMessage(R.string.error_news_manage_denied))
                return@launch
            }

            if (!validateNews(news.title, news.content).isValid) {
                _effects.emit(NewsUiEffect.ShowMessage(R.string.validation_fix_fields))
                return@launch
            }

            repository.updateNews(news)
            refreshState()
        }
    }

    fun deleteNews(newsId: Int) {
        viewModelScope.launch {
            if (!canManageNews()) {
                _effects.emit(NewsUiEffect.ShowMessage(R.string.error_news_manage_denied))
                return@launch
            }

            repository.deleteNews(newsId)
            refreshState()
        }
    }

    private fun refreshState() {
        viewModelScope.launch {
            val newsItems = repository.getNews()
            _uiState.update { currentState ->
                currentState.copy(newsItems = newsItems)
            }
        }
    }

    private fun canManageNews(): Boolean = currentUserProvider()?.canManageNews() == true
}

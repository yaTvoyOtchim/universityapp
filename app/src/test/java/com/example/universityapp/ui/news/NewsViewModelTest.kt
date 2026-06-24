package com.example.universityapp.ui.news

import com.example.universityapp.R
import com.example.universityapp.data.repository.AuthRepository
import com.example.universityapp.data.repository.NewsRepository
import com.example.universityapp.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `refresh exposes news items and editor permissions`() = runTest {
        val editor = AuthRepository().getUserById(7)
            ?: error("Expected editor test user to exist")
        val viewModel = NewsViewModel(
            repository = NewsRepository(),
            currentUserProvider = { editor }
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canManageNews)
        assertEquals(NewsRepository().getNews().size, viewModel.uiState.value.newsItems.size)
    }

    @Test
    fun `student without permission cannot add news`() = runTest {
        val student = AuthRepository().getUserById(1)
            ?: error("Expected student test user to exist")
        val viewModel = NewsViewModel(
            repository = NewsRepository(),
            currentUserProvider = { student }
        )
        advanceUntilIdle()
        val initialCount = viewModel.uiState.value.newsItems.size
        val effectDeferred = async { viewModel.effects.first() }
        runCurrent()

        viewModel.addNews(
            com.example.universityapp.model.News(
                id = 999,
                title = "Новая новость",
                content = "Текст новости",
                date = "2026-12-01"
            )
        )
        advanceUntilIdle()

        val effect = effectDeferred.await()
        assertTrue(effect is NewsUiEffect.ShowMessage)
        assertEquals(R.string.error_news_manage_denied, (effect as NewsUiEffect.ShowMessage).messageRes)
        assertEquals(initialCount, viewModel.uiState.value.newsItems.size)
    }
}

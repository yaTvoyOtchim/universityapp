package com.example.universityapp.data.repository

import com.example.universityapp.data.source.DataSourceProvider
import com.example.universityapp.data.source.NewsDataSource
import com.example.universityapp.model.News

class NewsRepository(
    private val newsDataSource: NewsDataSource = DataSourceProvider.newsDataSource
) {

    suspend fun getNews(): List<News> = newsDataSource.getNews()

    suspend fun addNews(news: News) {
        newsDataSource.addNews(news)
    }

    suspend fun deleteNews(id: Int) {
        newsDataSource.deleteNews(id)
    }

    suspend fun updateNews(updated: News) {
        newsDataSource.updateNews(updated)
    }
}

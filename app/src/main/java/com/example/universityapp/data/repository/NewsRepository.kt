package com.example.universityapp.data.repository

import com.example.universityapp.model.News

class NewsRepository {

    fun getNews(): List<News> = UniversityStore.news.toList()

    fun addNews(news: News) {
        UniversityStore.news.add(0, news)
    }

    fun deleteNews(id: Int) {
        UniversityStore.news.removeAll { it.id == id }
    }

    fun updateNews(updated: News) {
        val index = UniversityStore.news.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            UniversityStore.news[index] = updated
        }
    }
}

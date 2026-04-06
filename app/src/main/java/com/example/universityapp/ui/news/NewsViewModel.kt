package com.example.universityapp.ui.news

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.universityapp.data.repository.NewsRepository
import com.example.universityapp.model.News
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {
    private val repository = NewsRepository()

    private val _newsItems = MutableLiveData<List<News>>()
    val newsItems: LiveData<List<News>> = _newsItems

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadNews() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val items = repository.getNews()
                _newsItems.value = items
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }
}
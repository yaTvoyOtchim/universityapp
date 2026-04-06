package com.example.universityapp.ui.news

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.universityapp.R
import com.example.universityapp.data.repository.NewsRepository
import com.example.universityapp.databinding.FragmentNewsBinding
import com.example.universityapp.model.News
import com.example.universityapp.model.UserSession
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate

class NewsFragment : Fragment() {

    private var _binding: FragmentNewsBinding? = null
    private val binding get() = _binding!!

    private val repository = NewsRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recyclerViewNews.layoutManager = LinearLayoutManager(requireContext())

        val canManageNews = UserSession.currentUser?.role == "news_editor"
        lateinit var adapter: NewsAdapter
        adapter = NewsAdapter(
            list = repository.getNews().toMutableList(),
            canManage = canManageNews,
            onDelete = { news ->
                repository.deleteNews(news.id)
                adapter.removeNews(news)
            },
            onEdit = { news ->
                showNewsDialog(existingNews = news) { updatedNews ->
                    repository.updateNews(updatedNews)
                    adapter.updateNews(updatedNews)
                }
            }
        )
        binding.recyclerViewNews.adapter = adapter

        binding.fabAddNews.visibility = if (canManageNews) View.VISIBLE else View.GONE
        binding.fabAddNews.setOnClickListener {
            showNewsDialog(existingNews = null) { newNews ->
                repository.addNews(newNews)
                adapter.addNews(newNews)
            }
        }
    }

    private fun showNewsDialog(existingNews: News?, onSave: (News) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_news_entry, null)
        val titleInput = dialogView.findViewById<EditText>(R.id.etTitle)
        val contentInput = dialogView.findViewById<EditText>(R.id.etContent)

        titleInput.setText(existingNews?.title.orEmpty())
        contentInput.setText(existingNews?.content.orEmpty())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                if (existingNews == null) {
                    R.string.dialog_add_news_title
                } else {
                    R.string.dialog_edit_news_title
                }
            )
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_positive_add) { _, _ ->
                val news = News(
                    id = existingNews?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                    title = titleInput.text.toString().trim(),
                    content = contentInput.text.toString().trim(),
                    date = LocalDate.now().toString()
                )
                onSave(news)
            }
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

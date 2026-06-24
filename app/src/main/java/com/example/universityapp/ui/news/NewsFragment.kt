package com.example.universityapp.ui.news

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.universityapp.R
import com.example.universityapp.databinding.FragmentNewsBinding
import com.example.universityapp.model.News
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import kotlinx.coroutines.launch

class NewsFragment : Fragment() {

    private var _binding: FragmentNewsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: NewsViewModel by viewModels()
    private lateinit var newsAdapter: NewsAdapter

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

        newsAdapter = NewsAdapter(
            list = mutableListOf(),
            canManage = viewModel.uiState.value.canManageNews,
            onDelete = { news -> showDeleteNewsConfirmation(news) },
            onEdit = { news ->
                showNewsDialog(existingNews = news) { updatedNews ->
                    viewModel.updateNews(updatedNews)
                }
            }
        )
        binding.recyclerViewNews.adapter = newsAdapter

        binding.fabAddNews.setOnClickListener {
            showNewsDialog(existingNews = null) { newNews ->
                viewModel.addNews(newNews)
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        newsAdapter.updateCanManage(state.canManageNews)
                        newsAdapter.setData(state.newsItems)
                        binding.fabAddNews.visibility = if (state.canManageNews) View.VISIBLE else View.GONE
                        binding.tvNewsEmpty.visibility = if (state.newsItems.isEmpty()) View.VISIBLE else View.GONE
                        binding.recyclerViewNews.visibility = if (state.newsItems.isEmpty()) View.GONE else View.VISIBLE
                    }
                }

                launch {
                    viewModel.effects.collect { effect ->
                        when (effect) {
                            is NewsUiEffect.ShowMessage -> {
                                Toast.makeText(requireContext(), effect.messageRes, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showNewsDialog(existingNews: News?, onSave: (News) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_news_entry, null)
        val titleLayout = dialogView.findViewById<TextInputLayout>(R.id.tilNewsTitle)
        val contentLayout = dialogView.findViewById<TextInputLayout>(R.id.tilNewsContent)
        val titleInput = dialogView.findViewById<EditText>(R.id.etTitle)
        val contentInput = dialogView.findViewById<EditText>(R.id.etContent)

        titleInput.setText(existingNews?.title.orEmpty())
        contentInput.setText(existingNews?.content.orEmpty())

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(
                if (existingNews == null) {
                    R.string.dialog_add_news_title
                } else {
                    R.string.dialog_edit_news_title
                }
            )
            .setView(dialogView)
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.dialog_positive_add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                val validation = viewModel.validateNews(title, content)
                applyNewsValidation(validation, titleLayout, contentLayout)

                if (!validation.isValid) return@setOnClickListener

                onSave(
                    News(
                        id = existingNews?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                        title = title,
                        content = content,
                        date = LocalDate.now().toString()
                    )
                )
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDeleteNewsConfirmation(news: News) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_news_confirm_title)
            .setMessage(R.string.delete_news_confirm_message)
            .setNegativeButton(R.string.dialog_negative_cancel, null)
            .setPositiveButton(R.string.dialog_delete_confirm) { _, _ ->
                viewModel.deleteNews(news.id)
            }
            .show()
    }

    private fun applyNewsValidation(
        validation: NewsValidationResult,
        titleLayout: TextInputLayout,
        contentLayout: TextInputLayout
    ) {
        titleLayout.error = validation.titleErrorRes?.let(::getString)
        contentLayout.error = validation.contentErrorRes?.let(::getString)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

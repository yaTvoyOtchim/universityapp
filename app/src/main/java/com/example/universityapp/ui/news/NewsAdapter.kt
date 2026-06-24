package com.example.universityapp.ui.news

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.universityapp.R
import com.example.universityapp.model.News

class NewsAdapter(
    private val list: MutableList<News>,
    private var canManage: Boolean = false,
    private val onDelete: ((News) -> Unit)? = null,
    private val onEdit: ((News) -> Unit)? = null
) : RecyclerView.Adapter<NewsAdapter.VH>() {

    inner class VH(item: View) : RecyclerView.ViewHolder(item) {
        val tvTitle: TextView = item.findViewById(R.id.tvTitle)
        val tvDate: TextView = item.findViewById(R.id.tvDate)
        val tvContent: TextView = item.findViewById(R.id.tvContent)
        val btnDelete: ImageButton = item.findViewById(R.id.btnDelete)
        val btnEdit: ImageButton = item.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_news, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        val context = holder.itemView.context

        holder.tvTitle.text = item.title
        holder.tvDate.text = item.date.takeIf { it.isNotBlank() }
            ?.let { "${context.getString(R.string.news_updated_label)} · $it" }
            ?: context.getString(R.string.news_updated_label)
        holder.tvContent.text = item.content

        val controlsVisibility = if (canManage) View.VISIBLE else View.GONE
        holder.btnDelete.visibility = controlsVisibility
        holder.btnEdit.visibility = controlsVisibility
        holder.btnDelete.setOnClickListener { onDelete?.invoke(item) }
        holder.btnEdit.setOnClickListener { onEdit?.invoke(item) }
    }

    override fun getItemCount(): Int = list.size

    fun addNews(news: News) {
        list.add(0, news)
        notifyItemInserted(0)
    }

    fun removeNews(news: News) {
        val index = list.indexOfFirst { it.id == news.id }
        if (index >= 0) {
            list.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun updateNews(news: News) {
        val index = list.indexOfFirst { it.id == news.id }
        if (index >= 0) {
            list[index] = news
            notifyItemChanged(index)
        }
    }

    fun setData(newList: List<News>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun updateCanManage(canManage: Boolean) {
        if (this.canManage == canManage) return
        this.canManage = canManage
        notifyDataSetChanged()
    }
}

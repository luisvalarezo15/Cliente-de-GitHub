package ec.edu.puce.githubclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ec.edu.puce.githubclient.R
import ec.edu.puce.githubclient.model.Repository

class RepositoryAdapter(
    private val onItemClick: (Repository) -> Unit,
    private val onEdit: (Repository) -> Unit,
    private val onDelete: (Repository) -> Unit
) : ListAdapter<Repository, RepositoryAdapter.RepoViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Repository>() {
            override fun areItemsTheSame(a: Repository, b: Repository) = a.id == b.id
            override fun areContentsTheSame(a: Repository, b: Repository) = a == b
        }
    }

    class RepoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgAvatar: ImageView = view.findViewById(R.id.imgAvatar)
        val txtName: TextView = view.findViewById(R.id.txtName)
        val txtDescription: TextView = view.findViewById(R.id.txtDescription)
        val txtLanguage: TextView = view.findViewById(R.id.txtLanguage)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RepoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_repositorio, parent, false)
        return RepoViewHolder(view)
    }

    override fun onBindViewHolder(holder: RepoViewHolder, position: Int) {
        val repo = getItem(position)
        holder.txtName.text = repo.name
        holder.txtDescription.text = repo.description ?: "Sin descripción"
        holder.txtLanguage.text = repo.language ?: "No especificado"
        holder.itemView.setOnClickListener { onItemClick(repo) }
        holder.btnEdit.setOnClickListener { onEdit(repo) }
        holder.btnDelete.setOnClickListener { onDelete(repo) }
    }
}
package ec.edu.puce.githubclient.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import ec.edu.puce.githubclient.R
import ec.edu.puce.githubclient.adapter.RepositoryAdapter
import ec.edu.puce.githubclient.data.RepositoryRepository
import ec.edu.puce.githubclient.model.Repository
import kotlinx.coroutines.launch

class RepositoryListFragment : Fragment() {

    private lateinit var recycler: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var fab: FloatingActionButton

    private val adapter by lazy {
        RepositoryAdapter(
            onItemClick = { openDetail(it) },
            onEdit = { openEdit(it) },
            onDelete = { confirmDelete(it) }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_lista, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recycler = view.findViewById(R.id.recyclerRepos)
        progress = view.findViewById(R.id.progressBar)
        fab = view.findViewById(R.id.fabAdd)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        fab.setOnClickListener { openCreate() }

        loadRepos()
    }

    override fun onResume() {
        super.onResume()
        loadRepos()
    }

    private fun loadRepos() {
        progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val repos = RepositoryRepository.getRepos()
                adapter.submitList(repos)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error al cargar: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                progress.visibility = View.GONE
            }
        }
    }

    private fun openCreate() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, NewProjectFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    private fun openEdit(repo: Repository) {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragmentContainer,
                NewProjectFragment.newInstance(repo.name, repo.description)
            )
            .addToBackStack(null)
            .commit()
    }

    private fun openDetail(repo: Repository) {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragmentContainer,
                RepositoryDetailFragment.newInstance(
                    name = repo.name,
                    fullName = repo.fullName,
                    description = repo.description,
                    url = repo.htmlUrl,
                    owner = repo.owner.login
                )
            )
            .addToBackStack(null)
            .commit()
    }

    private fun confirmDelete(repo: Repository) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar repositorio")
            .setMessage("¿Seguro que deseas eliminar '${repo.name}'?")
            .setPositiveButton("Eliminar") { _, _ -> deleteRepo(repo) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteRepo(repo: Repository) {
        progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val resp = RepositoryRepository.deleteRepo(repo.owner.login, repo.name)
                if (resp.isSuccessful) {
                    Toast.makeText(requireContext(), "Eliminado", Toast.LENGTH_SHORT).show()
                    loadRepos()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "No se pudo eliminar (${resp.code()}). Revisa el scope delete_repo del token.",
                        Toast.LENGTH_LONG
                    ).show()
                    progress.visibility = View.GONE
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                progress.visibility = View.GONE
            }
        }
    }
}
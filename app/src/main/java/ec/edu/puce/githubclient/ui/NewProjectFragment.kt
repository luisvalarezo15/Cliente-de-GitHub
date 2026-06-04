package ec.edu.puce.githubclient.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import ec.edu.puce.githubclient.R
import ec.edu.puce.githubclient.data.GITHUB_USER
import ec.edu.puce.githubclient.data.RepositoryRepository
import kotlinx.coroutines.launch

class NewProjectFragment : Fragment() {

    private var repoName: String? = null
    private var repoDescription: String? = null

    companion object {
        private const val ARG_NAME = "arg_name"
        private const val ARG_DESC = "arg_desc"

        fun newInstance(name: String? = null, description: String? = null) =
            NewProjectFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_NAME, name)
                    putString(ARG_DESC, description)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repoName = arguments?.getString(ARG_NAME)
        repoDescription = arguments?.getString(ARG_DESC)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_formulario, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val txtTitulo = view.findViewById<TextView>(R.id.txtTitulo)
        val edtName = view.findViewById<EditText>(R.id.edtName)
        val edtDesc = view.findViewById<EditText>(R.id.edtDescription)
        val btnGuardar = view.findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = view.findViewById<Button>(R.id.btnCancelar)
        val progress = view.findViewById<ProgressBar>(R.id.progressForm)

        val isEditing = repoName != null
        txtTitulo.text = if (isEditing) "Editar repositorio" else "Nuevo repositorio"

        edtName.setText(repoName.orEmpty())
        edtName.isEnabled = !isEditing
        edtDesc.setText(repoDescription.orEmpty())

        btnCancelar.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnGuardar.setOnClickListener {
            val name = edtName.text.toString().trim()
            val desc = edtDesc.text.toString().trim()

            if (name.isBlank()) {
                Toast.makeText(requireContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progress.visibility = View.VISIBLE
            btnGuardar.isEnabled = false
            btnCancelar.isEnabled = false

            lifecycleScope.launch {
                try {
                    if (isEditing) {
                        RepositoryRepository.updateRepo(GITHUB_USER, name, desc)
                    } else {
                        RepositoryRepository.createRepo(name, desc)
                    }
                    Toast.makeText(requireContext(), "Guardado en GitHub", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    progress.visibility = View.GONE
                    btnGuardar.isEnabled = true
                    btnCancelar.isEnabled = true
                }
            }
        }
    }
}
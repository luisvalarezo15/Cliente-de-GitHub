package ec.edu.puce.githubclient.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import ec.edu.puce.githubclient.R

class RepositoryDetailFragment : Fragment() {

    private var repoName: String? = null
    private var repoFullName: String? = null
    private var repoDescription: String? = null
    private var repoUrl: String? = null
    private var ownerLogin: String? = null

    companion object {
        private const val ARG_NAME = "arg_name"
        private const val ARG_FULL = "arg_full"
        private const val ARG_DESC = "arg_desc"
        private const val ARG_URL = "arg_url"
        private const val ARG_OWNER = "arg_owner"

        fun newInstance(
            name: String,
            fullName: String,
            description: String?,
            url: String,
            owner: String
        ) = RepositoryDetailFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_NAME, name)
                putString(ARG_FULL, fullName)
                putString(ARG_DESC, description)
                putString(ARG_URL, url)
                putString(ARG_OWNER, owner)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            repoName = it.getString(ARG_NAME)
            repoFullName = it.getString(ARG_FULL)
            repoDescription = it.getString(ARG_DESC)
            repoUrl = it.getString(ARG_URL)
            ownerLogin = it.getString(ARG_OWNER)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.txtNameDetail).text = repoName
        view.findViewById<TextView>(R.id.txtOwnerDetail).text = "Propietario: ${ownerLogin.orEmpty()}"
        view.findViewById<TextView>(R.id.txtDescriptionDetail).text = repoDescription ?: "Sin descripción"
        view.findViewById<TextView>(R.id.txtUrlDetail).text = repoUrl

        view.findViewById<Button>(R.id.btnVolver).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
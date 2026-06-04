package ec.edu.puce.githubclient.model

import com.google.gson.annotations.SerializedName

data class Repository(
    val id: Long,
    val name: String,
    @SerializedName("full_name") val fullName: String,
    val description: String?,
    @SerializedName("html_url") val htmlUrl: String,
    val private: Boolean,
    val language: String?,
    val owner: Owner
)

data class Owner(
    val login: String,
    @SerializedName("avatar_url") val avatarUrl: String
)

data class CreateRepoRequest(
    val name: String,
    val description: String?,
    val private: Boolean = false,
    val auto_init: Boolean = true
)

data class UpdateRepoRequest(
    val description: String?
)
package ec.edu.puce.githubclient.data

import ec.edu.puce.githubclient.model.CreateRepoRequest
import ec.edu.puce.githubclient.model.Repository
import ec.edu.puce.githubclient.model.UpdateRepoRequest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

private const val GITHUB_TOKEN = "ghp_PEGA_TU_TOKEN_AQUI"
const val GITHUB_USER = "TU_USUARIO_AQUI"
private const val BASE_URL = "https://api.github.com/"

private interface GitHubApiService {

    @GET("user/repos")
    suspend fun getMyRepos(
        @Query("per_page") perPage: Int = 50,
        @Query("sort") sort: String = "updated"
    ): List<Repository>

    @POST("user/repos")
    suspend fun createRepo(@Body body: CreateRepoRequest): Repository

    @PATCH("repos/{owner}/{repo}")
    suspend fun updateRepo(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Body body: UpdateRepoRequest
    ): Repository

    @DELETE("repos/{owner}/{repo}")
    suspend fun deleteRepo(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Response<Unit>
}

object RepositoryRepository {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $GITHUB_TOKEN")
                .addHeader("Accept", "application/vnd.github+json")
                .addHeader("X-GitHub-Api-Version", "2022-11-28")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(logging)
        .build()

    private val api: GitHubApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GitHubApiService::class.java)

    suspend fun getRepos(): List<Repository> = api.getMyRepos()

    suspend fun createRepo(name: String, description: String?): Repository =
        api.createRepo(CreateRepoRequest(name = name, description = description))

    suspend fun updateRepo(owner: String, name: String, description: String?): Repository =
        api.updateRepo(owner, name, UpdateRepoRequest(description))

    suspend fun deleteRepo(owner: String, name: String): Response<Unit> =
        api.deleteRepo(owner, name)
}
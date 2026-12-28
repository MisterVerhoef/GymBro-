package com.example.update

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "AppUpdateRepository"

data class GitHubAssetDto(
    @Json(name = "name") val name: String = "",
    @Json(name = "browser_download_url") val browserDownloadUrl: String = "",
    @Json(name = "size") val size: Long = 0L
)

data class GitHubReleaseDto(
    @Json(name = "tag_name") val tagName: String = "",
    @Json(name = "name") val name: String? = null,
    @Json(name = "body") val body: String? = null,
    @Json(name = "html_url") val htmlUrl: String = "",
    @Json(name = "published_at") val publishedAt: String? = null,
    @Json(name = "prerelease") val prerelease: Boolean = false,
    @Json(name = "draft") val draft: Boolean = false,
    @Json(name = "assets") val assets: List<GitHubAssetDto> = emptyList()
)

interface GitHubReleasesApi {
    @Headers(
        "Accept: application/vnd.github+json",
        "X-GitHub-Api-Version: 2022-11-28",
        "User-Agent: GymBro-Android"
    )
    @GET("repos/{owner}/{repo}/releases/latest")
    suspend fun getLatestRelease(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): GitHubReleaseDto
}

data class ReleaseInfo(
    val tagName: String,
    val cleanVersion: String,
    val title: String,
    val releaseNotes: String,
    val publishedDate: String,
    val releaseUrl: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long,
    val sha256AssetUrl: String? = null
) {
    /** Primary URL opened via Intent.ACTION_VIEW (direct APK link if present, else release page). */
    val primaryDownloadUrl: String
        get() = apkDownloadUrl?.takeIf { it.isNotBlank() } ?: releaseUrl
}

sealed interface UpdateStatus {
    data object NotConfigured : UpdateStatus
    data object Idle : UpdateStatus
    data object Checking : UpdateStatus
    data class UpToDate(val latestTag: String?) : UpdateStatus
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateStatus
    data class Error(val message: String) : UpdateStatus
}

data class UpdateUiState(
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val repoSlug: String = "",
    val lastCheckedAt: Long = 0L,
    val dismissedBannerTag: String = "",
    val status: UpdateStatus = UpdateStatus.NotConfigured
) {
    val availableRelease: ReleaseInfo?
        get() = (status as? UpdateStatus.UpdateAvailable)?.release

    val shouldShowBanner: Boolean
        get() {
            val release = availableRelease ?: return false
            return release.tagName != dismissedBannerTag
        }
}

class UpdatePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadRepoSlug(): String = prefs.getString(KEY_REPO_SLUG, "").orEmpty()

    fun saveRepoSlug(slug: String) {
        prefs.edit().putString(KEY_REPO_SLUG, slug).apply()
    }

    fun loadLastCheckedAt(): Long = prefs.getLong(KEY_LAST_CHECKED_AT, 0L)

    fun saveLastCheckedAt(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_CHECKED_AT, timestamp).apply()
    }

    fun loadDismissedBannerTag(): String = prefs.getString(KEY_DISMISSED_TAG, "").orEmpty()

    fun saveDismissedBannerTag(tag: String) {
        prefs.edit().putString(KEY_DISMISSED_TAG, tag).apply()
    }

    private companion object {
        const val PREFS_NAME = "gymbro_update_prefs"
        const val KEY_REPO_SLUG = "github_repo_slug"
        const val KEY_LAST_CHECKED_AT = "last_checked_at"
        const val KEY_DISMISSED_TAG = "dismissed_banner_tag"
    }
}

class AppUpdateRepository(
    private val preferences: UpdatePreferences
) {
    private val api: GitHubReleasesApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GitHubReleasesApi::class.java)
    }

    fun loadInitialState(): UpdateUiState {
        val repo = preferences.loadRepoSlug()
        return UpdateUiState(
            currentVersion = BuildConfig.VERSION_NAME,
            repoSlug = repo,
            lastCheckedAt = preferences.loadLastCheckedAt(),
            dismissedBannerTag = preferences.loadDismissedBannerTag(),
            status = if (repo.isBlank()) UpdateStatus.NotConfigured else UpdateStatus.Idle
        )
    }

    fun saveRepoSlug(rawInput: String): String? {
        val normalized = SemVerComparator.normalizeGitHubRepo(rawInput) ?: return null
        preferences.saveRepoSlug(normalized)
        preferences.saveDismissedBannerTag("")
        return normalized
    }

    fun dismissBannerForTag(tag: String) {
        preferences.saveDismissedBannerTag(tag)
    }

    suspend fun checkForUpdate(repoSlug: String): UpdateStatus = withContext(Dispatchers.IO) {
        val normalized = SemVerComparator.normalizeGitHubRepo(repoSlug)
            ?: return@withContext UpdateStatus.NotConfigured

        val parts = normalized.split('/')
        val owner = parts[0]
        val repo = parts[1]

        try {
            val dto = api.getLatestRelease(owner = owner, repo = repo)
            val now = System.currentTimeMillis()
            preferences.saveLastCheckedAt(now)

            if (dto.draft || dto.tagName.isBlank()) {
                return@withContext UpdateStatus.UpToDate(latestTag = null)
            }

            val currentVersion = BuildConfig.VERSION_NAME
            val cleanCandidate = SemVerComparator.cleanVersionDisplay(dto.tagName)
            val isNewer = SemVerComparator.isNewerVersion(
                current = currentVersion,
                candidate = dto.tagName
            )

            if (!isNewer) {
                return@withContext UpdateStatus.UpToDate(latestTag = cleanCandidate)
            }

            val apkAsset = dto.assets.firstOrNull { asset ->
                asset.name.endsWith(".apk", ignoreCase = true) &&
                    asset.browserDownloadUrl.startsWith("https://", ignoreCase = true)
            }
            val sha256Asset = dto.assets.firstOrNull { asset ->
                asset.name.endsWith(".sha256", ignoreCase = true) &&
                    asset.browserDownloadUrl.startsWith("https://", ignoreCase = true) &&
                    (apkAsset == null || asset.name.startsWith(apkAsset.name, ignoreCase = true))
            } ?: dto.assets.firstOrNull { asset ->
                asset.name.endsWith(".sha256", ignoreCase = true) &&
                    asset.browserDownloadUrl.startsWith("https://", ignoreCase = true)
            }

            val formattedDate = dto.publishedAt
                ?.takeIf { it.length >= 10 }
                ?.substring(0, 10)
                .orEmpty()

            val notes = dto.body?.trim().takeUnless { it.isNullOrBlank() }
                ?: "Verbeteringen en stabiliteitsupdates in GymBro v$cleanCandidate."

            val releaseInfo = ReleaseInfo(
                tagName = dto.tagName,
                cleanVersion = cleanCandidate,
                title = dto.name?.takeIf { it.isNotBlank() } ?: "GymBro v$cleanCandidate",
                releaseNotes = notes,
                publishedDate = formattedDate,
                releaseUrl = dto.htmlUrl.ifBlank { "https://github.com/$owner/$repo/releases/latest" },
                apkDownloadUrl = apkAsset?.browserDownloadUrl,
                apkSizeBytes = apkAsset?.size ?: 0L,
                sha256AssetUrl = sha256Asset?.browserDownloadUrl
            )

            UpdateStatus.UpdateAvailable(releaseInfo)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Log.e(TAG, "GitHub release check HTTP ${e.code()} for $normalized", e)
            val message = when (e.code()) {
                404 -> "Geen gepubliceerde release gevonden voor $normalized. Controleer de repository-naam of maak eerst een GitHub Release aan."
                403 -> "GitHub API-limiet bereikt. Probeer het over enkele minuten opnieuw."
                else -> "Kon GitHub niet bereiken (HTTP ${e.code()})."
            }
            UpdateStatus.Error(message)
        } catch (e: IOException) {
            Log.e(TAG, "Network error checking GitHub releases for $normalized", e)
            UpdateStatus.Error("Geen internetverbinding. Controleer je netwerk en probeer opnieuw.")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error checking updates for $normalized", e)
            UpdateStatus.Error(e.localizedMessage ?: "Controleren op updates mislukt.")
        }
    }
}

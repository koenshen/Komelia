package snd.komelia.updates

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

private const val komeliaBaseUrl = "https://api.github.com/repos/koenshen/Komelia"
private const val onnxRuntimeBaseUrl = "https://api.github.com/repos/microsoft/onnxruntime"

class UpdateClient(
    private val ktor: HttpClient,
    private val ktorWithoutCache: HttpClient
) {

    suspend fun getKomeliaReleases(assetSuffix: String?): List<AppRelease> {
        val releases = ktor.get("$komeliaBaseUrl/releases") {
            parameter("per_page", 100)
        }.body<List<GithubRelease>>()
        return releases.mapNotNull { it.toAppRelease(assetSuffix) }
            .sortedByDescending { it.version }
            .take(5)
    }

    suspend fun getOnnxRuntimeRelease(tagName: String): GithubRelease {
        return ktor.get("$onnxRuntimeBaseUrl/releases/tags/$tagName").body()
    }

    suspend fun streamFile(url: String, block: suspend (response: HttpResponse) -> Unit) {
        ktorWithoutCache.prepareGet(url).execute(block)
    }
}

@Serializable
data class GithubRelease(
    val id: Int,
    @SerialName("published_at")
    val publishedAt: Instant? = null,
    @SerialName("tag_name")
    val tagName: String,
    @SerialName("html_url")
    val htmlUrl: String,
    val body: String? = null,
    val assets: List<GithubReleaseAsset>,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
) {
    internal fun toAppRelease(assetSuffix: String?): AppRelease? {
        if (draft || prerelease || publishedAt == null) return null
        val version = AppVersion.fromReleaseTag(tagName) ?: return null
        val asset = assetSuffix?.let { suffix ->
            assets.singleOrNull { it.name.endsWith(suffix, ignoreCase = true) } ?: return null
        }
        return AppRelease(
            version = version,
            publishDate = publishedAt,
            releaseNotesBody = body.orEmpty().replace("\r", ""),
            htmlUrl = htmlUrl,
            assetName = asset?.name,
            assetUrl = asset?.browserDownloadUrl
        )
    }
}

@Serializable
data class GithubReleaseAsset(
    val id: Int,
    val name: String,
    @SerialName("content_type")
    val contentType: String,
    @SerialName("browser_download_url")
    val browserDownloadUrl: String
)
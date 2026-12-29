package snd.komelia.updates

import kotlinx.coroutines.flow.Flow

interface AppUpdater {

    suspend fun getReleases(): List<AppRelease>

    suspend fun updateToLatest(): Flow<UpdateProgress>? {
        val latest = getReleases().firstOrNull() ?: return null
        return if (latest.version > AppVersion.current) updateTo(latest) else null
    }

    fun updateTo(release: AppRelease): Flow<UpdateProgress>?
}

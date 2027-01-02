package app.winters.octo.listening

import app.winters.octo.catalog.CatalogDao
import app.winters.octo.catalog.OnlineDao
import app.winters.octo.catalog.OnlineSongEntity
import app.winters.octo.catalog.findId
import app.winters.octo.data.SessionRepository
import app.winters.octo.data.SessionState
import app.winters.octo.discovery.asTrack
import app.winters.octo.playback.tracksByIds
import app.winters.octo.subsonic.playHistory
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

// The plays an Octo server has from every app, as songs this phone can play.
// Nothing when the server cannot say: History then shows the phone's own.
class ServerHistory @Inject constructor(
    private val sessions: SessionRepository,
    private val listening: ListeningDao,
    private val catalog: CatalogDao,
    private val online: OnlineDao,
) {
    suspend fun recent(limit: Int): List<HistoryPlay> {
        val session = (sessions.state.value as? SessionState.SignedIn)?.session ?: return emptyList()
        if (!session.isOcto) return emptyList()
        return try {
            val plays = session.client.playHistory(limit)
            val links = listening.linksAmong(session.sourceId, plays.filter { !it.isExternal }.map { it.id }.distinct())
                .associate { it.serverId to it.trackId }
            val library = catalog.tracksByIds(links.values.distinct()).associateBy { it.id }
            // A song found online is kept as a find, so it can be played again.
            val outside = plays.filter { it.isExternal }.distinctBy { it.id }
            val kept = online.byIds(outside.map { findId(it.id) }).associateBy { it.id }
            val now = System.currentTimeMillis()
            val added = outside.filter { findId(it.id) !in kept }.map {
                OnlineSongEntity(
                    id = findId(it.id),
                    sourceId = session.sourceId,
                    nativeId = it.id,
                    title = it.title,
                    artist = it.artist,
                    album = it.album,
                    albumId = null,
                    artistId = null,
                    durationMs = it.duration * 1000L,
                    coverId = it.coverArt,
                    mimeType = null,
                    bitrate = null,
                    seenAt = now,
                )
            }
            if (added.isNotEmpty()) online.insert(added)
            val finds = kept + added.associateBy { it.id }
            plays.mapNotNull { play ->
                val at = parseServerTime(play.played) ?: return@mapNotNull null
                val track = if (play.isExternal) finds[findId(play.id)]?.asTrack() else links[play.id]?.let(library::get)
                track?.let { HistoryPlay(it, at) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }
}

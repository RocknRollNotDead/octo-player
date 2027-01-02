package app.winters.octo.subsonic

import kotlinx.serialization.Serializable

// One play the server knows of, from any app (Octo's getPlayHistory).
@Serializable
data class ServerPlay(
    val id: String,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val coverArt: String? = null,
    // Seconds; zero when the server does not know.
    val duration: Int = 0,
    val played: String = "",
    // True for a song the library does not have.
    val isExternal: Boolean = false,
)

@Serializable
private data class ServerPlays(val song: List<ServerPlay> = emptyList())

suspend fun SubsonicClient.playHistory(count: Int): List<ServerPlay> =
    get("getPlayHistory", mapOf("count" to count.toString()), "playHistory", ServerPlays.serializer(), ServerPlays()).song
